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
public class SlotDto {

    public static final String FREE = "FREE";

    private String time;
    /** FREE, BUSY or DAY_OFF, computed by get_barber_slots() in functions.sql. */
    private String status;
}
