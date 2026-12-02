package uz.barber.voice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import uz.barber.web.error.ExternalServiceException;

/**
 * Groq's free OpenAI compatible API: Whisper speech to text and an LLM that answers in JSON.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GroqClient {

    private static final String SPEECH_MODEL = "whisper-large-v3";
    private static final String CHAT_MODEL = "llama-3.3-70b-versatile";
    private static final String FAILED = "Ovozni hozir tanib bo'lmadi, birozdan keyin qayta urinib ko'ring";

    private final RestClient groqRestClient;

    /**
     * Uzbek speech to text. The prompt lists words Whisper should expect, such as barber names.
     */
    public String transcribe(byte[] audio, String fileName, String prompt) {
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("file", new NamedResource(audio, fileName));
        form.add("model", SPEECH_MODEL);
        form.add("language", "uz");
        form.add("prompt", prompt);
        try {
            Transcription result = groqRestClient.post()
                    .uri("/audio/transcriptions")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(form)
                    .retrieve()
                    .body(Transcription.class);
            return result == null || result.text() == null ? "" : result.text().trim();
        } catch (RestClientException e) {
            throw failure("transcription", e);
        }
    }

    /**
     * One chat turn in JSON mode; returns the JSON text the model wrote.
     */
    public String chatJson(String systemPrompt, String userText) {
        Map<String, Object> body = Map.of(
                "model", CHAT_MODEL,
                "temperature", 0,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userText)));
        try {
            ChatResponse result = groqRestClient.post()
                    .uri("/chat/completions")
                    .body(body)
                    .retrieve()
                    .body(ChatResponse.class);
            if (result == null || result.choices() == null || result.choices().isEmpty()) {
                throw new ExternalServiceException(FAILED);
            }
            return result.choices().get(0).message().content();
        } catch (RestClientException e) {
            throw failure("chat", e);
        }
    }

    private static ExternalServiceException failure(String call, RestClientException e) {
        if (e instanceof RestClientResponseException response) {
            log.warn("Groq {} failed: {} {}", call, response.getStatusCode(), response.getResponseBodyAsString());
        } else {
            log.warn("Groq {} failed: {}", call, e.getClass().getSimpleName());
        }
        return new ExternalServiceException(FAILED);
    }

    /** Multipart needs a file name; Groq picks the audio format from its extension. */
    private static final class NamedResource extends ByteArrayResource {

        private final String fileName;

        private NamedResource(byte[] bytes, String fileName) {
            super(bytes);
            this.fileName = fileName;
        }

        @Override
        public String getFilename() {
            return fileName;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Transcription(String text) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ChatResponse(List<Choice> choices) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Choice(ChatMessage message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ChatMessage(String content) {
    }
}
