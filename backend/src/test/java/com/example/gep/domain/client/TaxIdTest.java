package com.example.gep.domain.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class TaxIdTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "A58102344", // A: control is always a digit
        "B83204172",
        "Q2826004J", // Q: control is always a letter
        "G12345674", // G: digit or letter...
        "G1234567D", // ...both accepted
    })
    void accepts_valid_cifs(String value) {
        assertThat(TaxId.of(value).value()).isEqualTo(value);
    }

    @Test
    void is_normalised_removing_separators_and_upper_casing() {
        assertThat(TaxId.of(" b-83204172 ").value()).isEqualTo("B83204172");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
        "A58102345", // wrong control digit
        "A5810234D", // A requires a digit
        "Q28260040", // Q requires a letter
        "I12345674", // I is not an organisation type
        "12345678Z", // a personal DNI, not a CIF
        "B8320417",  // too short
    })
    void rejects_invalid_cifs(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> TaxId.of(value));
    }
}
