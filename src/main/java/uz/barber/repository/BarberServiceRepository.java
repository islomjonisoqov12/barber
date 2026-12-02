package uz.barber.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import uz.barber.domain.BarberService;

public interface BarberServiceRepository extends JpaRepository<BarberService, Long> {

    List<BarberService> findAllByBarberIdOrderByIdAsc(Long barberId);

    List<BarberService> findAllByBarberIdAndActiveTrueOrderByIdAsc(Long barberId);

    List<BarberService> findAllByBarberIdInAndActiveTrueOrderByIdAsc(Collection<Long> barberIds);

    Optional<BarberService> findByIdAndBarberId(Long id, Long barberId);
}
