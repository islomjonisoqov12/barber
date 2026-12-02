package uz.barber.service.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class NearbyBarberDto extends BarberShortDto {

    private Double lat;
    private Double lng;
    private String address;
    private BigDecimal distanceKm;
    private Integer queueCount;
    private Integer waitMinutes;
    private Boolean workingNow;
    private Boolean openNow;
    private Boolean homeServiceEnabled;
    private Long homeServiceExtraPrice;
    private List<String> freeSlots;
    private String nextFreeSlot;
    /** The waiting-area camera is on; filled in Java, the camera frames live in memory. */
    private Boolean live;
}
