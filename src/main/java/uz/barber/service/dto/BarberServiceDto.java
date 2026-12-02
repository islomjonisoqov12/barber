package uz.barber.service.dto;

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
public class BarberServiceDto {

    private Long id;
    private String name;
    private Long price;
    private Integer durationMinutes;
    private Boolean active;
}
