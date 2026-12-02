package uz.barber.voice;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import uz.barber.config.AppProperties;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.BarberService;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.BookingType;
import uz.barber.repository.BarberProfileRepository;
import uz.barber.repository.BarberServiceRepository;
import uz.barber.repository.UserRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.BookingService;
import uz.barber.service.SlotService;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.BookingSaveDto;
import uz.barber.service.dto.SlotDto;
import uz.barber.service.dto.VoiceBookingDto;
import uz.barber.service.mapper.BarberProfileMapper;
import uz.barber.web.error.BadRequestException;
import uz.barber.web.error.ConflictException;
import uz.barber.web.error.ForbiddenException;

/**
 * Voice booking: speech → text (Whisper) → booking fields (LLM) → checked here against real barbers and
 * free slots. It only proposes; the booking is made after the client confirms.
 * The audio stays in memory and is never stored.
 */
@Service
@RequiredArgsConstructor
public class VoiceBookingService {

    public static final int MAX_SECONDS = 60;
    // About a minute of Opus audio, with room to spare
    private static final long MAX_UPLOAD_BYTES = 2L * 1024 * 1024;
    private static final int MAX_CANDIDATES = 15;
    private static final int MAX_OPTIONS = 4;
    private static final int MAX_ALTERNATIVES = 3;

    private final GroqClient groqClient;
    private final BarberProfileRepository barberProfileRepository;
    private final BarberServiceRepository barberServiceRepository;
    private final UserRepository userRepository;
    private final SlotService slotService;
    private final BookingService bookingService;
    private final BarberProfileMapper barberProfileMapper;
    private final ObjectMapper objectMapper;
    private final AppProperties properties;

    // No transaction around the slow Groq calls: each repository read opens its own
    public VoiceBookingDto fromMiniApp(User user, MultipartFile audio, Double lat, Double lng) {
        RoleGuard.requireClient(user);
        if (audio.isEmpty() || audio.getSize() > MAX_UPLOAD_BYTES) {
            throw new BadRequestException("Ovoz yozuvi bo'sh yoki 1 daqiqadan uzun");
        }
        return understand(user, readBytes(audio), "voice.webm", lat, lng);
    }

    public VoiceBookingDto fromTelegram(Long telegramId, byte[] audio) {
        return understand(requireClient(telegramId), audio, "voice.ogg", null, null);
    }

    /**
     * Bot "Confirm" button: books the proposed time, unpaid; the result carries the payment link.
     */
    @Transactional
    public BookingDto confirm(Long telegramId, Long barberId, Long serviceId, Instant startTime) {
        return bookingService.create(requireClient(telegramId), BookingSaveDto.builder()
                .barberId(barberId)
                .serviceId(serviceId)
                .startTime(startTime)
                .type(BookingType.IN_SHOP)
                .build());
    }

    private VoiceBookingDto understand(User user, byte[] audio, String fileName, Double lat, Double lng) {
        if (!properties.groq().enabled()) {
            throw new BadRequestException("Ovozli bron hozircha o'chirilgan");
        }
        Map<BarberProfile, List<BarberService>> candidates = candidates(user, lat, lng);
        String transcript = groqClient.transcribe(audio, fileName, VoicePrompts.speechHint(candidates));
        if (transcript.isBlank()) {
            throw new BadRequestException("Hech narsa eshitilmadi, qayta gapirib ko'ring");
        }
        String json = groqClient.chatJson(VoicePrompts.system(candidates, LocalDate.now()), transcript);
        return propose(transcript, parseIntent(json), candidates);
    }

    // Known barbers first, then the closest ones (Mini App sends a location), then the best rated
    private Map<BarberProfile, List<BarberService>> candidates(User user, Double lat, Double lng) {
        List<BarberProfile> nearby = lat == null || lng == null
                ? List.of() : barberProfileRepository.findClosest(lat, lng, MAX_CANDIDATES);
        List<BarberProfile> barbers = Stream.of(barberProfileRepository.findKnownByClient(user.getId()), nearby,
                        barberProfileRepository.findTop15ByOrderByRatingAvgDescRatingCountDesc())
                .flatMap(List::stream)
                .distinct()
                .limit(MAX_CANDIDATES)
                .toList();
        Map<Long, List<BarberService>> services = barberServiceRepository
                .findAllByBarberIdInAndActiveTrueOrderByIdAsc(barbers.stream().map(BarberProfile::getId).toList())
                .stream()
                .collect(Collectors.groupingBy(service -> service.getBarber().getId()));
        Map<BarberProfile, List<BarberService>> result = new LinkedHashMap<>();
        barbers.stream()
                .filter(barber -> services.containsKey(barber.getId()))
                .forEach(barber -> result.put(barber, services.get(barber.getId())));
        return result;
    }

