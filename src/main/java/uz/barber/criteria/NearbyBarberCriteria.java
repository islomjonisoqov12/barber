package uz.barber.criteria;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
import uz.barber.domain.enumeration.BarberType;

@Getter
@Setter
public class NearbyBarberCriteria {

    @NotNull(message = "Joylashuv kerak")
    @DecimalMin("-90") @DecimalMax("90")
    private Double lat;

    @NotNull(message = "Joylashuv kerak")
    @DecimalMin("-180") @DecimalMax("180")
    private Double lng;

    @DecimalMin(value = "0.1", message = "Radius juda kichik")
    @DecimalMax(value = "50", message = "Radius ko'pi bilan 50 km")
    private Double radiusKm = 5.0;

    /** When empty, taken from the client's gender. */
    private BarberType type;

    private Boolean homeService;

    private Boolean openNow;

    @DecimalMin("0") @DecimalMax("5")
    private BigDecimal minRating;
}
