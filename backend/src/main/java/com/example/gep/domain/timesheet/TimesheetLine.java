package com.example.gep.domain.timesheet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * One row of the weekly grid: what the hours are charged to and the hours of each day.
 *
 * <p>{@code hourlyRate} and {@code hourlyCost} are the <em>snapshot</em> taken when the timesheet is
 * approved (project lines only): reports use them, so later changes of rates, costs or job roles
 * don't rewrite history. They are {@code null} until then.
 */
public record TimesheetLine(
        EntryType type,
        Long projectId,
        Long activityId,
        List<TimeEntry> entries,
        BigDecimal hourlyRate,
        BigDecimal hourlyCost) {

    public TimesheetLine {
        Objects.requireNonNull(type, "type");
        switch (type) {
            case PROJECT -> require(projectId != null && activityId == null, "A project line needs a project only");
            case ACTIVITY -> require(activityId != null && projectId == null, "An activity line needs an activity only");
            case VACATION -> require(projectId == null && activityId == null, "A vacation line has no project or activity");
        }
        require(type == EntryType.PROJECT || (hourlyRate == null && hourlyCost == null),
                "Only project lines have rates");
        entries = entries.stream().sorted(Comparator.comparing(TimeEntry::date)).toList();
        Set<LocalDate> dates = new HashSet<>();
        require(entries.stream().allMatch(entry -> dates.add(entry.date())), "A line has one entry per day at most");
    }

    public static TimesheetLine project(Long projectId, List<TimeEntry> entries) {
        return new TimesheetLine(EntryType.PROJECT, projectId, null, entries, null, null);
    }

    public static TimesheetLine activity(Long activityId, List<TimeEntry> entries) {
        return new TimesheetLine(EntryType.ACTIVITY, null, activityId, entries, null, null);
    }

    public static TimesheetLine vacation(List<TimeEntry> entries) {
        return new TimesheetLine(EntryType.VACATION, null, null, entries, null, null);
    }

    /** Two lines with the same key would charge the same thing twice: not allowed in a timesheet. */
    public String key() {
        return type + ":" + Objects.requireNonNullElse(projectId, Objects.requireNonNullElse(activityId, 0L));
    }

    public BigDecimal totalHours() {
        return entries.stream().map(TimeEntry::hours).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean hasSnapshot() {
        return hourlyRate != null;
    }

    TimesheetLine withSnapshot(BigDecimal rate, BigDecimal cost) {
        return new TimesheetLine(type, projectId, activityId, entries, rate, cost);
    }

    TimesheetLine withoutSnapshot() {
        return new TimesheetLine(type, projectId, activityId, entries, null, null);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
