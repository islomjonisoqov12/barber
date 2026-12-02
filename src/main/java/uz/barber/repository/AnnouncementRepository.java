package uz.barber.repository;

import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uz.barber.domain.Announcement;
import uz.barber.domain.enumeration.AnnouncementType;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    /**
     * Day-offs that are not over yet and other announcements newer than {@code since}.
     */
    @Query("""
            select a from Announcement a
            where a.barber.id = :barberId
              and ((a.type = :dayOff and a.offTo > :now) or (a.type <> :dayOff and a.createdDate > :since))
            order by a.createdDate desc
            """)
    List<Announcement> findActive(Long barberId, AnnouncementType dayOff, Instant now, Instant since);

    @EntityGraph(attributePaths = "barber")
    @Query("""
            select a from Announcement a
            where a.barber.id in (select f.barber.id from Follow f where f.client.id = :clientId)
            order by a.createdDate desc
            """)
    List<Announcement> findFeed(Long clientId, Pageable pageable);
}
