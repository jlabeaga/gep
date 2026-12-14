package com.example.gep.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Plain unit tests: domain code needs neither Spring nor mocks. */
class PageQueryTest {

    @Test
    void rejects_negative_page() {
        assertThatIllegalArgumentException().isThrownBy(() -> PageQuery.of(-1, 10));
    }

    @Test
    void rejects_size_out_of_range() {
        assertThatIllegalArgumentException().isThrownBy(() -> PageQuery.of(0, 0));
        assertThatIllegalArgumentException().isThrownBy(() -> PageQuery.of(0, PageQuery.MAX_SIZE + 1));
    }

    @Test
    void defaults_to_ascending_order() {
        assertThat(new PageQuery(0, 10, "name", null).direction()).isEqualTo(PageQuery.SortDirection.ASC);
    }

    @Test
    void page_result_computes_total_pages_and_maps_content() {
        PageResult<Integer> page = new PageResult<>(List.of(1, 2), 0, 2, 5);

        PageResult<String> mapped = page.map(String::valueOf);

        assertThat(page.totalPages()).isEqualTo(3);
        assertThat(mapped.content()).containsExactly("1", "2");
        assertThat(mapped.totalElements()).isEqualTo(5);
    }
}
