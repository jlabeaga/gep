package com.example.gep.domain.project;

import com.example.gep.domain.employee.JobRole;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Hourly price charged to the client for one hour of an employee with this job role.
 * A value object: it has no identity, the project holds one per job role.
 */
public record ProjectRate(JobRole jobRole, BigDecimal hourlyRate) {

    public static final BigDecimal MAX_RATE = new BigDecimal("9999.99");

    public ProjectRate {
        Objects.requireNonNull(jobRole, "jobRole");
        Objects.requireNonNull(hourlyRate, "hourlyRate");
        if (hourlyRate.signum() < 0 || hourlyRate.compareTo(MAX_RATE) > 0) {
            throw new IllegalArgumentException("Hourly rate must be between 0 and " + MAX_RATE);
        }
        if (hourlyRate.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Hourly rate has more than 2 decimals");
        }
        hourlyRate = hourlyRate.setScale(2);
    }
}
