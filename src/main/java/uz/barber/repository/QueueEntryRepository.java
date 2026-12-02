package uz.barber.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uz.barber.domain.QueueEntry;
import uz.barber.domain.enumeration.QueueStatus;

public interface QueueEntryRepository extends JpaRepository<QueueEntry, Long> {

    List<QueueStatus> ACTIVE = List.of(QueueStatus.WAITING, QueueStatus.IN_SERVICE);

    long countByBarberIdAndStatusIn(Long barberId, List<QueueStatus> statuses);

    default int countActive(Long barberId) {
        return (int) countByBarberIdAndStatusIn(barberId, ACTIVE);
    }

    @EntityGraph(attributePaths = {"client", "booking"})
    List<QueueEntry> findAllByBarberIdAndStatusInOrderByPositionAsc(Long barberId, List<QueueStatus> statuses);

    default List<QueueEntry> findActive(Long barberId) {
        return findAllByBarberIdAndStatusInOrderByPositionAsc(barberId, ACTIVE);
    }

    Optional<QueueEntry> findFirstByClientIdAndStatusIn(Long clientId, List<QueueStatus> statuses);

    @Query("select coalesce(max(q.position), 0) from QueueEntry q where q.barber.id = :barberId")
    int findMaxPosition(Long barberId);

    /**
     * Average length in minutes of the barber's last 20 finished services; null when there are none.
     */
    @Query(nativeQuery = true, value = """
            SELECT avg(extract(epoch FROM recent.finished_at - recent.started_at) / 60)
            FROM (
                SELECT q.started_at, q.finished_at
                FROM queue_entries q
                WHERE q.barber_id = :barberId AND q.status = 'DONE' AND q.started_at IS NOT NULL
                ORDER BY q.finished_at DESC
                LIMIT 20
            ) recent
            """)
    Double findRecentAverageMinutes(Long barberId);
}
