package uz.barber.repository;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import uz.barber.domain.BarberProfile;

public interface BarberProfileRepository extends JpaRepository<BarberProfile, Long> {

    boolean existsByUserId(Long userId);

    Optional<BarberProfile> findByUserId(Long userId);

    /**
     * Locks the barber row so two clients cannot book the same slot at the same moment.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BarberProfile b where b.id = :id")
    Optional<BarberProfile> findByIdForUpdate(Long id);

    /**
     * JSON array built by get_nearby_barbers() in functions.sql.
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(get_nearby_barbers(
                CAST(:lat AS double precision), CAST(:lng AS double precision), CAST(:radiusKm AS double precision),
                CAST(:type AS varchar), CAST(:homeService AS boolean), CAST(:openNow AS boolean),
                CAST(:minRating AS numeric)) AS text)
            """)
    String findNearbyJson(Double lat, Double lng, Double radiusKm, String type,
                          Boolean homeService, Boolean openNow, BigDecimal minRating);

    /**
     * JSON array built by get_barber_slots() in functions.sql; minutes null means avg_service_minutes.
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(get_barber_slots(
                CAST(:barberId AS bigint), CAST(:date AS date), CAST(:minutes AS integer)) AS text)
            """)
    String findSlotsJson(Long barberId, LocalDate date, Integer minutes);

    /**
     * Barbers the client follows or has booked before: the names a voice request most likely mentions.
     */
    @Query("""
            select bp from BarberProfile bp
            where bp.id in (select f.barber.id from Follow f where f.client.id = :clientId)
               or bp.id in (select b.barber.id from Booking b where b.client.id = :clientId)
            """)
    List<BarberProfile> findKnownByClient(Long clientId);

    @Query(nativeQuery = true, value = """
            SELECT * FROM barber_profiles
            WHERE deleted = false
            ORDER BY distance_km(CAST(:lat AS double precision), CAST(:lng AS double precision), lat, lng)
            LIMIT :limit
            """)
    List<BarberProfile> findClosest(Double lat, Double lng, int limit);

    List<BarberProfile> findTop15ByOrderByRatingAvgDescRatingCountDesc();

    @Query(nativeQuery = true, value = """
            SELECT count_free_slots(CAST(:barberId AS bigint), CAST(:from AS date), CAST(:to AS date))
            """)
    int countFreeSlots(Long barberId, LocalDate from, LocalDate to);

    @Query("select bp.user.telegramId from BarberProfile bp")
    List<Long> findAllChatIds();

    @Query("select bp from BarberProfile bp where bp.user.telegramId = :telegramId")
    Optional<BarberProfile> findByTelegramId(Long telegramId);
}
