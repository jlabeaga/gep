package com.example.gep.domain.project;

import java.time.LocalDate;
import java.util.Objects;

/**
 * An employee works on a project during a period ({@code endDate == null}: until further notice).
 * Employees can only log hours to projects they are assigned to on that date.
 *
 * <p>A separate aggregate from {@link Project}: assignments change often and are managed by
 * managers, while the project (and its rates) is maintained by administrators.
 */
public class ProjectAssignment {

    private final Long id;
    private final Long projectId;
    private final Long employeeId;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final Long version;

    public ProjectAssignment(Long id, Long projectId, Long employeeId, LocalDate startDate, LocalDate endDate,
            Long version) {
        this.id = id;
        this.projectId = Objects.requireNonNull(projectId, "projectId");
        this.employeeId = Objects.requireNonNull(employeeId, "employeeId");
        this.startDate = Objects.requireNonNull(startDate, "startDate");
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("The end date is before the start date");
        }
        this.endDate = endDate;
        this.version = version;
    }

    public static ProjectAssignment create(Long projectId, Long employeeId, LocalDate startDate, LocalDate endDate) {
        return new ProjectAssignment(null, projectId, employeeId, startDate, endDate, null);
    }

    public boolean coversDate(LocalDate date) {
        return !date.isBefore(startDate) && (endDate == null || !date.isAfter(endDate));
    }

    /** Whether both periods share at least one day. */
    public boolean overlaps(LocalDate otherStart, LocalDate otherEnd) {
        boolean startsBeforeOtherEnds = otherEnd == null || !startDate.isAfter(otherEnd);
        boolean endsAfterOtherStarts = endDate == null || !endDate.isBefore(otherStart);
        return startsBeforeOtherEnds && endsAfterOtherStarts;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Long getVersion() {
        return version;
    }
}
