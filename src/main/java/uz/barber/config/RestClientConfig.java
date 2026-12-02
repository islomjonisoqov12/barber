package uz.barber.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient telegramRestClient(AppProperties properties) {
        return RestClient.builder()
                .baseUrl("https://api.telegram.org/bot" + properties.telegram().botToken())
                .build();
    }

    /** Telegram serves downloaded files from a separate path. */
    @Bean
    public RestClient telegramFileRestClient(AppProperties properties) {
        return RestClient.builder()
                .baseUrl("https://api.telegram.org/file/bot" + properties.telegram().botToken())
                .build();
    }

    /** OpenAI compatible Groq API: speech to text and chat. */
    @Bean
    public RestClient groqRestClient(AppProperties properties) {
        return RestClient.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.groq().apiKey())
                .build();
    }
}
