package uz.barber.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import uz.barber.domain.PortfolioPhoto;

public interface PortfolioPhotoRepository extends JpaRepository<PortfolioPhoto, Long> {

    List<PortfolioPhoto> findAllByBarberIdOrderByIdAsc(Long barberId);

    Optional<PortfolioPhoto> findByIdAndBarberId(Long id, Long barberId);

    long countByBarberId(Long barberId);
}
