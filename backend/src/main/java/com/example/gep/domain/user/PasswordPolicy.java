package com.example.gep.domain.user;

import com.example.gep.domain.shared.BusinessRuleException;

/**
 * Rules a new password must follow: at least 8 characters, with letters and digits.
 */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final String WEAK_PASSWORD = "PASSWORD_TOO_WEAK";

    private PasswordPolicy() {
    }

    public static void check(String rawPassword) {
        boolean valid = rawPassword != null
                && rawPassword.length() >= MIN_LENGTH
                && rawPassword.chars().anyMatch(Character::isLetter)
                && rawPassword.chars().anyMatch(Character::isDigit);
        if (!valid) {
            throw new BusinessRuleException(WEAK_PASSWORD,
                    "Passwords need at least " + MIN_LENGTH + " characters, including letters and digits");
        }
    }
}
