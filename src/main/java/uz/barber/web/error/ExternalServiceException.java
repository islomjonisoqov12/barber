package uz.barber.web.error;

import org.springframework.http.HttpStatus;

/**
 * An outside API (Groq, Telegram files) failed; the user may simply try again.
 */
public class ExternalServiceException extends ApiException {

    public ExternalServiceException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }
}
