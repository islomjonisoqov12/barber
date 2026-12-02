package uz.barber.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uz.barber.domain.Booking;
import uz.barber.domain.enumeration.BookingStatus;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @EntityGraph(attributePaths = {"barber", "client", "service"})
    Optional<Booking> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"barber", "client", "service"})
    Optional<Booking> findByCheckinCode(String checkinCode);

    /**
     * Finished bookings the client has not reviewed yet and did not postpone.
     */
    @EntityGraph(attributePaths = {"barber", "client", "service"})
    @Query("""
            select b from Booking b
            where b.client.id = :clientId and b.status = :done and b.doneAt > :since
              and (b.reviewSnoozedUntil is null or b.reviewSnoozedUntil < :now)
              and not exists (select r.id from Review r where r.booking = b)
            order by b.doneAt desc
            """)
    List<Booking> findWaitingForReview(Long clientId, BookingStatus done, Instant since, Instant now);

    List<Booking> findAllByStatusAndGroupBookingIsNullAndCreatedDateBefore(BookingStatus status, Instant createdBefore);

    List<Booking> findAllByStatusAndGroupBookingIsNotNullAndCreatedDateBefore(BookingStatus status, Instant createdBefore);

    @EntityGraph(attributePaths = {"barber", "client", "service"})
    List<Booking> findAllByGroupBookingIdOrderByStartTimeAsc(Long groupBookingId);

    /**
     * True when nothing active overlaps the period and the barber has no day off in it (group bookings).
     */
    @Query(nativeQuery = true, value = """
            SELECT NOT barber_day_off(CAST(:barberId AS bigint),
                                      CAST(:from AS timestamptz) AT TIME ZONE 'Asia/Tashkent',
                                      CAST(:to AS timestamptz) AT TIME ZONE 'Asia/Tashkent')
               AND NOT EXISTS (SELECT 1 FROM bookings b
                               WHERE b.barber_id = :barberId AND b.deleted = false
                                 AND b.status IN ('PENDING_PAYMENT', 'CONFIRMED', 'CHECKED_IN')
                                 AND b.start_time < :to AND b.end_time > :from)
            """)
    boolean isPeriodFree(Long barberId, Instant from, Instant to);

    List<Booking> findAllByStatusAndStartTimeBefore(BookingStatus status, Instant startBefore);

    @EntityGraph(attributePaths = {"barber", "service"})
    List<Booking> findAllByClientIdAndStatusIn(Long clientId, List<BookingStatus> statuses, Pageable pageable);

    @EntityGraph(attributePaths = {"barber", "client", "service"})
    List<Booking> findAllByStatusAndReminderSentFalseAndStartTimeBetween(BookingStatus status, Instant from, Instant to);

    /**
     * Bookings that overlap the period [from, to).
     */
    @EntityGraph(attributePaths = "client")
    List<Booking> findAllByBarberIdAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
            Long barberId, List<BookingStatus> statuses, Instant to, Instant from);

    @EntityGraph(attributePaths = {"client", "service"})
    List<Booking> findAllByBarberIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
            Long barberId, Instant from, Instant to);

    @EntityGraph(attributePaths = {"barber", "client", "service"})
    @Query("""
            select b from Booking b
            where (:barberId is null or b.barber.id = :barberId)
              and (:status is null or b.status = :status)
              and (cast(:from as Instant) is null or b.startTime >= :from)
              and (cast(:to as Instant) is null or b.startTime < :to)
            order by b.startTime desc
            """)
    Page<Booking> search(Long barberId, BookingStatus status, Instant from, Instant to, Pageable pageable);

    /**
     * JSON object built by get_barber_stats() in functions.sql.
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(get_barber_stats(CAST(:barberId AS bigint), CAST(:from AS date), CAST(:to AS date)) AS text)
            """)
    String findBarberStatsJson(Long barberId, LocalDate from, LocalDate to);

    /**
     * JSON object built by get_admin_stats() in functions.sql.
     */
    @Query(nativeQuery = true, value = "SELECT CAST(get_admin_stats(CAST(:from AS date), CAST(:to AS date)) AS text)")
    String findAdminStatsJson(LocalDate from, LocalDate to);

    /**
     * Clients who keep smart reminders on and have at least three finished visits.
     */
    @Query("""
            select b.client.id from Booking b
            where b.status = uz.barber.domain.enumeration.BookingStatus.DONE and b.client.smartReminders = true
            group by b.client.id having count(b) >= 3
            """)
    List<Long> findSmartReminderClientIds();

    /**
     * JSON object built by get_client_habits() in functions.sql, null without finished visits.
     */
    @Query(nativeQuery = true, value = "SELECT CAST(get_client_habits(CAST(:clientId AS bigint)) AS text)")
    String findHabitsJson(Long clientId);
}
