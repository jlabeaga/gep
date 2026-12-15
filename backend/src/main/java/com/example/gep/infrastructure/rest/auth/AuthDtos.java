package com.example.gep.infrastructure.rest.auth;

import com.example.gep.domain.user.SecurityRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

/**
 * Request and response bodies of the auth endpoints.
 *
 * <p>DTOs are records: immutable, concise and serialised by Jackson out of the box. Bean Validation
 * annotations check the shape of the input; business rules stay in the domain. They also tell
 * springdoc which fields are required in the OpenAPI contract.
 */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password) {
    }

    public record LoginResponse(String accessToken, Instant expiresAt, UserResponse user) {
    }

    public record UserResponse(Long id, String email, String displayName, SecurityRole role) {
    }

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 100) String newPassword) {
    }
}
