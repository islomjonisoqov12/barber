package uz.barber.service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Built by get_barber_stats() in functions.sql.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BarberStatsDto {

    private Long bookings;
    private Long revenue;
    private Long cancelled;
    private Long noShow;
    private Long walkIns;
    private BigDecimal ratingAvg;
    private Integer ratingCount;
    private Long followers;
    private List<DayCountDto> daily;
    private List<DayCountDto> followersDaily;
    private List<HeatCell> heatmap;
    /** The three least busy working hours, e.g. [10, 14, 15]. */
    private List<Integer> quietHours;
    /** The next holiday and last year's pre-holiday week; null when no holiday is ahead. */
    private HolidayInsight holidayInsight;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HeatCell {

        /** ISO day of week: 1 = Monday. */
        private Integer dayOfWeek;
        private Integer hour;
        private Long count;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HolidayInsight {

        private String holidayName;
        private LocalDate holidayDate;
        /** Null when the same holiday is not recorded for last year. */
        private LocalDate lastYearDate;
        /** Bookings in the 7 days before last year's holiday. */
        private Long lastYearBookings;
        /** An ordinary week before that, for comparison. */
        private Long usualWeekBookings;
    }
}
