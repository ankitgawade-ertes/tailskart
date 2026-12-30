package com.tailskart.shared.config;

import com.tailskart.shared.domain.Enums;
import com.tailskart.shared.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private final TailskartProperties props;

    public WebConfig(TailskartProperties props) {
        this.props = props;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        List<String> origins = props.getCorsOriginList();
        registry.addMapping("/**")
                .allowedOriginPatterns(origins.isEmpty() ? new String[]{"*"} : origins.toArray(String[]::new))
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        if ("local".equalsIgnoreCase(props.getStorageDriver())) {
            String uploadsPath = Path.of("uploads").toAbsolutePath().toUri().toString();
            registry.addResourceHandler("/uploads/**").addResourceLocations(uploadsPath);
        }
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, Enums.Pet.class, source -> Enums.Pet.valueOf(source.trim().toUpperCase()));
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
                if (SAFE_METHODS.contains(req.getMethod())) return true;
                String origin = req.getHeader("Origin");
                List<String> allowed = props.getCorsOriginList();
                if (origin != null && !allowed.contains("*") && !allowed.contains(origin)) {
                    throw new ApiException(HttpStatus.FORBIDDEN, "Request origin not allowed", "bad_origin");
                }
                return true;
            }
        }).addPathPatterns("/v1/**");
    }
}
