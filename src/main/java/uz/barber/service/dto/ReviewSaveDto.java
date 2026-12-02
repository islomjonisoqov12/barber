package uz.barber.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewSaveDto {

    /** Required when creating; ignored when updating. */
    private Long bookingId;

    @Min(value = 1, message = "Baho 1 dan 5 gacha")
    @Max(value = 5, message = "Baho 1 dan 5 gacha")
    private Short rating;

    @Size(max = 500, message = "Sharh 500 belgidan oshmasin")
    private String text;
}
