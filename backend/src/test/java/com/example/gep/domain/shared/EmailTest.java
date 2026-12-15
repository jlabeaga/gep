package com.example.gep.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class EmailTest {

    @ParameterizedTest
    @ValueSource(strings = { "ana@gep.example", "  Ana.Lopez@GEP.example  ", "a+b@sub.domain.org" })
    void accepts_valid_addresses_and_normalises_them(String raw) {
        Email email = Email.of(raw);

        assertThat(email.value()).isEqualTo(raw.trim().toLowerCase());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "  ", "no-at-sign", "two@@at.com", "missing@tld", "with space@gep.example" })
    void rejects_invalid_addresses(String raw) {
        assertThatIllegalArgumentException().isThrownBy(() -> Email.of(raw));
    }

    @ParameterizedTest
    @ValueSource(strings = { "ANA@gep.example" })
    void compares_by_value(String raw) {
        assertThat(Email.of(raw)).isEqualTo(Email.of("ana@gep.example"));
    }
}
