package com.example.gep.infrastructure.persistence.employee;

import com.example.gep.domain.employee.EmployeeSearch;
import com.example.gep.infrastructure.persistence.TextSearch;
import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.data.jpa.domain.Specification;

/**
 * Builds the WHERE clause of the employee search from the optional filters. Each filter is a small
 * {@link Specification} ({@code null} when the filter is not used) and {@code allOf} combines the
 * ones in use with AND. No JPQL string concatenation and no explosion of {@code findByXAndYAndZ}
 * methods.
 */
final class EmployeeSpecifications {

    private EmployeeSpecifications() {
    }

    static Specification<EmployeeEntity> matching(EmployeeSearch search) {
        // Spring Data 4 rejects null specifications, so the unused filters are removed first
        return Specification.allOf(Stream.of(
                        TextSearch.<EmployeeEntity>containsAllWords(search.text(),
                                "firstName", "lastName", "email", "nationalId"),
                        equalTo("departmentId", search.departmentId()),
                        equalTo("active", search.active()))
                .filter(Objects::nonNull)
                .toList());
    }

    private static Specification<EmployeeEntity> equalTo(String attribute, Object value) {
        return value == null ? null : (root, query, cb) -> cb.equal(root.get(attribute), value);
    }
}
