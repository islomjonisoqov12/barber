package uz.barber.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.barber.bot.BotNotifier;
import uz.barber.bot.InlineButton;
import uz.barber.bot.BotText;
import uz.barber.config.AppProperties;
import uz.barber.criteria.BookingCriteria;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.BarberService;
import uz.barber.domain.Booking;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.BookingStatus;
import uz.barber.domain.enumeration.BookingType;
import uz.barber.domain.enumeration.PaymentProvider;
import uz.barber.domain.enumeration.Role;
import uz.barber.repository.BarberProfileRepository;
import uz.barber.repository.BarberServiceRepository;
import uz.barber.repository.BookingRepository;
import uz.barber.repository.ReviewRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.BarberProfileService;
import uz.barber.service.BookingService;
import uz.barber.service.PaymentService;
import uz.barber.service.QueueService;
import uz.barber.service.ReviewService;
import uz.barber.service.SlotService;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.BookingSaveDto;
import uz.barber.service.mapper.BookingMapper;
import uz.barber.service.projections.BookingReview;
import uz.barber.web.error.BadRequestException;
import uz.barber.web.error.ConflictException;
import uz.barber.web.error.ForbiddenException;
import uz.barber.web.error.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private static final Duration PAYMENT_WINDOW = Duration.ofMinutes(15);
    // Friends need time to open the invite link, so group seats are held longer
    private static final Duration GROUP_HOLD = Duration.ofMinutes(30);
    private static final Duration REMIND_BEFORE = Duration.ofHours(1);
    private static final List<BookingStatus> UPCOMING =
            List.of(BookingStatus.PENDING_PAYMENT, BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN);
    private static final List<BookingStatus> PAST = List.of(BookingStatus.DONE, BookingStatus.NO_SHOW,
            BookingStatus.CANCELLED_BY_CLIENT, BookingStatus.CANCELLED_BY_BARBER);

    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final BarberProfileRepository barberProfileRepository;
    private final BarberServiceRepository barberServiceRepository;
    private final BarberProfileService barberProfileService;
    private final SlotService slotService;
    private final PaymentService paymentService;
    private final QueueService queueService;
    private final BookingMapper bookingMapper;
    private final BookingFactory bookingFactory;
    private final BotNotifier botNotifier;
    private final AppProperties properties;

    @Override
    public BookingDto create(User user, BookingSaveDto dto) {
        RoleGuard.requireClient(user);
        BarberProfile barber = barberProfileRepository.findByIdForUpdate(dto.getBarberId())
                .orElseThrow(() -> new NotFoundException("Sartarosh topilmadi"));
        BarberService service = barberServiceRepository.findByIdAndBarberId(dto.getServiceId(), barber.getId())
                .filter(BarberService::getActive)
                .orElseThrow(() -> new NotFoundException("Xizmat topilmadi"));
        requireHomeServiceIfNeeded(barber, dto);
        requireFreeSlot(barber, service, dto.getStartTime());

        Booking booking = bookingFactory.newBooking(user, barber, service, dto.getStartTime(), dto.getType(), true);
        bookingMapper.partialUpdate(booking, dto);
        return toDto(bookingRepository.save(booking), user);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDto get(User user, Long id) {
        Booking booking = findWithDetails(id);
        boolean isClient = booking.getClient().getId().equals(user.getId());
        boolean isBarber = booking.getBarber().getUser().getId().equals(user.getId());
        if (!isClient && !isBarber && user.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Bu bron sizniki emas");
        }
        return toDto(booking, user);
    }

    @Override
    public BookingDto pay(User user, Long id, PaymentProvider provider) {
        Booking booking = requireClientBooking(user, id);
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new ConflictException("Bu bron uchun to'lov kutilmayapti");
        }
        paymentService.chargeDeposit(booking, provider);
        booking.setStatus(BookingStatus.CONFIRMED);
        notifyBarber(booking, "Yangi bron: %s, %s, %s, depozit %s ✅".formatted(
                booking.getClient().getFirstName(), BotText.dayTime(booking.getStartTime()),
                booking.getService().getName(), BotText.money(booking.getDepositAmount())));
        return toDto(booking, user);
    }

    @Override
    public BookingDto cancelByClient(User user, Long id) {
        Booking booking = requireClientBooking(user, id);
        requireCancellable(booking);
        if (CancellationPolicy.refundsOnClientCancel(booking, Instant.now())) {
            paymentService.refundDeposit(booking);
        }
        booking.setStatus(BookingStatus.CANCELLED_BY_CLIENT);
        notifyBarber(booking, "❌ %s bronni bekor qildi: %s".formatted(
                booking.getClient().getFirstName(), BotText.dayTime(booking.getStartTime())));
        return toDto(booking, user);
    }

    @Override
    public BookingDto cancelByBarber(User user, Long id) {
        BarberProfile barber = barberProfileService.requireOwnProfile(user);
        Booking booking = findWithDetails(id);
        if (!booking.getBarber().getId().equals(barber.getId())) {
            throw new ForbiddenException("Bu bron sizniki emas");
        }
        requireCancellable(booking);
        paymentService.refundDeposit(booking);
        booking.setStatus(BookingStatus.CANCELLED_BY_BARBER);
        botNotifier.notify(booking.getClient().getTelegramId(), "❌ %s %s dagi bronni bekor qildi. Depozit qaytarildi"
                .formatted(barber.getDisplayName(), BotText.dayTime(booking.getStartTime())));
        return toDto(booking, user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingDto> getBarberBookings(User user, LocalDate date) {
        BarberProfile barber = barberProfileService.requireOwnProfile(user);
        Instant from = date.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant to = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        return bookingRepository
                .findAllByBarberIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(barber.getId(), from, to)
                .stream()
                .map(booking -> toDto(booking, user))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingDto> getMine(User user, BookingCriteria criteria) {
        RoleGuard.requireClient(user);
        Sort byStart = criteria.isUpcoming() ? Sort.by("startTime").ascending() : Sort.by("startTime").descending();
        List<Booking> bookings = bookingRepository.findAllByClientIdAndStatusIn(user.getId(),
                criteria.isUpcoming() ? UPCOMING : PAST,
                PageRequest.of(criteria.getPage(), criteria.getSize(), byStart));
        return toClientDtos(bookings);
    }

    @Override
    public BookingDto reschedule(User user, Long id, Instant startTime) {
        Booking booking = requireClientBooking(user, id);
        boolean paid = booking.getStatus() != BookingStatus.PENDING_PAYMENT;
        if (paid && !CancellationPolicy.refundsOnClientCancel(booking, Instant.now())) {
            throw new ConflictException("Vaqtni faqat boshlanishiga 3 soatdan ko'p qolganda o'zgartirish mumkin");
        }
        BarberProfile barber = barberProfileRepository.findByIdForUpdate(booking.getBarber().getId())
                .orElseThrow(() -> new NotFoundException("Sartarosh topilmadi"));
        requireFreeSlot(barber, booking.getService(), startTime);
        Instant oldStart = booking.getStartTime();
        booking.setEndTime(startTime.plus(Duration.between(oldStart, booking.getEndTime())));
        booking.setStartTime(startTime);
        booking.setReminderSent(false);
        if (paid) {
            notifyBarber(booking, "🔁 %s bronni ko'chirdi: %s → %s".formatted(booking.getClient().getFirstName(),
                    BotText.dayTime(oldStart), BotText.dayTime(startTime)));
        }
        return toDto(booking, user);
    }

    @Override
    public void sendReminders() {
        Instant now = Instant.now();
        bookingRepository.findAllByStatusAndReminderSentFalseAndStartTimeBetween(
                        BookingStatus.CONFIRMED, now, now.plus(REMIND_BEFORE))
                .forEach(this::remind);
    }

    @Override
    public void cancelForDayOff(BarberProfile barber, Instant from, Instant to) {
        List<Booking> bookings = bookingRepository.findAllByBarberIdAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                barber.getId(), CancellationPolicy.CANCELLABLE, to, from);
        for (Booking booking : bookings) {
            paymentService.refundDeposit(booking);
            booking.setStatus(BookingStatus.CANCELLED_BY_BARBER);
            botNotifier.notify(booking.getClient().getTelegramId(),
                    "🚫 %s %s da ishlamaydi, broningiz bekor qilindi. Depozit avtomatik qaytarildi."
                            .formatted(barber.getDisplayName(), BotText.dayTime(booking.getStartTime())),
                    dayOffOptions(booking));
        }
    }

    @Override
    public BookingDto checkIn(User user, String code) {
        BarberProfile barber = barberProfileService.requireOwnProfile(user);
        Booking booking = bookingRepository.findByCheckinCode(code)
                .filter(found -> found.getBarber().getId().equals(barber.getId()))
                .orElseThrow(() -> new NotFoundException("Bu QR kod sizning bronlaringizga tegishli emas"));
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new ConflictException("Bu bron bilan check-in qilib bo'lmaydi");
        }
        booking.setStatus(BookingStatus.CHECKED_IN);
        queueService.addCheckedIn(booking);
        return toDto(booking, user);
    }

    private Booking requireClientBooking(User user, Long id) {
        RoleGuard.requireClient(user);
        Booking booking = findWithDetails(id);
        if (!booking.getClient().getId().equals(user.getId())) {
            throw new ForbiddenException("Bu bron sizniki emas");
        }
        return booking;
    }

    @Override
    public void expireUnpaid() {
        Instant now = Instant.now();
        Stream.concat(
                        bookingRepository.findAllByStatusAndGroupBookingIsNullAndCreatedDateBefore(
                                BookingStatus.PENDING_PAYMENT, now.minus(PAYMENT_WINDOW)).stream(),
                        bookingRepository.findAllByStatusAndGroupBookingIsNotNullAndCreatedDateBefore(
                                BookingStatus.PENDING_PAYMENT, now.minus(GROUP_HOLD)).stream())
                .forEach(booking -> booking.setStatus(BookingStatus.CANCELLED_BY_CLIENT));
    }

    @Override
    public void markNoShows() {
        bookingRepository.findAllByStatusAndStartTimeBefore(
                        BookingStatus.CONFIRMED, Instant.now().minus(CancellationPolicy.NO_SHOW_AFTER))
                .forEach(booking -> booking.setStatus(BookingStatus.NO_SHOW));
    }

    private BookingDto toDto(Booking booking, User viewer) {
        BookingDto dto = toDto(booking);
        if (booking.getClient().getId().equals(viewer.getId())) {
            dto.setRefundOnCancel(CancellationPolicy.refundsOnClientCancel(booking, Instant.now()));
            dto.setReviewId(reviewRepository.findIdByBookingId(booking.getId()).orElse(null));
        }
        return dto;
    }

    // Reviews of the whole page are read in one query
    private List<BookingDto> toClientDtos(List<Booking> bookings) {
        if (bookings.isEmpty()) {
            return List.of();
        }
        Map<Long, BookingReview> reviews = reviewRepository.findByBookingIds(bookings.stream().map(Booking::getId).toList())
                .stream()
                .collect(Collectors.toMap(BookingReview::getBookingId, Function.identity()));
        Instant now = Instant.now();
        return bookings.stream().map(booking -> {
            BookingDto dto = toDto(booking);
            BookingReview review = reviews.get(booking.getId());
            dto.setRefundOnCancel(CancellationPolicy.refundsOnClientCancel(booking, now));
            dto.setReviewId(review == null ? null : review.getId());
            dto.setRating(review == null ? null : review.getRating());
            dto.setCanReview(review == null && isReviewable(booking, now));
            return dto;
        }).toList();
    }

    @Override
    public BookingDto toDto(Booking booking) {
        BookingDto dto = bookingMapper.toDto(booking);
        if (booking.getStatus() == BookingStatus.PENDING_PAYMENT) {
            dto.setPaymentUrl(properties.webappLink("/pay/" + booking.getId()));
        }
        return dto;
    }

    private static boolean isReviewable(Booking booking, Instant now) {
        return booking.getStatus() == BookingStatus.DONE
                && booking.getDoneAt() != null
                && booking.getDoneAt().plus(ReviewService.REVIEW_WINDOW).isAfter(now);
    }

    private void remind(Booking booking) {
        booking.setReminderSent(true);
        botNotifier.notify(booking.getClient().getTelegramId(),
                "⏰ Eslatma: %s da %s — %s. Kelganingizda QR kodni ko'rsating".formatted(
                        BotText.dayTime(booking.getStartTime()), booking.getBarber().getDisplayName(),
                        booking.getService().getName()),
                List.of(List.of(InlineButton.openApp("Bronni ko'rish",
                        properties.webappLink("/bookings/" + booking.getId())))));
    }

    private Booking findWithDetails(Long id) {
        return bookingRepository.findWithDetailsById(id)
                .orElseThrow(() -> new NotFoundException("Bron topilmadi"));
    }

    private List<List<InlineButton>> dayOffOptions(Booking booking) {
        return List.of(
                List.of(InlineButton.openApp("Pulni qaytarish ✅ (avtomatik)",
                        properties.webappLink("/bookings/" + booking.getId()))),
                List.of(InlineButton.openApp("Keyingi bo'sh vaqtga o'tkazish",
                        properties.webappLink("/barbers/" + booking.getBarber().getId() + "/book"))),
                List.of(InlineButton.openApp("Yaqin sartaroshni ko'rish", properties.webappLink("/"))));
    }

    private void notifyBarber(Booking booking, String text) {
        botNotifier.notify(booking.getBarber().getUser().getTelegramId(), text);
    }

    private static void requireCancellable(Booking booking) {
        if (!CancellationPolicy.isCancellable(booking)) {
            throw new ConflictException("Bu bronni bekor qilib bo'lmaydi");
        }
    }

    private void requireHomeServiceIfNeeded(BarberProfile barber, BookingSaveDto dto) {
        if (dto.getType() != BookingType.HOME) {
            return;
        }
        if (!barber.getHomeServiceEnabled()) {
            throw new BadRequestException("Bu sartarosh uyga bormaydi");
        }
        if (dto.getHomeAddress() == null || dto.getHomeAddress().isBlank()) {
            throw new BadRequestException("Uy manzilini kiriting");
        }
    }

    private void requireFreeSlot(BarberProfile barber, BarberService service, Instant startTime) {
        LocalDateTime local = LocalDateTime.ofInstant(startTime, ZoneId.systemDefault());
        if (!slotService.isFree(barber.getId(), local.toLocalDate(), local.toLocalTime(), service.getId())) {
            throw new ConflictException("Bu vaqt band, boshqa vaqtni tanlang");
        }
    }
}
