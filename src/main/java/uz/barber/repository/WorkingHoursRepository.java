package uz.barber.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import uz.barber.domain.WorkingHours;

public interface WorkingHoursRepository extends JpaRepository<WorkingHours, Long> {

    List<WorkingHours> findAllByBarberId(Long barberId);
}
