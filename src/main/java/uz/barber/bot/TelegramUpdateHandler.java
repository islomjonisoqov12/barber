package uz.barber.bot;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.barber.bot.TelegramUpdate.CallbackQuery;
import uz.barber.bot.TelegramUpdate.Message;
import uz.barber.config.AppProperties;
import uz.barber.service.HolidayService;
import uz.barber.service.PredictionService;
import uz.barber.service.ReviewService;
import uz.barber.service.UserService;
import uz.barber.service.dto.BookingDto;
import uz.barber.web.error.ApiException;
import uz.barber.web.error.UnauthorizedException;

@Component
@RequiredArgsConstructor
public class TelegramUpdateHandler {

    private static final String PHONE_VERIFIED = "✅ Raqamingiz tasdiqlandi, ilovaga qayting";
    private static final String NOT_OWN_PHONE = "❌ Faqat o'z raqamingizni yuboring";
    private static final String OPEN_APP_FIRST = "Avval ilovani oching, keyin raqamni ulashing";
    private static final String WELCOME = """
            Assalomu alaykum! 💈
            Yaqin atrofdagi sartaroshni topish, bron qilish yoki navbatga yozilish uchun \
            pastdagi «Ilovani ochish» tugmasini bosing.""";
    private static final String OPEN_APP_BUTTON = "✂️ Ilovani ochish";
    private static final Pattern RATE_DATA =
            Pattern.compile(Pattern.quote(ReviewService.RATE_CALLBACK_PREFIX) + "(\\d+):([1-5])");
    private static final Pattern REBOOK_DATA =
            Pattern.compile(Pattern.quote(PredictionService.REBOOK_CALLBACK_PREFIX) + "(yes|no):(\\d+)");
    private static final Pattern HOLIDAY_DATA =
            Pattern.compile(Pattern.quote(HolidayService.HOLIDAY_MODE_CALLBACK_PREFIX) + "(\\d+)");

    private final AppProperties properties;
    private final UserService userService;
    private final ReviewService reviewService;
    private final PredictionService predictionService;
    private final VoiceBotHandler voiceBotHandler;
    private final HolidayService holidayService;
    private final TelegramBotClient botClient;

    public void handle(String secretToken, TelegramUpdate update) {
        requireValidSecret(secretToken);
        process(update);
    }

    public void process(TelegramUpdate update) {
        Message message = update.message();
        if (message != null && message.contact() != null && message.from() != null) {
            handleContact(message);
        } else if (message != null && message.voice() != null && message.from() != null) {
            voiceBotHandler.onVoice(message);
        } else if (message != null && message.text() != null) {
            sendWelcome(message.chat().id());
        }
        CallbackQuery callback = update.callbackQuery();
        if (callback != null && callback.data() != null && callback.from() != null) {
            handleCallback(callback);
        }
    }

    private void sendWelcome(Long chatId) {
        InlineButton openApp = InlineButton.openApp(OPEN_APP_BUTTON, properties.webappLink("/"));
        botClient.sendMessage(chatId, WELCOME, List.of(List.of(openApp)));
    }

    private void handleContact(Message message) {
        Long senderId = message.from().id();
        if (!Objects.equals(message.contact().userId(), senderId)) {
            botClient.sendMessage(message.chat().id(), NOT_OWN_PHONE);
            return;
        }
        boolean verified = userService.verifyPhone(senderId, message.contact().phoneNumber());
        botClient.sendMessage(message.chat().id(), verified ? PHONE_VERIFIED : OPEN_APP_FIRST);
    }

    private void handleCallback(CallbackQuery callback) {
        Matcher rate = RATE_DATA.matcher(callback.data());
        Matcher rebook = REBOOK_DATA.matcher(callback.data());
        Matcher holiday = HOLIDAY_DATA.matcher(callback.data());
        try {
            if (rate.matches()) {
                handleRating(callback, Long.parseLong(rate.group(1)), Short.parseShort(rate.group(2)));
            } else if (rebook.matches()) {
                handleRebook(callback, "yes".equals(rebook.group(1)), Long.parseLong(rebook.group(2)));
            } else if (holiday.matches()) {
                handleHolidayMode(callback, Long.parseLong(holiday.group(1)));
            } else if (voiceBotHandler.ownsCallback(callback.data())) {
                voiceBotHandler.onCallback(callback).ifPresent(booking -> sendPaymentLink(callback, booking));
            } else {
                botClient.answerCallbackQuery(callback.id(), "Eskirgan tugma");
            }
        } catch (ApiException e) {
            // A button press has no HTTP caller, so the reason goes back to the user as a bot notice
            botClient.answerCallbackQuery(callback.id(), e.getMessage());
        }
    }

    private void handleHolidayMode(CallbackQuery callback, Long holidayId) {
        LocalDate until = holidayService.enableHolidayMode(callback.from().id(), holidayId);
        botClient.answerCallbackQuery(callback.id(), "🌙 Bayram rejimi " + BotText.date(until) + " gacha yoqildi");
    }

    private void handleRebook(CallbackQuery callback, boolean accepted, Long suggestionId) {
        Long chatId = callback.from().id();
        if (!accepted) {
            predictionService.decline(chatId, suggestionId);
            botClient.answerCallbackQuery(callback.id(), "Yaxshi, bu safar boshqa yozmaymiz");
            return;
        }
        sendPaymentLink(callback, predictionService.accept(chatId, suggestionId));
    }

    private void sendPaymentLink(CallbackQuery callback, BookingDto booking) {
        botClient.answerCallbackQuery(callback.id(), "Vaqt band qilindi ✅");
        botClient.sendMessage(callback.from().id(), "📅 %s · %s · %s\nBron 15 daqiqa saqlanadi — depozitni to'lang".formatted(
                        booking.getBarber().getDisplayName(), booking.getServiceName(),
                        BotText.weekdayTime(booking.getStartTime())),
                List.of(List.of(InlineButton.openApp("💳 To'lovga o'tish", booking.getPaymentUrl()))));
    }

    private void handleRating(CallbackQuery callback, long bookingId, short rating) {
        reviewService.rateFromBot(callback.from().id(), bookingId, rating);
        botClient.answerCallbackQuery(callback.id(), "Rahmat! " + rating + "⭐");
        String reviewUrl = properties.webappLink("/review/" + bookingId + "?rating=" + rating);
        botClient.sendMessage(callback.from().id(), "Rahmat! Fikr yoki rasm qo'shasizmi?",
                List.of(List.of(InlineButton.openApp("Izoh yozish", reviewUrl))));
    }

    // Without WEBHOOK_SECRET the webhook is closed (polling mode needs none), otherwise anyone could post updates
    private void requireValidSecret(String secretToken) {
        String secret = properties.telegram().webhookSecret();
        if (secret == null || secret.isBlank()) {
            throw new UnauthorizedException("Webhook o'chirilgan: WEBHOOK_SECRET o'rnatilmagan");
        }
        byte[] expected = secret.getBytes(StandardCharsets.UTF_8);
        byte[] actual = secretToken == null ? new byte[0] : secretToken.getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, actual)) {
            throw new UnauthorizedException("Webhook secret noto'g'ri");
        }
    }
}
