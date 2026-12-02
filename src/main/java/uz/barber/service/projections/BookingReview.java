package uz.barber.service.projections;

/**
 * The review a client left on one of their bookings.
 */
public interface BookingReview {

    Long getBookingId();

    Long getId();

    Short getRating();
}
