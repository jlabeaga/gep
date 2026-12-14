package com.example.gep.application.timesheet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.example.gep.application.timesheet.TimesheetService.EntryCommand;
import com.example.gep.application.timesheet.TimesheetService.LineCommand;
import com.example.gep.domain.catalog.ActivityRepository;
import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.Employee.EmployeeProfile;
import com.example.gep.domain.employee.EmployeeRepository;
import com.example.gep.domain.employee.JobRole;
import com.example.gep.domain.employee.NationalId;
import com.example.gep.domain.project.Project;
import com.example.gep.domain.project.ProjectAssignment;
import com.example.gep.domain.project.ProjectAssignmentRepository;
import com.example.gep.domain.project.ProjectRate;
import com.example.gep.domain.project.ProjectRepository;
import com.example.gep.domain.shared.BusinessRuleException;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.Email;
import com.example.gep.domain.timesheet.EntryType;
import com.example.gep.domain.timesheet.TimeEntry;
import com.example.gep.domain.timesheet.Timesheet;
import com.example.gep.domain.timesheet.TimesheetLine;
import com.example.gep.domain.timesheet.TimesheetRepository;
import com.example.gep.domain.timesheet.TimesheetStatus;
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
class TimesheetServiceTest {

    private static final Long USER = 7L;
    private static final LocalDate MONDAY = LocalDate.of(2026, 3, 2);
    private static final Employee EMPLOYEE = new Employee(5L, new EmployeeProfile("Ana", "Pérez",
            NationalId.of("12345678Z"), Email.of("ana@gep.example"), JobRole.DEV_SENIOR, 1L, new BigDecimal("35"),
            LocalDate.of(2020, 1, 1)), true, USER, 0L);
    private static final Project PROJECT = new Project(10L, Code.of("ERP"), "ERP", 1L, LocalDate.of(2026, 1, 1),
            null, List.of(new ProjectRate(JobRole.DEV_SENIOR, new BigDecimal("60"))), 0L);

    @Mock
    TimesheetRepository timesheets;

    @Mock
    EmployeeRepository employees;

    @Mock
    ProjectRepository projects;

    @Mock
    ProjectAssignmentRepository assignments;

    @Mock
    ActivityRepository activities;

    @InjectMocks
    TimesheetService service;

    @BeforeEach
    void setUp() {
        given(employees.findByUserAccountId(USER)).willReturn(Optional.of(EMPLOYEE));
        given(employees.findById(5L)).willReturn(Optional.of(EMPLOYEE));
        given(projects.findById(10L)).willReturn(Optional.of(PROJECT));
        given(projects.findAllById(anyCollection())).willReturn(List.of(PROJECT));
        given(timesheets.save(any())).willAnswer(invocation -> invocation.getArgument(0));
        // Assigned from Wednesday on
        given(assignments.findByEmployeeId(5L)).willReturn(
                List.of(new ProjectAssignment(1L, 10L, 5L, MONDAY.plusDays(2), null, 0L)));
    }

    private static LineCommand projectLine(int dayOfWeek, String hours) {
        return new LineCommand(EntryType.PROJECT, 10L, null,
                List.of(new EntryCommand(MONDAY.plusDays(dayOfWeek), new BigDecimal(hours))));
    }

    @Test
    void returns_an_unsaved_draft_for_a_new_week() {
        var view = service.myWeek(USER, MONDAY);

        assertThat(view.timesheet().getId()).isNull();
        assertThat(view.timesheet().getStatus()).isEqualTo(TimesheetStatus.DRAFT);
        then(timesheets).should(never()).save(any());
    }

    @Test
    void saves_hours_on_days_the_employee_is_assigned_to_the_project() {
        var view = service.saveMyWeek(USER, MONDAY, List.of(projectLine(2, "8")), null);

        assertThat(view.timesheet().totalHours()).isEqualByComparingTo("8");
        assertThat(view.projects()).containsKey(10L);
    }

    @Test
    void ignores_the_empty_cells_of_the_grid() {
        var line = new LineCommand(EntryType.PROJECT, 10L, null, List.of(
                new EntryCommand(MONDAY, null), new EntryCommand(MONDAY.plusDays(1), BigDecimal.ZERO),
                new EntryCommand(MONDAY.plusDays(3), new BigDecimal("6"))));

        var view = service.saveMyWeek(USER, MONDAY, List.of(line), null);

        assertThat(view.timesheet().getLines().getFirst().entries()).hasSize(1);
    }

    @Test
    void refuses_hours_on_days_without_assignment() {
        assertThatThrownBy(() -> service.saveMyWeek(USER, MONDAY, List.of(projectLine(1, "8")), null))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code").isEqualTo(TimesheetService.PROJECT_NOT_ASSIGNED);
    }

    @Test
    void approval_takes_the_rate_of_the_employees_job_role_and_the_employees_cost() {
        Timesheet submitted = new Timesheet(3L, 5L, MONDAY, TimesheetStatus.SUBMITTED, List.of(TimesheetLine.project(
                10L, List.of(new TimeEntry(MONDAY.plusDays(2), new BigDecimal("8"))))), null, 4L);
        given(timesheets.findById(3L)).willReturn(Optional.of(submitted));

        var view = service.approve(3L, 4L);

        TimesheetLine line = view.timesheet().getLines().getFirst();
        assertThat(line.hourlyRate()).isEqualByComparingTo("60");
        assertThat(line.hourlyCost()).isEqualByComparingTo("35");
    }
}
