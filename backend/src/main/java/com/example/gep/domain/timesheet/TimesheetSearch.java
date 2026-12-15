package com.example.gep.domain.timesheet;

import java.time.LocalDate;

/**
 * Filters of the timesheet list; {@code null} means "any".
 *
 * @param from first week (its Monday) to include
 * @param to   last week (its Monday) to include
 */
public record TimesheetSearch(TimesheetStatus status, Long employeeId, LocalDate from, LocalDate to) {
}
