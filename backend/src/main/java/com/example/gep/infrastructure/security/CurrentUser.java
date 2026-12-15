package com.example.gep.infrastructure.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Gives REST adapters the identity of the authenticated user, read from the validated JWT.
 * Use cases receive plain ids, so they never touch the security context.
 */
@Component
public class CurrentUser {

    public Long userId() {
        return Long.valueOf(jwt().getSubject());
    }

    private Jwt jwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        throw new IllegalStateException("No authenticated user in the security context");
    }
}