    private VoiceBookingDto propose(String transcript, VoiceIntent intent,
                                    Map<BarberProfile, List<BarberService>> candidates) {
        Optional<BarberProfile> barber = candidates.keySet().stream()
                .filter(candidate -> candidate.getId().equals(intent.barberId()))
                .findFirst();
        if (barber.isEmpty()) {
            return VoiceBookingDto.builder()
                    .transcript(transcript)
                    .barberOptions(candidates.keySet().stream().limit(MAX_OPTIONS).map(barberProfileMapper::toShortDto).toList())
                    .build();
        }
        BarberService service = pickService(candidates.get(barber.get()), intent.serviceName());
        VoiceBookingDto dto = VoiceBookingDto.builder()
                .transcript(transcript)
                .barber(barberProfileMapper.toShortDto(barber.get()))
                .serviceId(service.getId())
                .serviceName(service.getName())
                .price(service.getPrice())
                .build();
        fillTimes(dto, service, intent);
        return dto;
    }

    private void fillTimes(VoiceBookingDto dto, BarberService service, VoiceIntent intent) {
        LocalDate today = LocalDate.now();
        LocalDate date = parse(intent.date(), LocalDate::parse).filter(day -> !day.isBefore(today)).orElse(today);
        Optional<LocalDateTime> requested = parse(intent.time(), LocalTime::parse).map(date::atTime);
        List<LocalDateTime> free = Stream.concat(freeTimes(service, date).stream(), freeTimes(service, date.plusDays(1)).stream())
                .toList();
        requested.ifPresent(time -> dto.setRequestedTime(toInstant(time)));
        requested.filter(free::contains).ifPresent(time -> dto.setStartTime(toInstant(time)));
        LocalDateTime target = requested.orElse(LocalDateTime.now());
        dto.setAlternatives(free.stream()
                .filter(time -> dto.getStartTime() == null || !toInstant(time).equals(dto.getStartTime()))
                .sorted(Comparator.comparing(time -> Duration.between(target, time).abs()))
                .limit(MAX_ALTERNATIVES)
                .sorted()
                .map(VoiceBookingService::toInstant)
                .toList());
    }

    private List<LocalDateTime> freeTimes(BarberService service, LocalDate date) {
        return slotService.getSlots(service.getBarber().getId(), date, service.getId()).stream()
                .filter(slot -> SlotDto.FREE.equals(slot.getStatus()))
                .map(slot -> date.atTime(LocalTime.parse(slot.getTime())))
                .toList();
    }

    // The heard name may be shorter or longer than the stored one ("soch" vs "Soch olish"); else the first service
    private static BarberService pickService(List<BarberService> services, String heard) {
        if (heard == null || heard.isBlank()) {
            return services.get(0);
        }
        String wanted = heard.toLowerCase(Locale.ROOT).trim();
        return services.stream()
                .filter(service -> {
                    String name = service.getName().toLowerCase(Locale.ROOT);
                    return name.contains(wanted) || wanted.contains(name);
                })
                .findFirst()
                .orElse(services.get(0));
    }

    private VoiceIntent parseIntent(String json) {
        try {
            return objectMapper.readValue(json, VoiceIntent.class);
        } catch (JacksonException e) {
            throw new ConflictException("Gapingizni tushunmadim, aniqroq aytib ko'ring");
        }
    }

    private User requireClient(Long telegramId) {
        User user = userRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> new ForbiddenException("Avval ilovani oching va ro'yxatdan o'ting"));
        RoleGuard.requireClient(user);
        return user;
    }

    private static <T> Optional<T> parse(String text, Function<String, T> parser) {
        try {
            return text == null || text.isBlank() ? Optional.empty() : Optional.of(parser.apply(text.trim()));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    private static byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Ovoz yozuvini o'qib bo'lmadi");
        }
    }

    private static Instant toInstant(LocalDateTime time) {
        return time.atZone(ZoneId.systemDefault()).toInstant();
    }
}
