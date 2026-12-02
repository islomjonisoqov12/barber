package uz.barber.bot;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Sends bot messages off the request thread, so a slow Telegram API never delays a response.
 */
@Component
@RequiredArgsConstructor
public class BotNotifier {

    // Telegram allows about 30 messages per second; ~25 leaves a margin
    private static final long BROADCAST_PAUSE_MS = 40;

    private final TelegramBotClient botClient;

    @Async
    public void notify(Long chatId, String text) {
        botClient.sendMessage(chatId, text);
    }

    @Async
    public void notify(Long chatId, String text, List<List<InlineButton>> keyboard) {
        botClient.sendMessage(chatId, text, keyboard);
    }

    @Async
    public void broadcast(List<Long> chatIds, String text) {
        for (Long chatId : chatIds) {
            botClient.sendMessage(chatId, text);
            pause();
        }
    }

    /** Personal messages, each with its own buttons. */
    @Async
    public void broadcast(List<BotMessage> messages) {
        for (BotMessage message : messages) {
            botClient.sendMessage(message.chatId(), message.text(), message.keyboard());
            pause();
        }
    }

    private static void pause() {
        try {
            Thread.sleep(BROADCAST_PAUSE_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
