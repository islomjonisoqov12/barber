package uz.barber.criteria;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import uz.barber.criteria.base.GenericCriteria;

/**
 * The client's own bookings: "upcoming" (not finished yet) or "past".
 */
@Getter
@Setter
public class BookingCriteria extends GenericCriteria {

    private static final String UPCOMING = "upcoming";

    @Pattern(regexp = "upcoming|past", message = "status upcoming yoki past bo'lishi kerak")
    private String status = UPCOMING;

    public boolean isUpcoming() {
        return UPCOMING.equals(status);
    }
}
