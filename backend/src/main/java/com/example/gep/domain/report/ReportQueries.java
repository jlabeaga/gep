package com.example.gep.domain.report;

import com.example.gep.domain.timesheet.TimesheetStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Output port of the read side: aggregated figures for reports and dashboards.
 *
 * <p>Unlike the repositories it returns no aggregates, only flat read models built with SQL
 * (group by, sums), which is what reports need and what JPA entities are bad at.
 *
 * <p>Report figures only count weeks that were approved or invoiced: they are final, and their
 * project lines carry the snapshot of rate and cost.
 */
public interface ReportQueries {

    List<HoursRow> hours(HoursGrouping grouping, LocalDate from, LocalDate to);

    List<ProfitabilityRow> profitability(LocalDate from, LocalDate to);

    /** Hours per week (only weeks with hours) of timesheets in the given statuses. */
    List<WeekHours> weeklyHours(Collection<TimesheetStatus> statuses, Long employeeId, LocalDate fromWeek,
            LocalDate toWeek);

    /** How many timesheets there are in each status; {@code employeeId == null}: everybody's. */
    Map<TimesheetStatus, Long> timesheetsByStatus(Long employeeId);

    long activeEmployees();

    long openProjects(LocalDate date);
}
