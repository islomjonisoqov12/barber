package uz.barber.repository;

import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import uz.barber.domain.RebookSuggestion;

public interface RebookSuggestionRepository extends JpaRepository<RebookSuggestion, Long> {

    boolean existsByClientIdAndCreatedDateAfter(Long clientId, Instant after);
}
