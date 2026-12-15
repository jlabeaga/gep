package com.example.gep.domain.employee;

import com.example.gep.domain.shared.Email;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Person who works for the company and logs hours. Employees are never deleted, because their
 * timesheets must stay: they are deactivated instead.
 *
 * <p>{@code userAccountId} links the employee to its login (optional: not every employee uses the
 * application). It is set by the seed data in this sample.
 */
public class Employee {

    public static final int MAX_NAME_LENGTH = 80;
    public static final BigDecimal MAX_HOURLY_COST = new BigDecimal("9999.99");

    private final Long id;
    private EmployeeProfile profile;
    private boolean active;
    private final Long userAccountId;
    private final Long version;

    public Employee(Long id, EmployeeProfile profile, boolean active, Long userAccountId, Long version) {
        this.id = id;
        this.profile = Objects.requireNonNull(profile, "profile");
        this.active = active;
        this.userAccountId = userAccountId;
        this.version = version;
    }

    /** New employees start active and without a login. */
    public static Employee hire(EmployeeProfile profile) {
        return new Employee(null, profile, true, null, null);
    }

    public void update(EmployeeProfile newProfile) {
        this.profile = Objects.requireNonNull(newProfile, "profile");
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public EmployeeProfile getProfile() {
        return profile;
    }

    public boolean isActive() {
        return active;
    }

    public Long getUserAccountId() {
        return userAccountId;
    }

    public Long getVersion() {
        return version;
    }

    /**
     * The data an administrator edits, validated as a whole. A record keeps the aggregate's
     * constructor short and gives one place for the field rules.
     */
    public record EmployeeProfile(
            String firstName,
            String lastName,
            NationalId nationalId,
            Email email,
            JobRole jobRole,
            Long departmentId,
            BigDecimal hourlyCost,
            LocalDate hireDate) {

        public EmployeeProfile {
            firstName = requiredName(firstName, "First name");
            lastName = requiredName(lastName, "Last name");
            Objects.requireNonNull(nationalId, "nationalId");
            Objects.requireNonNull(email, "email");
            Objects.requireNonNull(jobRole, "jobRole");
            Objects.requireNonNull(departmentId, "departmentId");
            Objects.requireNonNull(hireDate, "hireDate");
            hourlyCost = validCost(hourlyCost);
        }

        public String fullName() {
            return firstName + " " + lastName;
        }

        private static String requiredName(String value, String field) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(field + " is required");
            }
            String trimmed = value.trim();
            if (trimmed.length() > MAX_NAME_LENGTH) {
                throw new IllegalArgumentException(field + " is longer than " + MAX_NAME_LENGTH + " characters");
            }
            return trimmed;
        }

        private static BigDecimal validCost(BigDecimal cost) {
            Objects.requireNonNull(cost, "hourlyCost");
            if (cost.signum() < 0 || cost.compareTo(MAX_HOURLY_COST) > 0) {
                throw new IllegalArgumentException("Hourly cost must be between 0 and " + MAX_HOURLY_COST);
            }
            if (cost.stripTrailingZeros().scale() > 2) {
                throw new IllegalArgumentException("Hourly cost has more than 2 decimals");
            }
            return cost.setScale(2);
        }
    }
}
