package com.example.gep.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CodeTest {

    @Test
    void is_normalised_to_upper_case_without_surrounding_spaces() {
        assertThat(Code.of("  dev-ops_2 ").value()).isEqualTo("DEV-OPS_2");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "A", "-DEV", "DEV OPS", "ÑANDÚ", "ABCDEFGHIJKLMNOPQRSTU"})
    void rejects_invalid_codes(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> Code.of(value));
    }
}
