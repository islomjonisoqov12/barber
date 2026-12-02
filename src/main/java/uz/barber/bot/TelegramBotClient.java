package uz.barber.bot;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramBotClient {

    private final RestClient telegramRestClient;
    private final RestClient telegramFileRestClient;
    private volatile String botUsername;

    public void sendMessage(Long chatId, String text) {
        call("/sendMessage", Map.of("chat_id", chatId, "text", text));
    }

    public void sendMessage(Long chatId, String text, List<List<InlineButton>> keyboard) {
        call("/sendMessage", Map.of(
                "chat_id", chatId,
                "text", text,
                "reply_markup", Map.of("inline_keyboard", keyboard)));
    }

    public void answerCallbackQuery(String callbackQueryId, String text) {
        call("/answerCallbackQuery", Map.of("callback_query_id", callbackQueryId, "text", text));
    }

    /** Returns updates newer than offset; empty when there are none or Telegram is unreachable. */
    public List<TelegramUpdate> getUpdates(long offset) {
        try {
            UpdatesResponse response = telegramRestClient.post()
                    .uri("/getUpdates")
                    .body(Map.of("offset", offset, "timeout", 0))
                    .retrieve()
                    .body(UpdatesResponse.class);
            return response == null || response.result() == null ? List.of() : response.result();
        } catch (RestClientResponseException e) {
            log.warn("Telegram getUpdates failed: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
        } catch (RestClientException e) {
            log.warn("Telegram getUpdates failed: {}", e.getClass().getSimpleName());
        }
        return List.of();
    }

    /**
     * The bot's @username (getMe, asked once); empty while Telegram cannot be reached.
     */
    public Optional<String> botUsername() {
        if (botUsername == null) {
            try {
                MeResponse me = telegramRestClient.get().uri("/getMe").retrieve().body(MeResponse.class);
                botUsername = me == null || me.result() == null ? null : me.result().username();
            } catch (RestClientException e) {
                log.warn("Telegram getMe failed: {}", e.getClass().getSimpleName());
            }
        }
        return Optional.ofNullable(botUsername);
    }

    /**
     * Downloads a file the user sent (getFile, then the file itself); empty when Telegram fails.
     */
    public Optional<byte[]> downloadFile(String fileId) {
        try {
            FileResponse file = telegramRestClient.post()
                    .uri("/getFile")
                    .body(Map.of("file_id", fileId))
                    .retrieve()
                    .body(FileResponse.class);
            if (file == null || file.result() == null) {
                return Optional.empty();
            }
            return Optional.ofNullable(telegramFileRestClient.get()
                    .uri("/" + file.result().filePath())
                    .retrieve()
                    .body(byte[].class));
        } catch (RestClientException e) {
            log.warn("Telegram file download failed: {}", e.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record MeResponse(BotInfo result) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record BotInfo(String username) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record FileResponse(FileInfo result) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record FileInfo(@JsonProperty("file_path") String filePath) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record UpdatesResponse(List<TelegramUpdate> result) {
    }

    private void call(String method, Map<String, Object> body) {
        try {
            telegramRestClient.post()
                    .uri(method)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            log.warn("Telegram {} failed: {} {}", method, e.getStatusCode(), e.getResponseBodyAsString());
        } catch (RestClientException e) {
            // The exception message contains the request URL, which includes the bot token
            log.warn("Telegram {} failed: {}", method, e.getClass().getSimpleName());
        }
    }
}
