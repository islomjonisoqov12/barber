package uz.barber.config;

import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;
import uz.barber.security.CurrentUserArgumentResolver;
import uz.barber.security.TelegramAuthInterceptor;
import uz.barber.service.FileStorageService;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private static final String FRONTEND_LOCATION = "classpath:/static/";
    private static final String INDEX_PAGE = "index.html";

    private final TelegramAuthInterceptor telegramAuthInterceptor;
    private final CurrentUserArgumentResolver currentUserArgumentResolver;
    private final AppProperties properties;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(telegramAuthInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/telegram/webhook", "/api/camera/**");
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(currentUserArgumentResolver);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(FileStorageService.URL_PREFIX + "**")
                .addResourceLocations("file:" + properties.uploadPath() + "/");
        registry.addResourceHandler("/**")
                .addResourceLocations(FRONTEND_LOCATION)
                .resourceChain(true)
                .addResolver(new SpaPageResolver());
    }

    /**
     * The React router owns paths like /barbers/5, so an unknown path outside /api gets index.html.
     */
    private static final class SpaPageResolver extends PathResourceResolver {

        @Override
        protected Resource getResource(String resourcePath, Resource location) throws IOException {
            Resource resource = super.getResource(resourcePath, location);
            if (resource != null || resourcePath.startsWith("api/")) {
                return resource;
            }
            return super.getResource(INDEX_PAGE, location);
        }
    }
}
