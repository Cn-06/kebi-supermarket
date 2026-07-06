package com.kebi.supermarket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security Configuration (JDK8 Compatible)
 * Provides PasswordEncoder Bean for password encryption
 * Configures security filter chain for API access control
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
            .antMatchers("/api/deepseek/**").permitAll()
            .antMatchers("/api/auth/**").permitAll()
            .antMatchers("/api/users/login").permitAll()
            .antMatchers("/api/users/register").permitAll()
            .antMatchers("/api/users/hash/**").permitAll()
            .antMatchers("/api/members/login").permitAll()
            .antMatchers("/api/products/**").permitAll()
            .antMatchers("/api/categories/**").permitAll()
            .antMatchers("/api/promotions/**").permitAll()
            .antMatchers("/api/payment/**").permitAll()
            .antMatchers("/api/captcha").permitAll()
            .antMatchers("/error").permitAll()
            .antMatchers("/**").permitAll()
            .and()
            .cors();
        
        return http.build();
    }
}
