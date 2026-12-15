package com.example.gep.application.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.example.gep.application.project.AssignmentService.AssignCommand;
import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.Employee.EmployeeProfile;
import com.example.gep.domain.employee.EmployeeRepository;
import com.example.gep.domain.employee.JobRole;
import com.example.gep.domain.employee.NationalId;
import com.example.gep.domain.project.Project;
import com.example.gep.domain.project.ProjectAssignment;
import com.example.gep.domain.project.ProjectAssignmentRepository;
import com.example.gep.domain.project.ProjectRepository;
import com.example.gep.domain.shared.BusinessRuleException;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.Email;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AssignmentServiceTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);
    private static final Project PROJECT =
            new Project(1L, Code.of("ERP"), "ERP", 9L, START, LocalDate.of(2026, 12, 31), List.of(), 0L);

    @Mock
    ProjectAssignmentRepository assignments;

    @Mock
    ProjectRepository projects;

    @Mock
    EmployeeRepository employees;

    @InjectMocks
    AssignmentService service;

    private static Employee employee(boolean active) {
        return new Employee(5L, new EmployeeProfile("Ana", "Pérez", NationalId.of("12345678Z"),
                Email.of("ana@gep.example"), JobRole.DEV_SENIOR, 1L, BigDecimal.TEN, START), active, null, 0L);
    }

    @BeforeEach
    void setUp() {
        given(projects.findById(1L)).willReturn(Optional.of(PROJECT));
        given(employees.findById(5L)).willReturn(Optional.of(employee(true)));
        given(assignments.save(any())).willAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void assigns_an_active_employee_inside_the_project_period() {
        var view = service.assign(1L, new AssignCommand(5L, START, LocalDate.of(2026, 6, 30)));

        assertThat(view.assignment().getEmployeeId()).isEqualTo(5L);
        assertThat(view.project()).isSameAs(PROJECT);
    }

    @Test
    void rejects_inactive_employees() {
        given(employees.findById(5L)).willReturn(Optional.of(employee(false)));

        assertThatThrownBy(() -> service.assign(1L, new AssignCommand(5L, START, null)))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code").isEqualTo(AssignmentService.EMPLOYEE_INACTIVE);
    }

    @Test
    void rejects_periods_outside_the_project() {
        assertThatThrownBy(() -> service.assign(1L, new AssignCommand(5L, START, null)))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code").isEqualTo(AssignmentService.OUTSIDE_PROJECT_PERIOD);
    }

    @Test
    void rejects_overlapping_assignments_of_the_same_employee() {
        given(assignments.findByProjectId(1L)).willReturn(List.of(
                new ProjectAssignment(3L, 1L, 5L, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31), 0L)));

        assertThatThrownBy(() -> service.assign(1L,
                new AssignCommand(5L, LocalDate.of(2026, 3, 15), LocalDate.of(2026, 4, 15))))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code").isEqualTo(AssignmentService.OVERLAPPING);
        then(assignments).should(never()).save(any());
    }
}
