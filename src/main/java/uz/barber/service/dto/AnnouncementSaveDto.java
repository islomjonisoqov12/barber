package uz.barber.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class AnnouncementSaveDto {

    @NotNull(message = "E'lon turini tanlang")
    private AnnouncementType type;

    @NotBlank(message = "Matnni kiriting")
    @Size(max = 500, message = "Matn 500 belgidan oshmasin")
    private String text;

    /** Required for DAY_OFF: the period when the barber does not work. */
    private Instant offFrom;
    private Instant offTo;
}
