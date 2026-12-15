package com.example.gep.domain.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.example.gep.domain.shared.Code;
import org.junit.jupiter.api.Test;

class CatalogItemTest {

    @Test
    void create_trims_the_name_and_has_no_id_yet() {
        Department department = Department.create(Code.of("dev"), "  Development ");

        assertThat(department.getId()).isNull();
        assertThat(department.getCode()).isEqualTo(Code.of("DEV"));
        assertThat(department.getName()).isEqualTo("Development");
    }

    @Test
    void update_changes_code_and_name() {
        Sector sector = new Sector(1L, Code.of("BANK"), "Bank", 3L);

        sector.update(Code.of("BANKING"), "Banking");

        assertThat(sector.getCode().value()).isEqualTo("BANKING");
        assertThat(sector.getName()).isEqualTo("Banking");
        assertThat(sector.getVersion()).isEqualTo(3L);
    }

    @Test
    void rejects_blank_or_too_long_names() {
        assertThatIllegalArgumentException().isThrownBy(() -> Activity.create(Code.of("TRAINING"), " "));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Activity.create(Code.of("TRAINING"), "x".repeat(CatalogItem.MAX_NAME_LENGTH + 1)));
    }
}
