package uz.barber.service.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uz.barber.domain.enumeration.QueueStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueueDto {

    private Long barberId;
    private String barberName;
    private Double lat;
    private Double lng;
    private Boolean workingNow;
    private Integer avgServiceMinutes;
    private Integer size;
    /** People before the viewer (or before a newcomer when the viewer is not in the queue). */
    private Integer ahead;
    private Integer waitMinutes;
    private QueueStatus myStatus;
    /** Only for the barber's own queue. */
    private List<QueueEntryDto> entries;
}
