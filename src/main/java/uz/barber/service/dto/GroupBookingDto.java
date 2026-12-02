package uz.barber.service.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uz.barber.domain.enumeration.BookingType;
import uz.barber.domain.enumeration.GroupBookingStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBookingDto {

    private Long id;
    private String title;
    private BarberShortDto barber;
    private UserShortDto organizer;
    private String serviceName;
    private LocalDate date;
    private LocalTime startTime;
    private BookingType placeType;
    private String homeAddress;
    private Short seatsCount;
    /** Telegram link that opens the Mini App on the join page. */
    private String inviteLink;
    /** Computed from the seats: FULL when every seat is paid, CANCELLED when none is left. */
    private GroupBookingStatus status;
    private Long totalPrice;
    /** Deposits of the seats nobody has paid yet ("I pay for everyone"). */
    private Long unpaidDeposit;
    /** Whether the viewer organized it. */
    private Boolean own;
    /** One booking per seat, in time order; a seat still in the organizer's name and unpaid is free to take. */
    private List<BookingDto> seats;
}
