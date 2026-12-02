package uz.barber.service.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import uz.barber.service.PredictionService;

@Component
@RequiredArgsConstructor
public class PredictionScheduler {

    private final PredictionService predictionService;

    @Scheduled(cron = "0 0 10 * * *", zone = "Asia/Tashkent")
    public void suggestRebooking() {
        predictionService.suggestDue();
    }
}
