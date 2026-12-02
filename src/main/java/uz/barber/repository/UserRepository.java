package uz.barber.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uz.barber.domain.User;
import uz.barber.service.projections.HolidayTarget;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByTelegramId(Long telegramId);

    /**
     * Clients with smart reminders on, each with the barber of most of their finished visits.
     */
    @Query(nativeQuery = true, value = """
            SELECT DISTINCT ON (u.id) u.telegram_id AS telegramId, bp.id AS barberId, bp.display_name AS barberName
            FROM users u
            JOIN bookings b ON b.client_id = u.id AND b.status = 'DONE' AND b.deleted = false
            JOIN barber_profiles bp ON bp.id = b.barber_id AND bp.deleted = false
            WHERE u.deleted = false AND u.smart_reminders = true
            GROUP BY u.id, u.telegram_id, bp.id, bp.display_name
            ORDER BY u.id, count(*) DESC
            """)
    List<HolidayTarget> findHolidayTargets();
}
