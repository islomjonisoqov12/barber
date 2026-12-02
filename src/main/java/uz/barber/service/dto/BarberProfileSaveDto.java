package uz.barber.service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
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
import uz.barber.domain.enumeration.BarberType;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BarberProfileSaveDto {

    @NotNull(message = "Turini tanlang")
    private BarberType type;

    @NotBlank(message = "Ismni kiriting")
    @Size(max = 64, message = "Ism juda uzun")
    private String displayName;

    @Size(max = 500, message = "Bio 500 belgidan oshmasin")
    private String bio;

    @Min(value = 0, message = "Tajriba manfiy bo'lmaydi")
    @Max(value = 70, message = "Tajriba juda katta")
    private Short experienceYears;

    @NotBlank(message = "Manzilni kiriting")
    @Size(max = 255, message = "Manzil juda uzun")
    private String address;

    @NotNull(message = "Xaritada joyni belgilang")
    @DecimalMin("-90") @DecimalMax("90")
    private Double lat;

    @NotNull(message = "Xaritada joyni belgilang")
    @DecimalMin("-180") @DecimalMax("180")
    private Double lng;

    private Boolean homeServiceEnabled;

    @PositiveOrZero(message = "Narx manfiy bo'lmaydi")
    private Long homeServiceExtraPrice;

    @Min(value = 1, message = "Masofa kamida 1 km")
    @Max(value = 50, message = "Masofa ko'pi bilan 50 km")
    private Integer homeServiceRadiusKm;

    private Boolean groupBookingEnabled;

    /** 30, 50 or 100. */
    private Short depositPercent;
}
