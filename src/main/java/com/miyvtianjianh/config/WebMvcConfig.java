package com.miyvtianjianh.config;

import com.miyvtianjianh.security.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Value("${upload.dir:./uploads}")
    private String uploadDir;

    private static final String[] AUTH_REQUIRED = {
            "/api/v1/users/**",
            "/api/v1/ai/**",
            "/api/v1/orders/**",
            "/api/v1/refunds/**",
            "/api/v1/addresses/**",
            "/api/v1/coupons/mine",
            "/api/v1/coupons/expired",
            "/api/v1/coupons/**/claim",
            "/api/v1/comments/**",
            "/api/v1/service-messages/**",
            "/api/v1/admin/**",
            "/api/v1/upload/**",
    };

    private static final String[] AUTH_EXCLUDED = {
            "/api/v1/auth/**",
            "/api/v1/home",
            "/api/v1/categories",
            "/api/v1/products/**",
            "/api/v1/comments",
            "/api/v1/comments/summary",
            "/api/v1/coupons",
            "/api/v1/payments/callback/**",
            "/api/v1/admin/auth/login",
            "/error",
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns(AUTH_REQUIRED)
                .excludePathPatterns(AUTH_EXCLUDED);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + Paths.get(uploadDir).toAbsolutePath().normalize() + "/");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}