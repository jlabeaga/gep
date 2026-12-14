package com.example.gep.domain.project;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProjectAssignmentTest {

    /** Assignment from 2026-03-01 to 2026-03-31. Empty CSV cells are null (open-ended). */
    @ParameterizedTest(name = "[{0} .. {1}] overlaps: {2}")
    @CsvSource({
        "2026-02-01, 2026-02-28, false",
        "2026-02-01, 2026-03-01, true",
        "2026-03-10, 2026-03-20, true",
        "2026-03-31, 2026-04-30, true",
        "2026-04-01, 2026-04-30, false",
        "2026-04-01,           , false",
        "2026-01-01,           , true",
    })
    void detects_overlapping_periods(LocalDate start, LocalDate end, boolean expected) {
        ProjectAssignment march = ProjectAssignment.create(1L, 2L, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));

        assertThat(march.overlaps(start, end)).isEqualTo(expected);
    }
}
