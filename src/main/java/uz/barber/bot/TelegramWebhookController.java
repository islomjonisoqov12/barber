package uz.barber.bot;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TelegramWebhookController {

    private static final String SECRET_HEADER = "X-Telegram-Bot-Api-Secret-Token";

    private final TelegramUpdateHandler updateHandler;

    @PostMapping("/api/telegram/webhook")
    public ResponseEntity<Void> onUpdate(@RequestHeader(name = SECRET_HEADER, required = false) String secretToken,
                                         @RequestBody TelegramUpdate update) {
        updateHandler.handle(secretToken, update);
        return ResponseEntity.ok().build();
    }
}
