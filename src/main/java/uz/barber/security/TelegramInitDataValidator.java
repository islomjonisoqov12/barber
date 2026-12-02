package uz.barber.security;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import uz.barber.config.AppProperties;
import uz.barber.service.dto.TelegramUser;
import uz.barber.web.error.UnauthorizedException;

/**
 * Checks Mini App initData as described in
 * https://core.telegram.org/bots/webapps#validating-data-received-via-the-mini-app
 */
@Component
public class TelegramInitDataValidator {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final Duration MAX_AGE = Duration.ofHours(24);

    private final byte[] secretKey;
    private final ObjectMapper objectMapper;

    public TelegramInitDataValidator(AppProperties properties, ObjectMapper objectMapper) {
        this.secretKey = hmac("WebAppData".getBytes(StandardCharsets.UTF_8), properties.telegram().botToken());
        this.objectMapper = objectMapper;
    }

    public TelegramUser validate(String initData) {
        Map<String, String> fields = parse(initData);
        String hash = fields.remove("hash");
        if (hash == null || !isSignedByBot(fields, hash)) {
            throw new UnauthorizedException("Telegram ma'lumotlari noto'g'ri");
        }
        if (isExpired(fields.get("auth_date"))) {
            throw new UnauthorizedException("Sessiya eskirgan, ilovani qayta oching");
        }
        String userJson = fields.get("user");
        if (userJson == null) {
            throw new UnauthorizedException("Telegram foydalanuvchisi topilmadi");
        }
        return objectMapper.readValue(userJson, TelegramUser.class);
    }

    private Map<String, String> parse(String initData) {
        Map<String, String> fields = new TreeMap<>();
        for (String pair : initData.split("&")) {
            int separator = pair.indexOf('=');
            if (separator > 0) {
                fields.put(decode(pair.substring(0, separator)), decode(pair.substring(separator + 1)));
            }
        }
        return fields;
    }

    private boolean isSignedByBot(Map<String, String> sortedFields, String hash) {
        String dataCheckString = sortedFields.entrySet().stream()
                .map(field -> field.getKey() + "=" + field.getValue())
                .collect(Collectors.joining("\n"));
        String expectedHash = HexFormat.of().formatHex(hmac(secretKey, dataCheckString));
        return MessageDigest.isEqual(
                expectedHash.getBytes(StandardCharsets.UTF_8),
                hash.getBytes(StandardCharsets.UTF_8));
    }

    private boolean isExpired(String authDate) {
        try {
            return Instant.ofEpochSecond(Long.parseLong(authDate)).plus(MAX_AGE).isBefore(Instant.now());
        } catch (NumberFormatException e) {
            return true;
        }
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static byte[] hmac(byte[] key, String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(key, HMAC_SHA256));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC-SHA256 is not available", e);
        }
    }
}
