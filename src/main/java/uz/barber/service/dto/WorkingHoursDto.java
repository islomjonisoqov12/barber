package uz.barber.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One day of the weekly schedule; used both for reading and for saving the week.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkingHoursDto {

    /** 1 = Monday ... 7 = Sunday. */
    @NotNull
    @Min(1)
    @Max(7)
    private Short dayOfWeek;

    @NotNull
    private Boolean open;

    private LocalTime openTime;
    private LocalTime closeTime;
    private LocalTime breakFrom;
    private LocalTime breakTo;
}
