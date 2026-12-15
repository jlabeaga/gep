package com.example.gep.domain.user;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.gep.domain.shared.BusinessRuleException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class PasswordPolicyTest {

    @ParameterizedTest
    @ValueSource(strings = { "abcdefg1", "S3cure-passphrase" })
    void accepts_long_passwords_with_letters_and_digits(String password) {
        assertThatCode(() -> PasswordPolicy.check(password)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "abc1", "onlyletters", "12345678" })
    void rejects_weak_passwords(String password) {
        assertThatThrownBy(() -> PasswordPolicy.check(password))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code").isEqualTo(PasswordPolicy.WEAK_PASSWORD);
    }
}
