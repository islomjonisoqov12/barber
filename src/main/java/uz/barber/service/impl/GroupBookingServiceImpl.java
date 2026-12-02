package uz.barber.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.barber.bot.BotNotifier;
import uz.barber.bot.BotText;
import uz.barber.bot.TelegramBotClient;
import uz.barber.config.AppProperties;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.BarberService;
import uz.barber.domain.Booking;
import uz.barber.domain.GroupBooking;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.BookingStatus;
import uz.barber.domain.enumeration.BookingType;
import uz.barber.domain.enumeration.GroupBookingStatus;
import uz.barber.domain.enumeration.PaymentProvider;
import uz.barber.repository.BarberProfileRepository;
import uz.barber.repository.BarberServiceRepository;
import uz.barber.repository.BookingRepository;
import uz.barber.repository.GroupBookingRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.BookingService;
import uz.barber.service.GroupBookingService;
import uz.barber.service.PaymentService;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.GroupBookingDto;
import uz.barber.service.dto.GroupBookingSaveDto;
import uz.barber.service.mapper.GroupBookingMapper;
import uz.barber.web.error.BadRequestException;
import uz.barber.web.error.ConflictException;
import uz.barber.web.error.ForbiddenException;
import uz.barber.web.error.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class GroupBookingServiceImpl implements GroupBookingService {

    private static final List<BookingStatus> PAID =
            List.of(BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN, BookingStatus.DONE);

    private final GroupBookingRepository groupBookingRepository;
    private final BookingRepository bookingRepository;
    private final BarberProfileRepository barberProfileRepository;
    private final BarberServiceRepository barberServiceRepository;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final BookingFactory bookingFactory;
    private final GroupBookingMapper groupBookingMapper;
    private final BotNotifier botNotifier;
    private final TelegramBotClient botClient;
    private final AppProperties properties;

    @Override
    public GroupBookingDto create(User user, GroupBookingSaveDto dto) {
        RoleGuard.requireClient(user);
        BarberProfile barber = barberProfileRepository.findByIdForUpdate(dto.getBarberId())
                .orElseThrow(() -> new NotFoundException("Sartarosh topilmadi"));
        BarberService service = barberServiceRepository.findByIdAndBarberId(dto.getServiceId(), barber.getId())
                .filter(BarberService::getActive)
                .orElseThrow(() -> new NotFoundException("Xizmat topilmadi"));
        requireAccepted(barber, dto);
        Instant start = dto.getDate().atTime(dto.getStartTime()).atZone(ZoneId.systemDefault()).toInstant();
        Duration seatLength = Duration.ofMinutes(service.getDurationMinutes());
        Instant end = start.plus(seatLength.multipliedBy(dto.getSeatsCount()));
        if (!start.isAfter(Instant.now())) {
            throw new BadRequestException("O'tgan vaqtni tanlab bo'lmaydi");
        }
        if (!bookingRepository.isPeriodFree(barber.getId(), start, end)) {
            throw new ConflictException("Bu vaqtda %d ta ketma-ket bo'sh joy yo'q".formatted(dto.getSeatsCount()));
        }
        GroupBooking group = groupBookingMapper.toEntity(dto);
        group.setOrganizer(user);
        group.setBarber(barber);
        group.setService(service);
        group.setInviteCode(UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        groupBookingRepository.save(group);
        bookingRepository.saveAll(IntStream.range(0, dto.getSeatsCount())
                .mapToObj(seat -> newSeat(group, start.plus(seatLength.multipliedBy(seat)), seat == 0))
                .toList());
        notifyBarber(group, "💍 To'y paketi%s: %d kishi, %s, %s".formatted(titleOf(group), dto.getSeatsCount(),
                BotText.period(start, end), placeText(group)));
        return toDto(group, user);
    }

    @Override
    @Transactional(readOnly = true)
    public GroupBookingDto get(User user, Long id) {
        GroupBooking group = groupBookingRepository.findWithDetailsById(id)
                .orElseThrow(() -> new NotFoundException("To'y paketi topilmadi"));
        List<Booking> seats = bookingRepository.findAllByGroupBookingIdOrderByStartTimeAsc(id);
        boolean participant = isOrganizer(group, user)
                || group.getBarber().getUser().getId().equals(user.getId())
                || seats.stream().anyMatch(seat -> seat.getClient().getId().equals(user.getId()));
        if (!participant) {
            throw new ForbiddenException("Bu to'y paketi sizniki emas");
        }
        return toDto(group, seats, user);
    }

    @Override
    @Transactional(readOnly = true)
    public GroupBookingDto getByInvite(User user, String inviteCode) {
        RoleGuard.requireClient(user);
        return toDto(requireByInvite(inviteCode), user);
    }

    @Override
    public BookingDto takeSeat(User user, String inviteCode, Long seatId) {
        RoleGuard.requireClient(user);
        GroupBooking group = requireByInvite(inviteCode);
        List<Booking> seats = bookingRepository.findAllByGroupBookingIdOrderByStartTimeAsc(group.getId());
        Booking seat = seats.stream()
                .filter(found -> found.getId().equals(seatId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("O'rin topilmadi"));
        if (!isOrganizer(group, user)) {
            requireNoSeat(seats, user);
            requireFree(group, seat);
            seat.setClient(user);
        }
        return bookingService.get(user, seat.getId());
    }

    @Override
    public GroupBookingDto payAll(User user, Long id, PaymentProvider provider) {
        GroupBooking group = groupBookingRepository.findWithDetailsById(id)
                .filter(found -> isOrganizer(found, user))
                .orElseThrow(() -> new NotFoundException("To'y paketi topilmadi"));
        List<Booking> seats = bookingRepository.findAllByGroupBookingIdOrderByStartTimeAsc(id);
        List<Booking> unpaid = seats.stream().filter(seat -> seat.getStatus() == BookingStatus.PENDING_PAYMENT).toList();
        if (unpaid.isEmpty()) {
            throw new ConflictException("To'lanmagan o'rin qolmadi");
        }
        unpaid.forEach(seat -> {
            paymentService.chargeDeposit(seat, provider);
            seat.setStatus(BookingStatus.CONFIRMED);
        });
        notifyBarber(group, "💍%s: tashkilotchi %d ta o'rin uchun depozit to'ladi ✅".formatted(titleOf(group), unpaid.size()));
        return toDto(group, seats, user);
    }

    private Booking newSeat(GroupBooking group, Instant start, boolean first) {
        // The home visit fee is charged once, on the first seat
        Booking seat = bookingFactory.newBooking(group.getOrganizer(), group.getBarber(), group.getService(), start,
                group.getPlaceType(), first);
        seat.setHomeAddress(group.getHomeAddress());
        seat.setGroupBooking(group);
        return seat;
    }

    private static void requireAccepted(BarberProfile barber, GroupBookingSaveDto dto) {
        if (!barber.getGroupBookingEnabled()) {
            throw new BadRequestException("Bu sartarosh to'y paketini qabul qilmaydi");
        }
        if (dto.getPlaceType() == BookingType.HOME
                && (!barber.getHomeServiceEnabled() || dto.getHomeAddress() == null || dto.getHomeAddress().isBlank())) {
            throw new BadRequestException(barber.getHomeServiceEnabled() ? "Uy manzilini kiriting" : "Bu sartarosh uyga bormaydi");
        }
    }

    private static void requireNoSeat(List<Booking> seats, User user) {
        boolean hasSeat = seats.stream().anyMatch(seat -> seat.getClient().getId().equals(user.getId())
                && seat.getStatus() != BookingStatus.CANCELLED_BY_CLIENT);
        if (hasSeat) {
            throw new ConflictException("Sizda bu to'yda o'rin bor");
        }
    }

    private static void requireFree(GroupBooking group, Booking seat) {
        boolean held = seat.getStatus() == BookingStatus.PENDING_PAYMENT || seat.getStatus() == BookingStatus.CONFIRMED;
        if (!isOrganizer(group, seat.getClient()) || !held) {
            throw new ConflictException("Bu o'rin band");
        }
    }

    private GroupBooking requireByInvite(String inviteCode) {
        return groupBookingRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new NotFoundException("Taklif havolasi eskirgan"));
    }

    private GroupBookingDto toDto(GroupBooking group, User viewer) {
        return toDto(group, bookingRepository.findAllByGroupBookingIdOrderByStartTimeAsc(group.getId()), viewer);
    }

    private GroupBookingDto toDto(GroupBooking group, List<Booking> seats, User viewer) {
        GroupBookingDto dto = groupBookingMapper.toDto(group);
        List<Booking> active = seats.stream().filter(seat -> seat.getStatus() == BookingStatus.PENDING_PAYMENT
                || PAID.contains(seat.getStatus())).toList();
        dto.setInviteLink(inviteLink(group));
        dto.setStatus(statusOf(active));
        dto.setTotalPrice(active.stream().mapToLong(Booking::getTotalPrice).sum());
        dto.setUnpaidDeposit(active.stream().filter(seat -> !PAID.contains(seat.getStatus()))
                .mapToLong(Booking::getDepositAmount).sum());
        dto.setOwn(isOrganizer(group, viewer));
        dto.setSeats(seats.stream().map(bookingService::toDto).toList());
        return dto;
    }

    private static GroupBookingStatus statusOf(List<Booking> active) {
        if (active.isEmpty()) {
            return GroupBookingStatus.CANCELLED;
        }
        return active.stream().allMatch(seat -> PAID.contains(seat.getStatus()))
                ? GroupBookingStatus.FULL : GroupBookingStatus.OPEN;
    }

    // Opens the Mini App straight on the join page; the web link is a fallback when the bot name is unknown
    private String inviteLink(GroupBooking group) {
        String startParam = "group_" + group.getInviteCode();
        return botClient.botUsername()
                .map(name -> "https://t.me/" + name + "?startapp=" + startParam)
                .orElseGet(() -> properties.webappLink("/group/join/" + group.getInviteCode()));
    }

    private void notifyBarber(GroupBooking group, String text) {
        botNotifier.notify(group.getBarber().getUser().getTelegramId(), text);
    }

    private static boolean isOrganizer(GroupBooking group, User user) {
        return group.getOrganizer().getId().equals(user.getId());
    }

    private static String titleOf(GroupBooking group) {
        return group.getTitle() == null || group.getTitle().isBlank() ? "" : " «" + group.getTitle() + "»";
    }

    private static String placeText(GroupBooking group) {
        return group.getPlaceType() == BookingType.HOME ? "uyga: " + group.getHomeAddress() : "sartaroshxonada";
    }
}
