package uz.barber.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import uz.barber.bot.BotNotifier;
import uz.barber.bot.InlineButton;
import uz.barber.criteria.base.GenericCriteria;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.Booking;
import uz.barber.domain.Review;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.BookingStatus;
import uz.barber.repository.BookingRepository;
import uz.barber.repository.ReviewRepository;
import uz.barber.repository.UserRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.FileStorageService;
import uz.barber.service.ReviewService;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.ReviewDto;
import uz.barber.service.dto.ReviewSaveDto;
import uz.barber.service.mapper.BookingMapper;
import uz.barber.service.mapper.ReviewMapper;
import uz.barber.service.projections.RatingSummary;
import uz.barber.web.error.BadRequestException;
import uz.barber.web.error.ConflictException;
import uz.barber.web.error.ForbiddenException;
import uz.barber.web.error.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private static final TypeReference<List<ReviewDto>> REVIEW_LIST = new TypeReference<>() {
    };
    private static final Duration SNOOZE = Duration.ofHours(24);

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final ReviewMapper reviewMapper;
    private final BookingMapper bookingMapper;
    private final BotNotifier botNotifier;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ReviewDto> getBarberReviews(Long barberId, GenericCriteria criteria) {
        String json = reviewRepository.findBarberReviewsJson(
                barberId, criteria.getSize(), criteria.getPageable().getOffset());
        return objectMapper.readValue(json, REVIEW_LIST);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewDto> getReplies(Long reviewId) {
        return objectMapper.readValue(reviewRepository.findRepliesJson(reviewId), REVIEW_LIST);
    }

    @Override
    public ReviewDto create(User user, ReviewSaveDto dto) {
        RoleGuard.requireClient(user);
        if (dto.getBookingId() == null || dto.getRating() == null) {
            throw new BadRequestException("Bron va bahoni kiriting");
        }
        return reviewMapper.toDto(createReview(user, dto));
    }

    @Override
    public ReviewDto update(User user, Long id, ReviewSaveDto dto) {
        Review review = requireOwnMainReview(user, id);
        requireReviewableBooking(user, review.getBooking().getId());
        reviewMapper.partialUpdate(review, dto);
        updateRating(review.getBarber());
        return reviewMapper.toDto(review);
    }

    @Override
    public ReviewDto uploadPhoto(User user, Long id, MultipartFile file) {
        Review review = requireOwnMainReview(user, id);
        review.setPhotoUrl(fileStorageService.storeImage(file));
        return reviewMapper.toDto(review);
    }

    @Override
    public ReviewDto reply(User user, Long id, String text) {
        Review parent = reviewRepository.findById(id).orElseThrow(() -> new NotFoundException("Sharh topilmadi"));
        Review root = rootOf(parent);
        boolean isBarber = root.getBarber().getUser().getId().equals(user.getId());
        boolean isAuthor = root.getAuthor().getId().equals(user.getId());
        if (!isBarber && !isAuthor) {
            throw new ForbiddenException("Faqat sharh muallifi va sartarosh javob yoza oladi");
        }
        Review reply = Review.builder().reply(parent).author(user).barber(root.getBarber()).text(text).build();
        reviewRepository.save(reply);
        Long otherSide = isBarber ? root.getAuthor().getTelegramId() : root.getBarber().getUser().getTelegramId();
        botNotifier.notify(otherSide, "💬 %s sharhga javob yozdi: %s".formatted(user.getFirstName(), text));
        return reviewMapper.toDto(reply);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingDto> getPending(User user) {
        RoleGuard.requireClient(user);
        Instant now = Instant.now();
        return bookingMapper.toDto(bookingRepository.findWaitingForReview(
                user.getId(), BookingStatus.DONE, now.minus(REVIEW_WINDOW), now));
    }

    @Override
    public void snooze(User user, Long bookingId) {
        RoleGuard.requireClient(user);
        requireReviewableBooking(user, bookingId).setReviewSnoozedUntil(Instant.now().plus(SNOOZE));
    }

    @Override
    public void requestReview(Booking booking) {
        List<InlineButton> stars = IntStream.rangeClosed(1, 5)
                .mapToObj(n -> InlineButton.callback(n + "⭐", RATE_CALLBACK_PREFIX + booking.getId() + ":" + n))
                .toList();
        botNotifier.notify(booking.getClient().getTelegramId(),
                booking.getBarber().getDisplayName() + " bilan seans tugadi ✂️ Baholang:", List.of(stars));
    }

    @Override
    public void rateFromBot(Long telegramId, Long bookingId, short rating) {
        User user = userRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> new NotFoundException("Foydalanuvchi topilmadi"));
        createReview(user, ReviewSaveDto.builder().bookingId(bookingId).rating(rating).build());
    }

    private Review createReview(User user, ReviewSaveDto dto) {
        Booking booking = requireReviewableBooking(user, dto.getBookingId());
        if (reviewRepository.existsByBookingId(booking.getId())) {
            throw new ConflictException("Bu bronga sharh allaqachon yozilgan");
        }
        Review review = Review.builder().booking(booking).author(user).barber(booking.getBarber()).build();
        reviewMapper.partialUpdate(review, dto);
        reviewRepository.save(review);
        updateRating(booking.getBarber());
        botNotifier.notify(booking.getBarber().getUser().getTelegramId(), "⭐ Yangi sharh: %d⭐ — %s%s".formatted(
                review.getRating(), user.getFirstName(), review.getText() == null ? "" : ": " + review.getText()));
        return review;
    }

    private Booking requireReviewableBooking(User user, Long bookingId) {
        Booking booking = bookingRepository.findWithDetailsById(bookingId)
                .orElseThrow(() -> new NotFoundException("Bron topilmadi"));
        if (!booking.getClient().getId().equals(user.getId())) {
            throw new ForbiddenException("Bu bron sizniki emas");
        }
        if (booking.getStatus() != BookingStatus.DONE) {
            throw new ForbiddenException("Sharh faqat xizmat tugagandan keyin yoziladi");
        }
        if (booking.getDoneAt().plus(REVIEW_WINDOW).isBefore(Instant.now())) {
            throw new ForbiddenException("Sharh yozish muddati o'tgan (7 kun)");
        }
        return booking;
    }

    private Review requireOwnMainReview(User user, Long id) {
        Review review = reviewRepository.findById(id).orElseThrow(() -> new NotFoundException("Sharh topilmadi"));
        if (review.getReply() != null || !review.getAuthor().getId().equals(user.getId())) {
            throw new ForbiddenException("Bu sharh sizniki emas");
        }
        return review;
    }

    private void updateRating(BarberProfile barber) {
        RatingSummary summary = reviewRepository.findRatingSummary(barber.getId());
        barber.setRatingAvg(summary.getAverage() == null
                ? null
                : BigDecimal.valueOf(summary.getAverage()).setScale(1, RoundingMode.HALF_UP));
        barber.setRatingCount(summary.getCount().intValue());
    }

    private static Review rootOf(Review review) {
        Review root = review;
        while (root.getReply() != null) {
            root = root.getReply();
        }
        return root;
    }
}
