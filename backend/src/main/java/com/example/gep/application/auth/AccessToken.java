package com.example.gep.application.auth;

import java.time.Instant;

/** A signed access token and its expiry. */
public record AccessToken(String value, Instant expiresAt) {
}
