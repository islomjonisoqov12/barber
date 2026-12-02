package uz.barber.service.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import uz.barber.service.BookingService;

@Component
@RequiredArgsConstructor
public class BookingScheduler {

    private static final long EVERY_MINUTE_MS = 60_000;

    private final BookingService bookingService;

    @Scheduled(fixedDelay = EVERY_MINUTE_MS)
    public void expireUnpaidBookings() {
        bookingService.expireUnpaid();
    }

    @Scheduled(fixedDelay = EVERY_MINUTE_MS)
    public void markNoShows() {
        bookingService.markNoShows();
    }

    @Scheduled(fixedDelay = EVERY_MINUTE_MS)
    public void sendReminders() {
        bookingService.sendReminders();
    }
}
