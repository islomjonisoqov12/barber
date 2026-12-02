package uz.barber.service.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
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
public class GroupBookingSaveDto {

    @NotNull(message = "Sartaroshni tanlang")
    private Long barberId;

    @NotNull(message = "Xizmatni tanlang")
    private Long serviceId;

    @Size(max = 64, message = "Nom juda uzun")
    private String title;

    @NotNull(message = "Kunni tanlang")
    @FutureOrPresent(message = "O'tgan kunni tanlab bo'lmaydi")
    private LocalDate date;

    @NotNull(message = "Boshlanish vaqtini tanlang")
    private LocalTime startTime;

    @NotNull(message = "Odamlar sonini kiriting")
    @Min(value = 2, message = "Kamida 2 kishi")
    @Max(value = 12, message = "Ko'pi bilan 12 kishi")
    private Short seatsCount;

    @NotNull(message = "Joyni tanlang")
    private BookingType placeType;

    @Size(max = 255, message = "Manzil juda uzun")
    private String homeAddress;
}
