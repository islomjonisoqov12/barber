package uz.barber.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.BarberService;
import uz.barber.domain.Booking;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.BookingType;

/**
 * Builds an unpaid booking with its end time, price, deposit and check-in code; used by single and group bookings.
 */
@Component
class BookingFactory {

    Booking newBooking(User client, BarberProfile barber, BarberService service, Instant startTime, BookingType type,
                       boolean chargeHomeExtra) {
        long homeExtra = chargeHomeExtra && type == BookingType.HOME && barber.getHomeServiceExtraPrice() != null
                ? barber.getHomeServiceExtraPrice() : 0;
        long totalPrice = service.getPrice() + homeExtra;
        return Booking.builder()
                .client(client)
                .barber(barber)
                .service(service)
                .type(type)
                .startTime(startTime)
                .endTime(startTime.plus(Duration.ofMinutes(service.getDurationMinutes())))
                .totalPrice(totalPrice)
                .depositAmount(totalPrice * barber.getDepositPercent() / 100)
                .checkinCode(UUID.randomUUID().toString().replace("-", ""))
                .build();
    }
}
