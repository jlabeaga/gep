package com.example.gep.domain.timesheet;

import com.example.gep.domain.shared.BusinessRuleException;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Weekly timesheet of one employee (aggregate root): the hours of a week, from Monday to Sunday,
 * and the approval workflow described in {@link TimesheetStatus}.
 *
 * <p>Rules that only need the timesheet live here (hours per day, editable states, transitions);
 * rules that need other aggregates (is the employee assigned to that project on that day?) live in
 * the application service.
 */
public class Timesheet {

    public static final String NOT_EDITABLE = "TIMESHEET_NOT_EDITABLE";
    public static final String INVALID_TRANSITION = "TIMESHEET_INVALID_TRANSITION";
    public static final String EMPTY = "TIMESHEET_EMPTY";
    public static final String DAY_LIMIT_EXCEEDED = "TIMESHEET_DAY_LIMIT_EXCEEDED";
    public static final String DUPLICATED_LINE = "TIMESHEET_DUPLICATED_LINE";
    public static final String RATE_MISSING = "TIMESHEET_RATE_MISSING";

    public static final int MAX_REASON_LENGTH = 500;

    private final Long id;
    private final Long employeeId;
    private final LocalDate weekStart;
    private TimesheetStatus status;
    private List<TimesheetLine> lines;
    private String rejectionReason;
    private final Long version;

    public Timesheet(Long id, Long employeeId, LocalDate weekStart, TimesheetStatus status, List<TimesheetLine> lines,
            String rejectionReason, Long version) {
        this.id = id;
        this.employeeId = Objects.requireNonNull(employeeId, "employeeId");
        this.weekStart = requireMonday(weekStart);
        this.status = Objects.requireNonNull(status, "status");
        this.lines = List.copyOf(lines);
        this.rejectionReason = rejectionReason;
        this.version = version;
    }

    /** An empty draft. It is only stored once the employee saves hours. */
    public static Timesheet start(Long employeeId, LocalDate weekStart) {
        return new Timesheet(null, employeeId, weekStart, TimesheetStatus.DRAFT, List.of(), null, null);
    }

    public static LocalDate requireMonday(LocalDate weekStart) {
        Objects.requireNonNull(weekStart, "weekStart");
        if (weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new IllegalArgumentException("A timesheet week starts on Monday, not on " + weekStart.getDayOfWeek());
        }
        return weekStart;
    }

    public LocalDate weekEnd() {
        return weekStart.plusDays(6);
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(weekStart) && !date.isAfter(weekEnd());
    }

    /** Replaces all the lines (the grid is saved as a whole). Only in DRAFT or REJECTED. */
    public void replaceLines(List<TimesheetLine> newLines) {
        requireEditable();
        Set<String> keys = new HashSet<>();
        for (TimesheetLine line : newLines) {
            if (!keys.add(line.key())) {
                throw new BusinessRuleException(DUPLICATED_LINE, "The same " + line.type() + " appears twice");
            }
            line.entries().stream()
                    .filter(entry -> !contains(entry.date()))
                    .findFirst()
                    .ifPresent(entry -> {
                        throw new IllegalArgumentException(entry.date() + " is not in the week of " + weekStart);
                    });
        }
        Map<LocalDate, BigDecimal> totals = dailyTotals(newLines);
        totals.forEach((date, hours) -> {
            if (hours.compareTo(TimeEntry.MAX_HOURS) > 0) {
                throw new BusinessRuleException(DAY_LIMIT_EXCEEDED,
                        hours + " hours on " + date + ": the maximum is " + TimeEntry.MAX_HOURS_PER_DAY);
            }
        });
        this.lines = newLines.stream().map(TimesheetLine::withoutSnapshot).toList();
    }

    /** Whether the employee can throw the week away (it was not sent, or it came back rejected). */
    public void requireEditable() {
        if (!status.isEditable()) {
            throw new BusinessRuleException(NOT_EDITABLE, "A " + status + " timesheet cannot be changed");
        }
    }

    /** The employee sends the week for approval (also after a rejection). */
    public void submit() {
        requireStatus("submit", TimesheetStatus.DRAFT, TimesheetStatus.REJECTED);
        if (totalHours().signum() == 0) {
            throw new BusinessRuleException(EMPTY, "An empty timesheet cannot be submitted");
        }
        status = TimesheetStatus.SUBMITTED;
    }

    /**
     * A manager approves the week. Each project line takes a snapshot of the project's rate for the
     * employee's job role and of the employee's hourly cost.
     *
     * @param rateOfProject rate of the employee's job role in a project (empty: the project has none)
     * @param hourlyCost    the employee's current hourly cost
     */
    public void approve(Function<Long, Optional<BigDecimal>> rateOfProject, BigDecimal hourlyCost) {
        requireStatus("approve", TimesheetStatus.SUBMITTED);
        Objects.requireNonNull(hourlyCost, "hourlyCost");
        List<TimesheetLine> withSnapshot = new ArrayList<>();
        for (TimesheetLine line : lines) {
            if (line.type() == EntryType.PROJECT) {
                BigDecimal rate = rateOfProject.apply(line.projectId()).orElseThrow(() -> new BusinessRuleException(
                        RATE_MISSING, "Project " + line.projectId() + " has no hourly rate for the employee's job role"));
                withSnapshot.add(line.withSnapshot(rate, hourlyCost));
            } else {
                withSnapshot.add(line);
            }
        }
        lines = List.copyOf(withSnapshot);
        rejectionReason = null;
        status = TimesheetStatus.APPROVED;
    }

    /** A manager sends the week back to the employee. An approved week can still be rejected. */
    public void reject(String reason) {
        requireStatus("reject", TimesheetStatus.SUBMITTED, TimesheetStatus.APPROVED);
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A rejection needs a reason");
        }
        if (reason.trim().length() > MAX_REASON_LENGTH) {
            throw new IllegalArgumentException("The reason is longer than " + MAX_REASON_LENGTH + " characters");
        }
        lines = lines.stream().map(TimesheetLine::withoutSnapshot).toList();
        rejectionReason = reason.trim();
        status = TimesheetStatus.REJECTED;
    }

    /** The approved hours have been billed to the client: final, the snapshot is frozen. */
    public void invoice() {
        requireStatus("invoice", TimesheetStatus.APPROVED);
        status = TimesheetStatus.INVOICED;
    }

    public BigDecimal totalHours() {
        return lines.stream().map(TimesheetLine::totalHours).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Hours per day, for the days that have any. */
    public Map<LocalDate, BigDecimal> dailyTotals() {
        return dailyTotals(lines);
    }

    private static Map<LocalDate, BigDecimal> dailyTotals(List<TimesheetLine> lines) {
        return lines.stream()
                .flatMap(line -> line.entries().stream())
                .collect(Collectors.toMap(TimeEntry::date, TimeEntry::hours, BigDecimal::add, TreeMap::new));
    }

    private void requireStatus(String action, TimesheetStatus... allowed) {
        if (!Arrays.asList(allowed).contains(status)) {
            throw new BusinessRuleException(INVALID_TRANSITION, "Cannot " + action + " a " + status + " timesheet");
        }
    }

    public Long getId() {
        return id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public LocalDate getWeekStart() {
        return weekStart;
    }

    public TimesheetStatus getStatus() {
        return status;
    }

    public List<TimesheetLine> getLines() {
        return lines;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public Long getVersion() {
        return version;
    }
}
