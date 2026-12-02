package uz.barber.service.dto;

import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * What a voice request was understood as, checked by the backend. Nothing is booked yet:
 * the client confirms startTime or picks one of the alternatives.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoiceBookingDto {

    private String transcript;
    /** Null when the barber is unclear; barberOptions then lists whom the client may mean. */
    private BarberShortDto barber;
    private List<BarberShortDto> barberOptions;
    private Long serviceId;
    private String serviceName;
    private Long price;
    /** The time the client asked for, if any. */
    private Instant requestedTime;
    /** Set when the requested time is free. */
    private Instant startTime;
    /** Up to 3 nearest free times. */
    private List<Instant> alternatives;
}
