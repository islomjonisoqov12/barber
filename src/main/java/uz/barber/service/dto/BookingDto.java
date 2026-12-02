package uz.barber.service.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uz.barber.domain.enumeration.BookingStatus;
import uz.barber.domain.enumeration.BookingType;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingDto {

    private Long id;
    private BarberShortDto barber;
    private UserShortDto client;
    private Long serviceId;
    private String serviceName;
    private Double barberLat;
    private Double barberLng;
    private BookingType type;
    private String homeAddress;
    private Instant startTime;
    private Instant endTime;
    private Long totalPrice;
    private Long depositAmount;
    private BookingStatus status;
    private String checkinCode;
    private String paymentUrl;
    /** Whether cancelling now returns the deposit; set for the client only. */
    private Boolean refundOnCancel;
    /** The client's review of this booking, if written. */
    private Long reviewId;
    /** Stars of that review; set in the client's booking list. */
    private Short rating;
    /** The client can still review it (done, not reviewed, within 7 days). */
    private Boolean canReview;
}
