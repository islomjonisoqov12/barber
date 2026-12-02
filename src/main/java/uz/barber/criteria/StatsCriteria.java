package uz.barber.criteria;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Inclusive date range; the last 30 days when not given.
 */
@Getter
@Setter
public class StatsCriteria {

    private static final int DEFAULT_DAYS = 30;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;

    public LocalDate fromOrDefault() {
        return from != null ? from : toOrDefault().minusDays(DEFAULT_DAYS - 1);
    }

    public LocalDate toOrDefault() {
        return to != null ? to : LocalDate.now();
    }
}
