package com.example.gep.infrastructure.persistence.project;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.gep.domain.employee.JobRole;
import com.example.gep.domain.project.Project;
import com.example.gep.domain.project.ProjectAssignment;
import com.example.gep.domain.project.ProjectRate;
import com.example.gep.domain.project.ProjectSearch;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.support.PersistenceAdapterTest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@PersistenceAdapterTest
@Import({ ProjectPersistenceAdapter.class, ProjectAssignmentPersistenceAdapter.class, ProjectEntityMapperImpl.class })
class ProjectPersistenceAdapterTest {

    @Autowired
    ProjectPersistenceAdapter projects;

    @Autowired
    ProjectAssignmentPersistenceAdapter assignments;

    @Test
    void loads_the_seeded_rates_with_the_project() {
        Project core = projects.findByCode(Code.of("BANK-CORE")).orElseThrow();

        assertThat(core.getRates()).hasSize(8);
        assertThat(core.rateFor(JobRole.DEV_SENIOR)).contains(new BigDecimal("60.50"));
        assertThat(projects.findByCode(Code.of("ENERGY-IOT")).orElseThrow().rateFor(JobRole.QA_SENIOR)).isEmpty();
    }

    @Test
    void saving_replaces_the_whole_rate_collection() {
        Project project = projects.save(Project.create(Code.of("NEW"), "New", clientId(), LocalDate.of(2026, 1, 1),
                null, List.of(new ProjectRate(JobRole.PM, BigDecimal.TEN), new ProjectRate(JobRole.ANALYST, BigDecimal.ONE))));

        project.update(project.getCode(), project.getName(), project.getClientId(), project.getStartDate(), null,
                List.of(new ProjectRate(JobRole.PM, new BigDecimal("12.5"))));
        Project updated = projects.save(project);

        assertThat(updated.getRates()).containsExactly(new ProjectRate(JobRole.PM, new BigDecimal("12.50")));
        assertThat(updated.getVersion()).isEqualTo(1L);
    }

    @Test
    void finds_projects_open_on_a_date() {
        var open = projects.search(new ProjectSearch(null, null, LocalDate.of(2026, 3, 1)), PageQuery.of(0, 20));

        assertThat(open.content()).extracting(project -> project.getCode().value())
                .contains("BANK-CORE", "HOSP-SCHED")
                .doesNotContain("TELCO-BSS");
    }

    @Test
    void searches_by_words_in_code_or_name() {
        var result = projects.search(new ProjectSearch("banking", null, null), PageQuery.of(0, 20));

        assertThat(result.content()).extracting(project -> project.getCode().value())
                .containsExactly("BANK-CORE", "BANK-MOBILE");
    }

    @Test
    void lists_the_assignments_of_an_employee_ordered_by_start_date() {
        // Marta is the only employee assigned to both BANK-CORE and HEALTH-EHR (V8 seed)
        List<Long> core = employeesOf("BANK-CORE");
        Long martaId = employeesOf("HEALTH-EHR").stream().filter(core::contains).findFirst().orElseThrow();

        assertThat(assignments.findByEmployeeId(martaId)).hasSize(2)
                .extracting(ProjectAssignment::getStartDate)
                .isSorted();
    }

    private List<Long> employeesOf(String projectCode) {
        Project project = projects.findByCode(Code.of(projectCode)).orElseThrow();
        return assignments.findByProjectId(project.getId()).stream().map(ProjectAssignment::getEmployeeId).toList();
    }

    private Long clientId() {
        return projects.findByCode(Code.of("BANK-CORE")).orElseThrow().getClientId();
    }
}
