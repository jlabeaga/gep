package com.example.gep.application.auth;

import com.example.gep.application.auth.port.AccessTokenIssuer;
import com.example.gep.application.auth.port.PasswordHasher;
import com.example.gep.domain.shared.BusinessRuleException;
import com.example.gep.domain.shared.Email;
import com.example.gep.domain.shared.ResourceNotFoundException;
import com.example.gep.domain.user.PasswordPolicy;
import com.example.gep.domain.user.UserAccount;
import com.example.gep.domain.user.UserAccountRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication use cases: log in, read the current user, change the password.
 *
 * <p>Application services orchestrate: they load aggregates through ports, call domain logic and
 * save the result. They hold no business rules of their own and know nothing about HTTP or JWT.
 */
@Service
@Transactional
public class AuthenticationService {

    public static final String CURRENT_PASSWORD_INVALID = "CURRENT_PASSWORD_INVALID";

    private final UserAccountRepository accounts;
    private final PasswordHasher passwordHasher;
    private final AccessTokenIssuer tokenIssuer;

    public AuthenticationService(UserAccountRepository accounts, PasswordHasher passwordHasher,
            AccessTokenIssuer tokenIssuer) {
        this.accounts = accounts;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
    }

    @Transactional(readOnly = true)
    public AuthenticationResult login(LoginCommand command) {
        UserAccount account = parseEmail(command.email())
                .flatMap(accounts::findByEmail)
                .filter(UserAccount::canLogIn)
                .filter(found -> passwordHasher.matches(command.password(), found.getPasswordHash()))
                .orElseThrow(AuthenticationFailedException::new);
        return new AuthenticationResult(account, tokenIssuer.issue(account));
    }

    @Transactional(readOnly = true)
    public UserAccount currentUser(Long userId) {
        return findAccount(userId);
    }

    public void changePassword(ChangePasswordCommand command) {
        UserAccount account = findAccount(command.userId());
        if (!passwordHasher.matches(command.currentPassword(), account.getPasswordHash())) {
            throw new BusinessRuleException(CURRENT_PASSWORD_INVALID, "The current password is not correct");
        }
        PasswordPolicy.check(command.newPassword());
        account.changePasswordHash(passwordHasher.hash(command.newPassword()));
        accounts.save(account);
    }

    private UserAccount findAccount(Long userId) {
        return accounts.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    /** A malformed email can't have an account: treat it as wrong credentials, not as a 400. */
    private static Optional<Email> parseEmail(String email) {
        try {
            return Optional.of(Email.of(email));
        } catch (IllegalArgumentException invalid) {
            return Optional.empty();
        }
    }
}
