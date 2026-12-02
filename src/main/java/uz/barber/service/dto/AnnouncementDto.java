package uz.barber.service.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uz.barber.domain.enumeration.AnnouncementType;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnouncementDto {

    private Long id;
    private BarberShortDto barber;
    private AnnouncementType type;
    private String text;
    private Instant offFrom;
    private Instant offTo;
    private Instant createdDate;
}
