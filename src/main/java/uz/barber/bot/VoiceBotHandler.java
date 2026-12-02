package uz.barber.bot;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.barber.bot.TelegramUpdate.CallbackQuery;
import uz.barber.bot.TelegramUpdate.Message;
import uz.barber.config.AppProperties;
import uz.barber.service.dto.BarberShortDto;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.VoiceBookingDto;
import uz.barber.voice.VoiceBookingService;
import uz.barber.web.error.ApiException;

/**
 * Voice messages to the bot: shows what was understood and always asks for confirmation.
 * Buttons carry the whole proposal ("voice:barberId:serviceId:epochSecond"), so nothing is kept in memory.
 */
@Component
@RequiredArgsConstructor
public class VoiceBotHandler {

    private static final String PREFIX = "voice:";
    private static final String CANCEL_DATA = PREFIX + "no";
    private static final Pattern PICK_DATA = Pattern.compile(Pattern.quote(PREFIX) + "(\\d+):(\\d+):(\\d+)");

    private final VoiceBookingService voiceBookingService;
    private final TelegramBotClient botClient;
    private final AppProperties properties;

    public boolean ownsCallback(String data) {
        return data.startsWith(PREFIX);
    }

    public void onVoice(Message message) {
        Long chatId = message.chat().id();
        if (message.voice().duration() != null && message.voice().duration() > VoiceBookingService.MAX_SECONDS) {
            botClient.sendMessage(chatId, "Ovozli xabar 1 daqiqadan oshmasin");
            return;
        }
        Optional<byte[]> audio = botClient.downloadFile(message.voice().fileId());
        if (audio.isEmpty()) {
            botClient.sendMessage(chatId, "Ovozni yuklab bo'lmadi, qayta yuboring");
            return;
        }
        try {
            reply(chatId, voiceBookingService.fromTelegram(message.from().id(), audio.get()));
        } catch (ApiException e) {
            botClient.sendMessage(chatId, e.getMessage());
        }
    }

    /**
     * Confirm or pick a time: books it unpaid. Empty when the client cancelled.
     */
    public Optional<BookingDto> onCallback(CallbackQuery callback) {
        if (CANCEL_DATA.equals(callback.data())) {
            botClient.answerCallbackQuery(callback.id(), "Bekor qilindi");
            return Optional.empty();
        }
        Matcher pick = PICK_DATA.matcher(callback.data());
        if (!pick.matches()) {
            botClient.answerCallbackQuery(callback.id(), "Eskirgan tugma");
            return Optional.empty();
        }
        return Optional.of(voiceBookingService.confirm(callback.from().id(), Long.parseLong(pick.group(1)),
                Long.parseLong(pick.group(2)), Instant.ofEpochSecond(Long.parseLong(pick.group(3)))));
    }

    private void reply(Long chatId, VoiceBookingDto dto) {
        String heard = "🎙 Eshitdim: «%s»\n".formatted(dto.getTranscript());
        if (dto.getBarber() == null) {
            botClient.sendMessage(chatId, heard + "Qaysi sartaroshga?", barberButtons(dto.getBarberOptions()));
            return;
        }
        String summary = heard + "%s · %s · %s".formatted(dto.getBarber().getDisplayName(), dto.getServiceName(),
                BotText.money(dto.getPrice()));
        if (dto.getStartTime() != null) {
            botClient.sendMessage(chatId, summary + "\n🕐 " + BotText.weekdayTime(dto.getStartTime()) + ". Tasdiqlaysizmi?",
                    List.of(List.of(pickButton("✅ Tasdiqlash", dto, dto.getStartTime())), otherTimeRow(dto)));
            return;
        }
        botClient.sendMessage(chatId, summary + "\n" + timeQuestion(dto), alternativeButtons(dto));
    }

    private static String timeQuestion(VoiceBookingDto dto) {
        if (dto.getAlternatives().isEmpty()) {
            return "Yaqin kunlarda bo'sh vaqt yo'q.";
        }
        return dto.getRequestedTime() == null
                ? "Qaysi vaqtga yozay? Eng yaqin bo'sh vaqtlar:"
                : BotText.weekdayTime(dto.getRequestedTime()) + " band. Eng yaqin bo'sh vaqtlar:";
    }

    private List<List<InlineButton>> alternativeButtons(VoiceBookingDto dto) {
        List<List<InlineButton>> rows = new ArrayList<>();
        dto.getAlternatives().forEach(time -> rows.add(List.of(pickButton("🕐 " + BotText.weekdayTime(time), dto, time))));
        rows.add(otherTimeRow(dto));
        return rows;
    }

    private List<InlineButton> otherTimeRow(VoiceBookingDto dto) {
        return List.of(
                InlineButton.openApp("Boshqa vaqt", properties.webappLink("/barbers/" + dto.getBarber().getId() + "/book")),
                InlineButton.callback("❌ Bekor", CANCEL_DATA));
    }

    private List<List<InlineButton>> barberButtons(List<BarberShortDto> barbers) {
        return barbers.stream()
                .map(barber -> List.of(InlineButton.openApp(barber.getDisplayName(),
                        properties.webappLink("/barbers/" + barber.getId() + "/book"))))
                .toList();
    }

    private static InlineButton pickButton(String text, VoiceBookingDto dto, Instant time) {
        return InlineButton.callback(text,
                PREFIX + dto.getBarber().getId() + ":" + dto.getServiceId() + ":" + time.getEpochSecond());
    }
}
