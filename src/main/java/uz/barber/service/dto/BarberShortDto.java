package uz.barber.service.dto;

import java.math.BigDecimal;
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
public class BarberShortDto {

    private Long id;
    private String displayName;
    private String photoUrl;
    private BigDecimal ratingAvg;
    private Integer ratingCount;
}
