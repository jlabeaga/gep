package com.example.gep.infrastructure.persistence.employee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.EmployeeSearch;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageQuery.SortDirection;
import com.example.gep.domain.shared.PageResult;
import com.example.gep.support.PersistenceAdapterTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

/** Search tests over the 32 seeded employees (V6 migration). */
@PersistenceAdapterTest
@Import({ EmployeePersistenceAdapter.class, EmployeeEntityMapperImpl.class })
class EmployeePersistenceAdapterTest {

    @Autowired
    EmployeePersistenceAdapter employees;

    private static String lastName(Employee employee) {
        return employee.getProfile().lastName();
    }

    @Test
    void pages_through_all_employees_ordered_by_last_name() {
        PageResult<Employee> first = employees.search(EmployeeSearch.all(), PageQuery.of(0, 10));

        assertThat(first.content()).hasSize(10).extracting(EmployeePersistenceAdapterTest::lastName).isSorted();
        assertThat(first.totalElements()).isEqualTo(32);
        assertThat(first.totalPages()).isEqualTo(4);
    }

    @Test
    void every_word_must_match_some_field_ignoring_case_and_accents() {
        var result = employees.search(new EmployeeSearch("MARTA lopez", null, null), PageQuery.of(0, 10));

        assertThat(result.content()).singleElement()
                .satisfies(marta -> assertThat(marta.getUserAccountId()).isNotNull());
    }

    @Test
    void like_wildcards_typed_by_the_user_are_literal() {
        assertThat(employees.search(new EmployeeSearch("%", null, null), PageQuery.of(0, 10)).totalElements())
                .isZero();
    }

    @Test
    void filters_inactive_employees() {
        var inactive = employees.search(new EmployeeSearch(null, null, false), PageQuery.of(0, 10));

        assertThat(inactive.content()).extracting(EmployeePersistenceAdapterTest::lastName)
                .containsExactly("Castillo", "Santos");
    }

    @Test
    void sorts_by_hourly_cost_descending() {
        var page = employees.search(EmployeeSearch.all(), new PageQuery(0, 3, "hourlyCost", SortDirection.DESC));

        assertThat(page.content()).extracting(employee -> employee.getProfile().hourlyCost())
                .containsExactly(new BigDecimal("50.00"), new BigDecimal("48.00"), new BigDecimal("47.00"));
    }

    @Test
    void rejects_unknown_sort_properties() {
        assertThatIllegalArgumentException().isThrownBy(
                () -> employees.search(EmployeeSearch.all(), new PageQuery(0, 3, "password", SortDirection.ASC)));
    }
}
