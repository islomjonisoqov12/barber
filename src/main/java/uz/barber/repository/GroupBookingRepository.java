package uz.barber.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import uz.barber.domain.GroupBooking;

public interface GroupBookingRepository extends JpaRepository<GroupBooking, Long> {

    @EntityGraph(attributePaths = {"barber", "organizer", "service"})
    Optional<GroupBooking> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"barber", "organizer", "service"})
    Optional<GroupBooking> findByInviteCode(String inviteCode);
}
