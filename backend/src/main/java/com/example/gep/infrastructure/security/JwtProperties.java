package com.example.gep.infrastructure.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Typed configuration ({@code gep.security.jwt.*} in application.yml).
 *
 * @param secret HMAC-SHA256 key, at least 32 bytes. Must come from an environment variable outside local setups.
 * @param ttl    lifetime of an access token
 * @param issuer value of the {@code iss} claim
 */
@ConfigurationProperties("gep.security.jwt")
public record JwtProperties(String secret, Duration ttl, String issuer) {

    public JwtProperties {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("gep.security.jwt.secret must have at least 32 characters");
        }
    }
}
