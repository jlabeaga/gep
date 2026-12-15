package com.example.gep.domain.employee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class NationalIdTest {

    @ParameterizedTest
    @ValueSource(strings = {"12345678Z", "00000000T", "X1234567L", "Y1234567X", "Z1234567R"})
    void accepts_valid_dnis_and_nies(String value) {
        assertThat(NationalId.of(value).value()).isEqualTo(value);
    }

    @Test
    void is_normalised() {
        assertThat(NationalId.of(" 12345678-z ").value()).isEqualTo("12345678Z");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"12345678A", "1234567Z", "A1234567L", "X1234567A", "B83204172"})
    void rejects_invalid_ids(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> NationalId.of(value));
    }
}
