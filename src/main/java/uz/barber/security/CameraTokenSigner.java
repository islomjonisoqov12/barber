package uz.barber.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;
import uz.barber.config.AppProperties;
import uz.barber.web.error.UnauthorizedException;

/**
 * Signed link for the camera page. The camera usually runs on a spare phone in a plain browser,
 * where there is no Telegram initData, so the link itself carries the barber id: "barberId.expiresAt.signature".
 */
@Component
public class CameraTokenSigner {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final Duration VALID_FOR = Duration.ofDays(7);
    private static final Pattern PAYLOAD = Pattern.compile("(\\d{1,18})\\.(\\d{1,12})");

    private final SecretKeySpec key;

    public CameraTokenSigner(AppProperties properties) {
        byte[] secret = ("camera:" + properties.telegram().botToken()).getBytes(StandardCharsets.UTF_8);
        this.key = new SecretKeySpec(secret, HMAC_SHA256);
    }

    public String issue(Long barberId) {
        String payload = barberId + "." + Instant.now().plus(VALID_FOR).getEpochSecond();
        return payload + "." + sign(payload);
    }

    /**
     * @return the barber id of a valid, unexpired token
     */
    public Long verify(String token) {
        int signatureStart = token.lastIndexOf('.');
        String payload = signatureStart < 0 ? "" : token.substring(0, signatureStart);
        Matcher fields = PAYLOAD.matcher(payload);
        if (!fields.matches() || !isSigned(payload, token.substring(signatureStart + 1))) {
            throw new UnauthorizedException("Kamera havolasi noto'g'ri");
        }
        if (Instant.ofEpochSecond(Long.parseLong(fields.group(2))).isBefore(Instant.now())) {
            throw new UnauthorizedException("Kamera havolasi eskirgan, panelda yangisini oling");
        }
        return Long.parseLong(fields.group(1));
    }

    private boolean isSigned(String payload, String signature) {
        return MessageDigest.isEqual(
                sign(payload).getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(key);
            byte[] signature = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC-SHA256 is not available", e);
        }
    }
}
