package com.example.gep.infrastructure.rest.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.example.gep.application.auth.AccessToken;
import com.example.gep.application.auth.AuthenticationFailedException;
import com.example.gep.application.auth.AuthenticationResult;
import com.example.gep.application.auth.AuthenticationService;
import com.example.gep.application.auth.ChangePasswordCommand;
import com.example.gep.domain.shared.Email;
import com.example.gep.domain.user.SecurityRole;
import com.example.gep.domain.user.UserAccount;
import com.example.gep.support.RestAdapterTest;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Web slice test with {@link MockMvcTester}, the AssertJ flavour of MockMvc: HTTP mapping,
 * JSON (de)serialisation, validation, security and error translation, with the use case mocked.
 */
@RestAdapterTest(AuthController.class)
@Import(AuthRestMapperImpl.class)
class AuthControllerTest {

    private static final UserAccount ANA =
            new UserAccount(7L, Email.of("ana@gep.example"), "hash", SecurityRole.MANAGER, "Ana", true, 0L);

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    AuthenticationService authenticationService;

    @Test
    void login_returns_the_token_and_the_user() {
        given(authenticationService.login(any())).willReturn(
                new AuthenticationResult(ANA, new AccessToken("jwt-value", Instant.parse("2026-05-01T10:00:00Z"))));

        assertThat(mvc.post().uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "ana@gep.example", "password": "secret"}
                        """))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.accessToken", value -> value.assertThat().isEqualTo("jwt-value"))
                .hasPathSatisfying("$.user.role", value -> value.assertThat().isEqualTo("MANAGER"));
    }

    @Test
    void login_with_invalid_body_returns_validation_problem() {
        assertThat(mvc.post().uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "not-an-email", "password": ""}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .hasPathSatisfying("$.code", value -> value.assertThat().isEqualTo("VALIDATION_FAILED"))
                .hasPathSatisfying("$.errors.length()", value -> value.assertThat().isEqualTo(2));
    }

    @Test
    void login_with_wrong_credentials_returns_401_problem() {
        given(authenticationService.login(any())).willThrow(new AuthenticationFailedException());

        assertThat(mvc.post().uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "ana@gep.example", "password": "wrong"}
                        """))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .bodyJson()
                .hasPathSatisfying("$.code", value -> value.assertThat().isEqualTo("INVALID_CREDENTIALS"));
    }

    @Test
    void me_requires_authentication() {
        assertThat(mvc.get().uri("/api/auth/me"))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .bodyJson()
                .hasPathSatisfying("$.code", value -> value.assertThat().isEqualTo("UNAUTHENTICATED"));
    }

    @Test
    void me_returns_the_user_of_the_token() {
        given(authenticationService.currentUser(7L)).willReturn(ANA);

        assertThat(mvc.get().uri("/api/auth/me").with(jwt().jwt(token -> token.subject("7"))))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.email", value -> value.assertThat().isEqualTo("ana@gep.example"));
    }

    @Test
    void change_password_passes_the_current_user_id() {
        assertThat(mvc.put().uri("/api/auth/password")
                .with(jwt().jwt(token -> token.subject("7")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"currentPassword": "old", "newPassword": "newPassw0rd"}
                        """))
                .hasStatus(HttpStatus.NO_CONTENT);

        then(authenticationService).should().changePassword(new ChangePasswordCommand(7L, "old", "newPassw0rd"));
    }
}
