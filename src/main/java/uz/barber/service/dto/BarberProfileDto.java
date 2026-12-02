package uz.barber.service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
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
public class BarberProfileDto {

    private Long id;
    private BarberType type;
    private String displayName;
    private String bio;
    private Short experienceYears;
    private String photoUrl;
    private String address;
    private Double lat;
    private Double lng;
    private Integer avgServiceMinutes;
    private Boolean workingNow;
    private Boolean homeServiceEnabled;
    private Long homeServiceExtraPrice;
    private Integer homeServiceRadiusKm;

    private Boolean groupBookingEnabled;
    private Short depositPercent;
    /** Last day of holiday mode (longer hours), null when off. */
    private LocalDate holidayModeUntil;
    private BigDecimal ratingAvg;
    private Integer ratingCount;
    private Integer queueCount;
    private Integer waitMinutes;
    private Boolean following;
    private Boolean own;
}
