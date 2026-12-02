package uz.barber.bot;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TelegramUpdate(
        @JsonProperty("update_id") Long updateId,
        Message message,
        @JsonProperty("callback_query") CallbackQuery callbackQuery) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Message(From from, Chat chat, String text, Contact contact, Voice voice) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Voice(@JsonProperty("file_id") String fileId, Integer duration) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record From(Long id) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Chat(Long id) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Contact(
            @JsonProperty("phone_number") String phoneNumber,
            @JsonProperty("user_id") Long userId) {
    }

    /** Sent when an inline button with callback data is pressed. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CallbackQuery(String id, From from, String data) {
    }
}
