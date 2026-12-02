package uz.barber.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import uz.barber.criteria.BookingCriteria;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.Booking;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.PaymentProvider;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.BookingSaveDto;

public interface BookingService {

    BookingDto create(User user, BookingSaveDto dto);

    /**
     * Visible to the client who booked and to the barber.
     */
    BookingDto get(User user, Long id);

    /**
     * A booking as its client sees it, with the payment link while unpaid (group seats).
     */
    BookingDto toDto(Booking booking);

    /**
     * Pays the deposit (demo mode) and confirms the booking.
     */
    BookingDto pay(User user, Long id, PaymentProvider provider);

    BookingDto cancelByClient(User user, Long id);

    BookingDto cancelByBarber(User user, Long id);

    List<BookingDto> getBarberBookings(User user, LocalDate date);

    /**
     * The client's own bookings: upcoming ones soonest first, past ones newest first.
     */
    List<BookingDto> getMine(User user, BookingCriteria criteria);

    /**
     * Moves a booking to another free time while cancelling it would still be free.
     */
    BookingDto reschedule(User user, Long id, Instant startTime);

    /**
     * Cancels every booking in a day-off period, refunds deposits and offers the clients other options.
     */
    void cancelForDayOff(BarberProfile barber, Instant from, Instant to);

    /**
     * Barber scans the client's QR code: the booking is checked in and joins the live queue.
     */
    BookingDto checkIn(User user, String code);

    /**
     * Cancels bookings that were not paid in time (scheduled job).
     */
    void expireUnpaid();

    /**
     * Marks confirmed bookings without a check-in as NO_SHOW (scheduled job).
     */
    void markNoShows();

    /**
     * Reminds clients about confirmed bookings that start within the next hour (scheduled job).
     */
    void sendReminders();
}
