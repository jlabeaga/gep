package com.example.gep.application.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.example.gep.application.auth.port.AccessTokenIssuer;
import com.example.gep.application.auth.port.PasswordHasher;
import com.example.gep.domain.shared.BusinessRuleException;
import com.example.gep.domain.shared.Email;
import com.example.gep.domain.user.PasswordPolicy;
import com.example.gep.domain.user.SecurityRole;
import com.example.gep.domain.user.UserAccount;
import com.example.gep.domain.user.UserAccountRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Use case test: the ports are mocked with Mockito, so only the orchestration logic is tested.
 * BDD style: given (stubs) / when (call) / then (assertions and verifications).
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    private static final Email EMAIL = Email.of("ana@gep.example");

    @Mock
    UserAccountRepository accounts;
    @Mock
    PasswordHasher passwordHasher;
    @Mock
    AccessTokenIssuer tokenIssuer;
    @InjectMocks
    AuthenticationService service;

    private static UserAccount account(boolean active) {
        return new UserAccount(1L, EMAIL, "hash", SecurityRole.EMPLOYEE, "Ana", active, 0L);
    }

    @Nested
    class Login {

        @Test
        void issues_a_token_for_valid_credentials() {
            AccessToken token = new AccessToken("jwt", Instant.parse("2026-01-01T08:00:00Z"));
            given(accounts.findByEmail(EMAIL)).willReturn(Optional.of(account(true)));
            given(passwordHasher.matches("secret", "hash")).willReturn(true);
            given(tokenIssuer.issue(any())).willReturn(token);

            AuthenticationResult result = service.login(new LoginCommand("Ana@gep.example", "secret"));

            assertThat(result.token()).isEqualTo(token);
            assertThat(result.account().getId()).isEqualTo(1L);
        }

        @Test
        void rejects_a_wrong_password() {
            given(accounts.findByEmail(EMAIL)).willReturn(Optional.of(account(true)));
            given(passwordHasher.matches("wrong", "hash")).willReturn(false);

            assertThatThrownBy(() -> service.login(new LoginCommand(EMAIL.value(), "wrong")))
                    .isInstanceOf(AuthenticationFailedException.class);
            then(tokenIssuer).should(never()).issue(any());
        }

        @Test
        void rejects_an_unknown_email_with_the_same_error() {
            given(accounts.findByEmail(EMAIL)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.login(new LoginCommand(EMAIL.value(), "secret")))
                    .isInstanceOf(AuthenticationFailedException.class);
        }

        @Test
        void rejects_a_malformed_email_without_querying_the_repository() {
            assertThatThrownBy(() -> service.login(new LoginCommand("not-an-email", "secret")))
                    .isInstanceOf(AuthenticationFailedException.class);
            then(accounts).shouldHaveNoInteractions();
        }

        @Test
        void rejects_an_inactive_account() {
            given(accounts.findByEmail(EMAIL)).willReturn(Optional.of(account(false)));

            assertThatThrownBy(() -> service.login(new LoginCommand(EMAIL.value(), "secret")))
                    .isInstanceOf(AuthenticationFailedException.class);
        }
    }

    @Nested
    class ChangePassword {

        @Test
        void stores_the_hash_of_the_new_password() {
            given(accounts.findById(1L)).willReturn(Optional.of(account(true)));
            given(passwordHasher.matches("current", "hash")).willReturn(true);
            given(passwordHasher.hash("newPassw0rd")).willReturn("new-hash");

            service.changePassword(new ChangePasswordCommand(1L, "current", "newPassw0rd"));

            ArgumentCaptor<UserAccount> saved = ArgumentCaptor.forClass(UserAccount.class);
            then(accounts).should().save(saved.capture());
            assertThat(saved.getValue().getPasswordHash()).isEqualTo("new-hash");
        }

        @Test
        void requires_the_current_password() {
            given(accounts.findById(1L)).willReturn(Optional.of(account(true)));
            given(passwordHasher.matches("wrong", "hash")).willReturn(false);

            assertThatThrownBy(() -> service.changePassword(new ChangePasswordCommand(1L, "wrong", "newPassw0rd")))
                    .isInstanceOf(BusinessRuleException.class)
                    .extracting("code").isEqualTo(AuthenticationService.CURRENT_PASSWORD_INVALID);
        }

        @Test
        void enforces_the_password_policy() {
            given(accounts.findById(1L)).willReturn(Optional.of(account(true)));
            given(passwordHasher.matches("current", "hash")).willReturn(true);

            assertThatThrownBy(() -> service.changePassword(new ChangePasswordCommand(1L, "current", "short")))
                    .extracting("code").isEqualTo(PasswordPolicy.WEAK_PASSWORD);
            then(accounts).should(never()).save(any());
        }
    }
}
