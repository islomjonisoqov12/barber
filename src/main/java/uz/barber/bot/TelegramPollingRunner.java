package uz.barber.bot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Pulls bot messages from Telegram when no public webhook URL is available (local development).
 * Telegram refuses getUpdates while a webhook is set, so only one of the two modes works at a time.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.telegram.polling", havingValue = "true")
public class TelegramPollingRunner {

    private final TelegramBotClient botClient;
    private final TelegramUpdateHandler updateHandler;

    private long offset;

    @Scheduled(fixedDelay = 1000)
    public void poll() {
        for (TelegramUpdate update : botClient.getUpdates(offset)) {
            offset = update.updateId() + 1;
            try {
                updateHandler.process(update);
            } catch (RuntimeException e) {
                log.warn("Bot update {} failed: {}", update.updateId(), e.getMessage());
            }
        }
    }
}
