package uz.barber.service.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A holiday the admin adds every year (Eid dates move), used for the pre-holiday rush warnings.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HolidayDto {

    private Long id;

    @NotBlank(message = "Bayram nomini kiriting")
    @Size(max = 64, message = "Nom juda uzun")
    private String name;

    @NotNull(message = "Sanani tanlang")
    @FutureOrPresent(message = "O'tgan sanani tanlab bo'lmaydi")
    private LocalDate date;
}
