package com.example.gep.domain.employee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.example.gep.domain.employee.Employee.EmployeeProfile;
import com.example.gep.domain.shared.Email;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EmployeeTest {

    static EmployeeProfile profile(String hourlyCost) {
        return new EmployeeProfile(" Ana ", "Pérez ", NationalId.of("12345678Z"), Email.of("ana@gep.example"),
                JobRole.DEV_SENIOR, 1L, new BigDecimal(hourlyCost), LocalDate.of(2024, 1, 15));
    }

    @Test
    void a_new_hire_is_active_without_login_and_with_trimmed_names() {
        Employee employee = Employee.hire(profile("35.5"));

        assertThat(employee.isActive()).isTrue();
        assertThat(employee.getUserAccountId()).isNull();
        assertThat(employee.getProfile().fullName()).isEqualTo("Ana Pérez");
        assertThat(employee.getProfile().hourlyCost()).isEqualByComparingTo("35.50");
    }

    @Test
    void can_be_deactivated_and_activated_again() {
        Employee employee = Employee.hire(profile("30"));

        employee.deactivate();
        assertThat(employee.isActive()).isFalse();

        employee.activate();
        assertThat(employee.isActive()).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "10000", "12.345"})
    void rejects_invalid_hourly_costs(String hourlyCost) {
        assertThatIllegalArgumentException().isThrownBy(() -> profile(hourlyCost));
    }
}
