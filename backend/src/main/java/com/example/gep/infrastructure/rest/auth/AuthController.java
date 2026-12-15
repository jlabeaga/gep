package com.example.gep.infrastructure.rest.auth;

import com.example.gep.application.auth.AuthenticationService;
import com.example.gep.application.auth.ChangePasswordCommand;
import com.example.gep.application.auth.LoginCommand;
import com.example.gep.infrastructure.rest.auth.AuthDtos.ChangePasswordRequest;
import com.example.gep.infrastructure.rest.auth.AuthDtos.LoginRequest;
import com.example.gep.infrastructure.rest.auth.AuthDtos.LoginResponse;
import com.example.gep.infrastructure.rest.auth.AuthDtos.UserResponse;
import com.example.gep.infrastructure.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Driving (input) adapter: translates HTTP into use case calls and domain results into DTOs.
 * No business logic here.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Login and current user")
class AuthController {

    private final AuthenticationService authenticationService;
    private final AuthRestMapper mapper;
    private final CurrentUser currentUser;

    AuthController(AuthenticationService authenticationService, AuthRestMapper mapper, CurrentUser currentUser) {
        this.authenticationService = authenticationService;
        this.mapper = mapper;
        this.currentUser = currentUser;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Authenticates with email and password and returns a JWT access token")
    LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return mapper.toResponse(authenticationService.login(new LoginCommand(request.email(), request.password())));
    }

    @GetMapping("/me")
    @Operation(summary = "Returns the authenticated user")
    UserResponse me() {
        return mapper.toResponse(authenticationService.currentUser(currentUser.userId()));
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Changes the password of the authenticated user")
    void changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authenticationService.changePassword(
                new ChangePasswordCommand(currentUser.userId(), request.currentPassword(), request.newPassword()));
    }
}
