package uz.barber.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import uz.barber.domain.Booking;
import uz.barber.domain.enumeration.BookingStatus;

/**
 * Who may cancel a booking and whether the deposit goes back to the client.
 */
final class CancellationPolicy {

    static final Duration FREE_CANCEL_BEFORE = Duration.ofHours(3);
    static final Duration NO_SHOW_AFTER = Duration.ofMinutes(20);
    static final List<BookingStatus> CANCELLABLE = List.of(BookingStatus.PENDING_PAYMENT, BookingStatus.CONFIRMED);

    private CancellationPolicy() {
    }

    static boolean isCancellable(Booking booking) {
        return CANCELLABLE.contains(booking.getStatus());
    }

    /**
     * A paid deposit comes back only when the client cancels more than 3 hours before the start.
     * Later cancellations and no-shows leave it with the barber.
     */
    static boolean refundsOnClientCancel(Booking booking, Instant now) {
        return booking.getStatus() == BookingStatus.CONFIRMED
                && now.plus(FREE_CANCEL_BEFORE).isBefore(booking.getStartTime());
    }
}
