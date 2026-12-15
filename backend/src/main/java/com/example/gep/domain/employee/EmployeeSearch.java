package com.example.gep.domain.employee;

/**
 * Filters of the employee list; {@code null} means "any".
 *
 * @param text         words that must all appear in the name, email or national id
 * @param departmentId only employees of this department
 * @param active       only active (true) or inactive (false) employees
 */
public record EmployeeSearch(String text, Long departmentId, Boolean active) {

    public EmployeeSearch {
        text = text == null || text.isBlank() ? null : text.trim();
    }

    public static EmployeeSearch all() {
        return new EmployeeSearch(null, null, null);
    }
}
