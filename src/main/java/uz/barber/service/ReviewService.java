package uz.barber.service;

import java.time.Duration;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import uz.barber.criteria.base.GenericCriteria;
import uz.barber.domain.Booking;
import uz.barber.domain.User;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.ReviewDto;
import uz.barber.service.dto.ReviewSaveDto;

public interface ReviewService {

    /** Callback data of the bot rating buttons: "rate:<bookingId>:<stars>". */
    String RATE_CALLBACK_PREFIX = "rate:";

    /** A finished booking can be reviewed for this long after it is done. */
    Duration REVIEW_WINDOW = Duration.ofDays(7);

    List<ReviewDto> getBarberReviews(Long barberId, GenericCriteria criteria);

    List<ReviewDto> getReplies(Long reviewId);

    /**
     * Only for a finished (DONE) booking of the client, once, within 7 days.
     */
    ReviewDto create(User user, ReviewSaveDto dto);

    ReviewDto update(User user, Long id, ReviewSaveDto dto);

    ReviewDto uploadPhoto(User user, Long id, MultipartFile file);

    /**
     * Only the barber of the review and the author of the main review can reply.
     */
    ReviewDto reply(User user, Long id, String text);

    /**
     * Finished bookings waiting for the client's review.
     */
    List<BookingDto> getPending(User user);

    /**
     * Hides the in-app review request for this booking for 24 hours.
     */
    void snooze(User user, Long bookingId);

    /**
     * Asks the client in the bot to rate a booking that has just been finished.
     */
    void requestReview(Booking booking);

    /**
     * Saves a rating chosen with the bot's inline buttons.
     */
    void rateFromBot(Long telegramId, Long bookingId, short rating);
}
