package uz.barber.criteria;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import uz.barber.criteria.base.GenericCriteria;
import uz.barber.domain.enumeration.BookingStatus;

@Getter
@Setter
public class AdminBookingCriteria extends GenericCriteria {

    private Long barberId;
    private BookingStatus status;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;
}
