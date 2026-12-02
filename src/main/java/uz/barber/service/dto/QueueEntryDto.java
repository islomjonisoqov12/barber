package uz.barber.service.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uz.barber.domain.enumeration.QueueSource;
import uz.barber.domain.enumeration.QueueStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueueEntryDto {

    private Long id;
    private Integer position;
    private QueueStatus status;
    private QueueSource source;
    private UserShortDto client;
    private Long bookingId;
    private Instant startedAt;
}
