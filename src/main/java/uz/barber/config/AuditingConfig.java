package uz.barber.config;

import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import uz.barber.domain.User;
import uz.barber.security.TelegramAuthInterceptor;

@Configuration
@EnableJpaAuditing
public class AuditingConfig {

    // Outside an HTTP request (scheduled jobs) there is no current user, so created_by stays null
    @Bean
    public AuditorAware<Long> auditorAware() {
        return () -> Optional.ofNullable(RequestContextHolder.getRequestAttributes())
                .map(attributes -> (User) attributes.getAttribute(
                        TelegramAuthInterceptor.CURRENT_USER_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST))
                .map(User::getId);
    }
}
