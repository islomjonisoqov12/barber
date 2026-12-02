package uz.barber.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uz.barber.domain.Holiday;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    List<Holiday> findAllByOrderByDateDesc(Pageable pageable);

    List<Holiday> findAllByDateBetweenOrderByDateAsc(LocalDate from, LocalDate to);

    List<Holiday> findAllByDate(LocalDate date);

    /**
     * JSON object built by get_holiday_insight() in functions.sql, null when no holiday is ahead.
     */
    @Query(nativeQuery = true, value = "SELECT CAST(get_holiday_insight(CAST(:barberId AS bigint)) AS text)")
    String findInsightJson(Long barberId);
}
