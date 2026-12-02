package uz.barber.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uz.barber.domain.Follow;

public interface FollowRepository extends JpaRepository<Follow, Long> {

    boolean existsByClientIdAndBarberId(Long clientId, Long barberId);

    Optional<Follow> findByClientIdAndBarberId(Long clientId, Long barberId);

    @Query("select f.client.telegramId from Follow f where f.barber.id = :barberId and f.notify = true")
    List<Long> findNotifiedChatIds(Long barberId);

    /**
     * JSON array built by get_client_follows() in functions.sql.
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(get_client_follows(
                CAST(:clientId AS bigint), CAST(:lat AS double precision), CAST(:lng AS double precision)) AS text)
            """)
    String findFollowsJson(Long clientId, Double lat, Double lng);
}
