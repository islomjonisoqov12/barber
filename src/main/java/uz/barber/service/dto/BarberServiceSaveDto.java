package uz.barber.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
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
public class BarberServiceSaveDto {

    @NotBlank(message = "Xizmat nomini kiriting")
    @Size(max = 64, message = "Xizmat nomi juda uzun")
    private String name;

    @NotNull(message = "Narxni kiriting")
    @PositiveOrZero(message = "Narx manfiy bo'lmaydi")
    private Long price;

    @NotNull(message = "Davomiylikni kiriting")
    @Min(value = 5, message = "Davomiylik kamida 5 daqiqa")
    @Max(value = 600, message = "Davomiylik ko'pi bilan 600 daqiqa")
    private Integer durationMinutes;

    private Boolean active;
}
