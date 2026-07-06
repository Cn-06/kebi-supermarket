package com.kebi.supermarket.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

@Configuration
public class JwtConfig {

    @Value("${jwt.secret:kebi-supermarket-secret-key-2024-please-change-in-production-environment}")
    private String secret;

    @Value("${jwt.expiration:86400000}")
    private long expiration;

    @PostConstruct
    public void init() {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("JWT secret key must be at least 32 characters long. " +
                "Please set a secure JWT_SECRET environment variable.");
        }
        
        if (secret.contains("please-change-in-production")) {
            System.err.println("WARNING: Using default JWT secret key. " +
                "Please set a secure JWT_SECRET environment variable in production!");
        }
    }

    public String getSecret() {
        return secret;
    }

    public long getExpiration() {
        return expiration;
    }
}