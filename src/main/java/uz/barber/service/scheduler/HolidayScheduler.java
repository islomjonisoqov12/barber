package uz.barber.service.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import uz.barber.service.HolidayService;

@Component
@RequiredArgsConstructor
public class HolidayScheduler {

    private final HolidayService holidayService;

    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Tashkent")
    public void warnBeforeHolidays() {
        holidayService.warnUpcoming();
    }
}
