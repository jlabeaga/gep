package com.example.gep.domain.project;

import com.example.gep.domain.employee.JobRole;
import com.example.gep.domain.shared.Code;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Work done for a client between two dates, with the hourly rate charged for each job role.
 *
 * <p>The rates belong to the project aggregate: they are always read and saved with it, and the
 * project guarantees there is at most one rate per job role.
 */
public class Project {

    public static final int MAX_NAME_LENGTH = 150;

    private final Long id;
    private Code code;
    private String name;
    private Long clientId;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<ProjectRate> rates;
    private final Long version;

    public Project(Long id, Code code, String name, Long clientId, LocalDate startDate, LocalDate endDate,
            List<ProjectRate> rates, Long version) {
        this.id = id;
        this.version = version;
        apply(code, name, clientId, startDate, endDate, rates);
    }

    public static Project create(Code code, String name, Long clientId, LocalDate startDate, LocalDate endDate,
            List<ProjectRate> rates) {
        return new Project(null, code, name, clientId, startDate, endDate, rates, null);
    }

    public void update(Code newCode, String newName, Long newClientId, LocalDate newStartDate, LocalDate newEndDate,
            List<ProjectRate> newRates) {
        apply(newCode, newName, newClientId, newStartDate, newEndDate, newRates);
    }

    /** Whether hours can be logged on this date: between the start and the (optional) end date. */
    public boolean isOpenOn(LocalDate date) {
        return !date.isBefore(startDate) && (endDate == null || !date.isAfter(endDate));
    }

    /** Whether [from, to] is inside the project period ({@code to == null} means open-ended). */
    public boolean covers(LocalDate from, LocalDate to) {
        boolean startsInside = !from.isBefore(startDate);
        boolean endsInside = endDate == null || (to != null && !to.isAfter(endDate));
        return startsInside && endsInside;
    }

    public Optional<BigDecimal> rateFor(JobRole jobRole) {
        return rates.stream().filter(rate -> rate.jobRole() == jobRole).map(ProjectRate::hourlyRate).findFirst();
    }

    private void apply(Code newCode, String newName, Long newClientId, LocalDate newStartDate, LocalDate newEndDate,
            List<ProjectRate> newRates) {
        Objects.requireNonNull(newStartDate, "startDate");
        if (newEndDate != null && newEndDate.isBefore(newStartDate)) {
            throw new IllegalArgumentException("The end date is before the start date");
        }
        this.code = Objects.requireNonNull(newCode, "code");
        this.name = validName(newName);
        this.clientId = Objects.requireNonNull(newClientId, "clientId");
        this.startDate = newStartDate;
        this.endDate = newEndDate;
        this.rates = validRates(newRates);
    }

    private static String validName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Name is longer than " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }

    private static List<ProjectRate> validRates(List<ProjectRate> rates) {
        List<ProjectRate> copy = List.copyOf(rates == null ? List.of() : rates);
        Set<JobRole> seen = new HashSet<>();
        for (ProjectRate rate : copy) {
            if (!seen.add(rate.jobRole())) {
                throw new IllegalArgumentException("Two rates for job role " + rate.jobRole());
            }
        }
        return copy;
    }

    public Long getId() {
        return id;
    }

    public Code getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Long getClientId() {
        return clientId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public List<ProjectRate> getRates() {
        return rates;
    }

    public Long getVersion() {
        return version;
    }
}
