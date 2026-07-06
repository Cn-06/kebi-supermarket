package com.kebi.supermarket.config;

import com.kebi.supermarket.interceptor.JwtAuthInterceptor;
import com.kebi.supermarket.interceptor.RateLimitInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {
    
    private final JwtAuthInterceptor jwtAuthInterceptor;
    private final RateLimitInterceptor rateLimitInterceptor;
    
    public InterceptorConfig(JwtAuthInterceptor jwtAuthInterceptor, RateLimitInterceptor rateLimitInterceptor) {
        this.jwtAuthInterceptor = jwtAuthInterceptor;
        this.rateLimitInterceptor = rateLimitInterceptor;
    }
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/**",
                        "/api/users/login",
                        "/api/users/register",
                        "/api/users/hash/**",
                        "/api/members/login",
                        "/api/products/**",
                        "/api/categories/**",
                        "/api/promotions/**",
                        "/api/payment/**",
                        "/api/captcha",
                        "/api/deepseek/**",
                        "/api/zhipu/**",
                        "/api/dashboard/**",
                        "/api/statistics/**",
                        "/api/notification/**",
                        "/error"
                );
        
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/products/**",
                        "/api/categories/**",
                        "/api/promotions/**",
                        "/api/captcha",
                        "/api/deepseek/**",
                        "/api/zhipu/**",
                        "/api/dashboard/**",
                        "/api/statistics/**",
                        "/api/notification/**",
                        "/error"
                );
    }
}
