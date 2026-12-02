package uz.barber.config;

import jakarta.validation.constraints.NotBlank;
import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(Telegram telegram, Groq groq, @NotBlank String uploadDir, @NotBlank String webappUrl) {

    public Path uploadPath() {
        return Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public String webappLink(String path) {
        return webappUrl.replaceAll("/+$", "") + path;
    }

    /**
     * @param webhookSecret empty in polling mode, which closes the webhook
     */
    /**
     * @param apiKey empty turns voice booking off
     */
    public record Groq(String apiKey) {

        public boolean enabled() {
            return apiKey != null && !apiKey.isBlank();
        }
    }

    public record Telegram(@NotBlank String botToken, String webhookSecret) {
    }
}
