package uz.barber.service.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Built by get_admin_stats() in functions.sql.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminStatsDto {

    private Long users;
    private Long clients;
    private Long barbers;
    private Long bookings;
    private List<DayCountDto> daily;
}
