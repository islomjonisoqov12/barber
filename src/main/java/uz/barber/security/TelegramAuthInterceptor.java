package uz.barber.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import uz.barber.service.UserService;
import uz.barber.service.dto.TelegramUser;
import uz.barber.web.error.UnauthorizedException;

@Component
@RequiredArgsConstructor
public class TelegramAuthInterceptor implements HandlerInterceptor {

    public static final String CURRENT_USER_ATTRIBUTE = "currentUser";
    private static final String SCHEME = "tma ";

    private final TelegramInitDataValidator validator;
    private final UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (CorsUtils.isPreFlightRequest(request)) {
            return true;
        }
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(SCHEME)) {
            throw new UnauthorizedException("Ilovani Telegram orqali oching");
        }
        TelegramUser telegramUser = validator.validate(header.substring(SCHEME.length()));
        request.setAttribute(CURRENT_USER_ATTRIBUTE, userService.getOrCreate(telegramUser));
        return true;
    }
}
