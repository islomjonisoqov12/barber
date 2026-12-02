package uz.barber.service.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * A followed barber as get_client_follows() in functions.sql builds it.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class FollowDto extends BarberShortDto {

    /** Null when the client location is unknown. */
    private BigDecimal distanceKm;
    /** OPEN, CLOSED or DAY_OFF right now. */
    private String status;
    private Integer queueCount;
    /** Text of the newest announcement of the last 7 days. */
    private String lastAnnouncement;
    /** Whether the client gets the bot messages of this barber. */
    private Boolean notify;
}
