package uz.barber.service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uz.barber.domain.enumeration.BookingType;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingSaveDto {

    @NotNull(message = "Sartaroshni tanlang")
    private Long barberId;

    @NotNull(message = "Xizmatni tanlang")
    private Long serviceId;

    @NotNull(message = "Vaqtni tanlang")
    @Future(message = "O'tgan vaqtni tanlab bo'lmaydi")
    private Instant startTime;

    @NotNull(message = "Xizmat joyini tanlang")
    private BookingType type;

    @Size(max = 255, message = "Manzil juda uzun")
    private String homeAddress;

    @DecimalMin("-90") @DecimalMax("90")
    private Double homeLat;

    @DecimalMin("-180") @DecimalMax("180")
    private Double homeLng;
}
