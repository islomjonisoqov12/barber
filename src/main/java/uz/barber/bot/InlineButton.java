package uz.barber.bot;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Telegram inline keyboard button: either opens a Mini App page or sends callback data to the bot.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record InlineButton(
        String text,
        @JsonProperty("callback_data") String callbackData,
        @JsonProperty("web_app") WebApp webApp) {

    public static InlineButton callback(String text, String data) {
        return new InlineButton(text, data, null);
    }

    public static InlineButton openApp(String text, String url) {
        return new InlineButton(text, null, new WebApp(url));
    }

    public record WebApp(String url) {
    }
}
