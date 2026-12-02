package uz.barber.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import uz.barber.bot.BotNotifier;
import uz.barber.bot.BotText;
import uz.barber.bot.InlineButton;
import uz.barber.config.AppProperties;
import uz.barber.domain.BarberService;
import uz.barber.domain.RebookSuggestion;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.BookingType;
import uz.barber.domain.enumeration.SuggestionStatus;
import uz.barber.repository.BarberServiceRepository;
import uz.barber.repository.BookingRepository;
import uz.barber.repository.RebookSuggestionRepository;
import uz.barber.repository.UserRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.BookingService;
import uz.barber.service.PredictionService;
import uz.barber.service.SlotService;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.BookingSaveDto;
import uz.barber.service.dto.ClientHabits;
import uz.barber.service.dto.RebookSuggestionDto;
import uz.barber.service.dto.SlotDto;
import uz.barber.service.mapper.RebookSuggestionMapper;
import uz.barber.web.error.BadRequestException;
import uz.barber.web.error.ConflictException;
import uz.barber.web.error.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class PredictionServiceImpl implements PredictionService {

    private static final int MIN_DONE_BOOKINGS = 3;
    private static final int DAYS_BEFORE_VISIT = 3;
    private static final int OVERDUE_SEARCH_DAYS = 7;

    private final BookingRepository bookingRepository;
    private final RebookSuggestionRepository suggestionRepository;
    private final UserRepository userRepository;
    private final BarberServiceRepository barberServiceRepository;
    private final SlotService slotService;
    private final BookingService bookingService;
    private final BotNotifier botNotifier;
    private final AppProperties properties;
    private final RebookSuggestionMapper suggestionMapper;
    private final ObjectMapper objectMapper;

    @Override
    public void suggestDue() {
        LocalDate today = LocalDate.now();
        for (Long clientId : bookingRepository.findSmartReminderClientIds()) {
            ClientHabits habits = loadHabits(clientId);
            if (habits != null && isDue(habits, today) && !alreadySuggested(habits)) {
                suggest(habits);
            }
        }
    }

    @Override
    public RebookSuggestionDto runNow(User admin, Long clientId) {
        RoleGuard.requireAdmin(admin);
        ClientHabits habits = loadHabits(clientId);
        if (habits == null || habits.doneCount() < MIN_DONE_BOOKINGS || habits.intervalDays() == null) {
            throw new BadRequestException("Mijozda kamida 3 ta bajarilgan bron bo'lishi kerak");
        }
        return suggest(habits)
                .orElseThrow(() -> new ConflictException("Sevimli sartaroshda yaqin kunlarda bo'sh vaqt topilmadi"));
    }

    @Override
    public BookingDto accept(Long telegramId, Long suggestionId) {
        RebookSuggestion suggestion = requireOpen(telegramId, suggestionId);
        if (suggestion.getSuggestedTime().isBefore(Instant.now())) {
            throw new ConflictException("Bu vaqt o'tib ketdi");
        }
        BookingDto booking = bookingService.create(suggestion.getClient(), BookingSaveDto.builder()
                .barberId(suggestion.getBarber().getId())
                .serviceId(suggestion.getService().getId())
                .startTime(suggestion.getSuggestedTime())
                .type(BookingType.IN_SHOP)
                .build());
        suggestion.setStatus(SuggestionStatus.ACCEPTED);
        return booking;
    }

    @Override
    public void decline(Long telegramId, Long suggestionId) {
        requireOpen(telegramId, suggestionId).setStatus(SuggestionStatus.DECLINED);
    }

    private ClientHabits loadHabits(Long clientId) {
        String json = bookingRepository.findHabitsJson(clientId);
        return json == null ? null : objectMapper.readValue(json, ClientHabits.class);
    }

    private static boolean isDue(ClientHabits habits, LocalDate today) {
        return habits.intervalDays() != null
                && !today.isBefore(nextVisit(habits).minusDays(DAYS_BEFORE_VISIT));
    }

    // One suggestion per cycle: nothing was offered since the last visit
    private boolean alreadySuggested(ClientHabits habits) {
        Instant lastVisit = habits.lastDone().atStartOfDay(ZoneId.systemDefault()).toInstant();
        return suggestionRepository.existsByClientIdAndCreatedDateAfter(habits.clientId(), lastVisit);
    }

    private Optional<RebookSuggestionDto> suggest(ClientHabits habits) {
        Optional<BarberService> service = barberServiceRepository.findById(habits.favoriteServiceId())
                .filter(BarberService::getActive);
        Optional<Instant> time = service.flatMap(found -> findFreeTime(habits, found));
        if (time.isEmpty()) {
            return Optional.empty();
        }
        User client = userRepository.findById(habits.clientId())
                .orElseThrow(() -> new NotFoundException("Mijoz topilmadi"));
        RebookSuggestion suggestion = suggestionRepository.save(RebookSuggestion.builder()
                .client(client)
                .barber(service.get().getBarber())
                .service(service.get())
                .suggestedTime(time.get())
                .build());
        send(suggestion, habits);
        return Optional.of(suggestionMapper.toDto(suggestion));
    }

    // Favorite weekday first, then the day closest to the expected visit; the free time closest to the usual hour
    private Optional<Instant> findFreeTime(ClientHabits habits, BarberService service) {
        LocalDate expected = nextVisit(habits);
        return candidateDays(expected).stream()
                .sorted(Comparator.comparing((LocalDate day) -> day.getDayOfWeek().getValue() != habits.favoriteWeekday())
                        .thenComparing(day -> Math.abs(ChronoUnit.DAYS.between(expected, day))))
                .flatMap(day -> closestFreeTime(service, day, habits.favoriteMinute())
                        .map(time -> day.atTime(time).atZone(ZoneId.systemDefault()).toInstant())
                        .stream())
                .findFirst();
    }

    // Around the expected day (±1), or the coming week when the visit is already overdue
    private static List<LocalDate> candidateDays(LocalDate expected) {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        if (expected.isBefore(tomorrow)) {
            return tomorrow.datesUntil(tomorrow.plusDays(OVERDUE_SEARCH_DAYS)).toList();
        }
        return Stream.of(expected.minusDays(1), expected, expected.plusDays(1))
                .filter(day -> !day.isBefore(tomorrow))
                .toList();
    }

    private Optional<LocalTime> closestFreeTime(BarberService service, LocalDate day, int favoriteMinute) {
        return slotService.getSlots(service.getBarber().getId(), day, service.getId()).stream()
                .filter(slot -> SlotDto.FREE.equals(slot.getStatus()))
                .map(slot -> LocalTime.parse(slot.getTime()))
                .min(Comparator.comparingInt(time -> Math.abs(time.toSecondOfDay() / 60 - favoriteMinute)));
    }

    private void send(RebookSuggestion suggestion, ClientHabits habits) {
        long days = ChronoUnit.DAYS.between(habits.lastDone(), LocalDate.now());
        String text = "Oxirgi soch olganingizga %s bo'ldi ✂️ %s'da %s bo'sh. Bron qilamizmi?".formatted(
                days % 7 == 0 ? days / 7 + " hafta" : days + " kun",
                suggestion.getBarber().getDisplayName(), BotText.weekdayTime(suggestion.getSuggestedTime()));
        String data = REBOOK_CALLBACK_PREFIX + "%s:" + suggestion.getId();
        botNotifier.notify(suggestion.getClient().getTelegramId(), text, List.of(
                List.of(InlineButton.callback("✅ Ha, bron qil", data.formatted("yes"))),
                List.of(InlineButton.openApp("🕐 Boshqa vaqt",
                                properties.webappLink("/barbers/" + suggestion.getBarber().getId() + "/book")),
                        InlineButton.callback("Kerak emas", data.formatted("no")))));
    }

    private RebookSuggestion requireOpen(Long telegramId, Long suggestionId) {
        RebookSuggestion suggestion = suggestionRepository.findById(suggestionId)
                .filter(found -> found.getClient().getTelegramId().equals(telegramId))
                .orElseThrow(() -> new NotFoundException("Taklif topilmadi"));
        if (suggestion.getStatus() != SuggestionStatus.SENT) {
            throw new ConflictException("Bu taklif allaqachon ko'rib chiqilgan");
        }
        return suggestion;
    }

    private static LocalDate nextVisit(ClientHabits habits) {
        return habits.lastDone().plusDays(habits.intervalDays());
    }
}
