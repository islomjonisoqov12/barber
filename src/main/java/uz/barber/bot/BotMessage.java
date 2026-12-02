package uz.barber.bot;

import java.util.List;

/**
 * One personal message of a broadcast.
 */
public record BotMessage(Long chatId, String text, List<List<InlineButton>> keyboard) {
}
