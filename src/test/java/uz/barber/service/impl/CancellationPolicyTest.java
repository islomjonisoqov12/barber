package uz.barber.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import uz.barber.domain.Booking;
import uz.barber.domain.enumeration.BookingStatus;

class CancellationPolicyTest {

    private static final Instant NOW = Instant.parse("2025-05-01T10:00:00Z");

    @Test
    void refundsWhenClientCancelsMoreThanThreeHoursBefore() {
        Booking booking = booking(BookingStatus.CONFIRMED, NOW.plus(Duration.ofHours(3)).plusSeconds(1));

        assertThat(CancellationPolicy.refundsOnClientCancel(booking, NOW)).isTrue();
    }

    @Test
    void keepsDepositWhenExactlyThreeHoursAreLeft() {
        Booking booking = booking(BookingStatus.CONFIRMED, NOW.plus(Duration.ofHours(3)));

        assertThat(CancellationPolicy.refundsOnClientCancel(booking, NOW)).isFalse();
    }

    @Test
    void keepsDepositWhenLessThanThreeHoursAreLeft() {
        Booking booking = booking(BookingStatus.CONFIRMED, NOW.plus(Duration.ofMinutes(90)));

        assertThat(CancellationPolicy.refundsOnClientCancel(booking, NOW)).isFalse();
    }

    @Test
    void nothingToRefundWhenDepositWasNotPaid() {
        Booking booking = booking(BookingStatus.PENDING_PAYMENT, NOW.plus(Duration.ofDays(1)));

        assertThat(CancellationPolicy.refundsOnClientCancel(booking, NOW)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = BookingStatus.class, names = {"PENDING_PAYMENT", "CONFIRMED"})
    void unpaidAndConfirmedBookingsCanBeCancelled(BookingStatus status) {
        assertThat(CancellationPolicy.isCancellable(booking(status, NOW))).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = BookingStatus.class, names = {"PENDING_PAYMENT", "CONFIRMED"}, mode = EnumSource.Mode.EXCLUDE)
    void startedOrClosedBookingsCannotBeCancelled(BookingStatus status) {
        assertThat(CancellationPolicy.isCancellable(booking(status, NOW))).isFalse();
    }

    private static Booking booking(BookingStatus status, Instant startTime) {
        return Booking.builder().status(status).startTime(startTime).build();
    }
}
