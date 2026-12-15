package com.example.gep.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.example.gep.domain.employee.JobRole;
import com.example.gep.domain.shared.Code;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProjectTest {

    private static final LocalDate JAN_1 = LocalDate.of(2026, 1, 1);
    private static final LocalDate JUN_30 = LocalDate.of(2026, 6, 30);

    private static Project project(LocalDate end, ProjectRate... rates) {
        return Project.create(Code.of("ERP"), "ERP rollout", 1L, JAN_1, end, List.of(rates));
    }

    private static ProjectRate rate(JobRole role, String value) {
        return new ProjectRate(role, new BigDecimal(value));
    }

    @Test
    void is_open_between_its_start_and_end_dates() {
        Project project = project(JUN_30);

        assertThat(project.isOpenOn(JAN_1)).isTrue();
        assertThat(project.isOpenOn(JUN_30)).isTrue();
        assertThat(project.isOpenOn(JAN_1.minusDays(1))).isFalse();
        assertThat(project.isOpenOn(JUN_30.plusDays(1))).isFalse();
    }

    @Test
    void an_open_ended_project_covers_any_later_period() {
        Project project = project(null);

        assertThat(project.covers(JAN_1, null)).isTrue();
        assertThat(project.covers(JAN_1.minusDays(1), JUN_30)).isFalse();
    }

    @Test
    void a_closed_project_does_not_cover_open_ended_assignments() {
        assertThat(project(JUN_30).covers(JAN_1, null)).isFalse();
        assertThat(project(JUN_30).covers(JAN_1, JUN_30)).isTrue();
    }

    @Test
    void finds_the_rate_of_a_job_role() {
        Project project = project(null, rate(JobRole.PM, "80"), rate(JobRole.DEV_SENIOR, "55.5"));

        assertThat(project.rateFor(JobRole.DEV_SENIOR)).contains(new BigDecimal("55.50"));
        assertThat(project.rateFor(JobRole.QA_JUNIOR)).isEmpty();
    }

    @Test
    void rejects_two_rates_for_the_same_job_role() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> project(null, rate(JobRole.PM, "80"), rate(JobRole.PM, "90")));
    }

    @Test
    void rejects_an_end_date_before_the_start_date() {
        assertThatIllegalArgumentException().isThrownBy(() -> project(JAN_1.minusDays(1)));
    }
}
