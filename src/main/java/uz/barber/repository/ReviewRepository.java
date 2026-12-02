package uz.barber.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uz.barber.domain.Review;
import uz.barber.service.projections.BookingReview;
import uz.barber.service.projections.RatingSummary;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByBookingId(Long bookingId);

    @Query("select r.id from Review r where r.booking.id = :bookingId")
    Optional<Long> findIdByBookingId(Long bookingId);

    @Query("select r.booking.id as bookingId, r.id as id, r.rating as rating from Review r where r.booking.id in :bookingIds")
    List<BookingReview> findByBookingIds(Collection<Long> bookingIds);

    /**
     * The rating counts main reviews only; replies have no rating.
     * Native because JPQL turns "reply is null" into an inner join that never matches.
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(avg(r.rating) AS double precision) AS average, count(*) AS count
            FROM reviews r
            WHERE r.barber_id = :barberId AND r.reply_id IS NULL AND r.deleted = false
            """)
    RatingSummary findRatingSummary(Long barberId);

    /**
     * JSON array of main reviews (newest first) built by get_barber_reviews() in functions.sql.
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(get_barber_reviews(
                CAST(:barberId AS bigint), CAST(:limit AS integer), CAST(:offset AS integer)) AS text)
            """)
    String findBarberReviewsJson(Long barberId, int limit, long offset);

    /**
     * JSON array of the whole reply thread under a review, oldest first.
     */
    @Query(nativeQuery = true, value = "SELECT CAST(get_review_replies(CAST(:rootId AS bigint)) AS text)")
    String findRepliesJson(Long rootId);
}
