package com.example.gep.application.employee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.example.gep.application.employee.EmployeeService.EmployeeCommand;
import com.example.gep.application.employee.EmployeeService.EmployeeView;
import com.example.gep.domain.catalog.Department;
import com.example.gep.domain.catalog.DepartmentRepository;
import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.Employee.EmployeeProfile;
import com.example.gep.domain.employee.EmployeeRepository;
import com.example.gep.domain.employee.JobRole;
import com.example.gep.domain.employee.NationalId;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.ConcurrentModificationException;
import com.example.gep.domain.shared.DuplicateResourceException;
import com.example.gep.domain.shared.Email;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    private static final Department DEV = new Department(1L, Code.of("DEV"), "Development", 0L);

    @Mock
    EmployeeRepository employees;

    @Mock
    DepartmentRepository departments;

    @InjectMocks
    EmployeeService service;

    private static EmployeeCommand command(String email) {
        return new EmployeeCommand("Ana", "Pérez", "12345678Z", email, JobRole.QA_SENIOR, 1L,
                new BigDecimal("33.00"), LocalDate.of(2024, 1, 15));
    }

    private static Employee existing(Long id, String email) {
        return new Employee(id, new EmployeeProfile("Eva", "Gil", NationalId.of("00000000T"), Email.of(email),
                JobRole.ANALYST, 1L, new BigDecimal("40"), LocalDate.of(2020, 1, 1)), true, null, 2L);
    }

    @Test
    void hire_saves_the_employee_and_returns_it_with_its_department() {
        given(departments.findById(1L)).willReturn(Optional.of(DEV));
        given(employees.findByEmail(any())).willReturn(Optional.empty());
        given(employees.findByNationalId(any())).willReturn(Optional.empty());
        given(employees.save(any())).willAnswer(invocation -> invocation.getArgument(0));

        EmployeeView view = service.hire(command("ana@gep.example"));

        assertThat(view.employee().isActive()).isTrue();
        assertThat(view.departmentName()).isEqualTo("Development");
    }

    @Test
    void hire_fails_when_another_employee_has_the_email() {
        given(departments.findById(1L)).willReturn(Optional.of(DEV));
        given(employees.findByEmail(Email.of("eva@gep.example"))).willReturn(Optional.of(existing(5L, "eva@gep.example")));

        assertThatThrownBy(() -> service.hire(command("eva@gep.example")))
                .isInstanceOf(DuplicateResourceException.class)
                .extracting("code").isEqualTo(EmployeeService.EMAIL_DUPLICATED);
        then(employees).should(never()).save(any());
    }

    @Test
    void an_email_is_available_for_the_employee_who_already_has_it() {
        given(employees.findByEmail(Email.of("eva@gep.example"))).willReturn(Optional.of(existing(5L, "eva@gep.example")));

        assertThat(service.isEmailAvailable("EVA@gep.example", 5L)).isTrue();
        assertThat(service.isEmailAvailable("eva@gep.example", 6L)).isFalse();
        assertThat(service.isEmailAvailable("eva@gep.example", null)).isFalse();
    }

    @Test
    void update_rejects_a_stale_version() {
        given(employees.findById(5L)).willReturn(Optional.of(existing(5L, "eva@gep.example")));

        assertThatThrownBy(() -> service.update(5L, command("eva@gep.example"), 1L))
                .isInstanceOf(ConcurrentModificationException.class);
    }

    @Test
    void deactivate_keeps_the_employee_but_marks_it_inactive() {
        given(employees.findById(5L)).willReturn(Optional.of(existing(5L, "eva@gep.example")));
        given(employees.save(any())).willAnswer(invocation -> invocation.getArgument(0));
        given(departments.findById(1L)).willReturn(Optional.of(DEV));

        assertThat(service.deactivate(5L).employee().isActive()).isFalse();
    }
}
