package com.example.gep.domain.user;

/**
 * Access level of a user. Hierarchical: ADMIN includes MANAGER, which includes EMPLOYEE
 * (configured as a Spring Security {@code RoleHierarchy} in the infrastructure layer).
 *
 * <p>Not to be confused with {@code JobRole}, the professional position of an employee.
 */
public enum SecurityRole {
    /** Manages master data: catalogs, employees, projects, rates and assignments. */
    ADMIN,
    /** Approves, rejects and invoices timesheets; reads reports. */
    MANAGER,
    /** Logs their own hours. */
    EMPLOYEE
}
