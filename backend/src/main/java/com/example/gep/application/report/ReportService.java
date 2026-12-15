package com.example.gep.application.report;

import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.EmployeeRepository;
import com.example.gep.domain.report.HoursGrouping;
import com.example.gep.domain.report.HoursRow;
import com.example.gep.domain.report.ProfitabilityRow;
import com.example.gep.domain.report.ReportQueries;
import com.example.gep.domain.report.WeekHours;
import com.example.gep.domain.shared.ResourceNotFoundException;
import com.example.gep.domain.timesheet.TimesheetStatus;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reports for managers and the dashboards. Read only. */
@Service
@Transactional(readOnly = true)
public class ReportService {

    /** Reports cover at most a year: enough for the use cases, and keeps the queries cheap. */
    public static final int MAX_PERIOD_DAYS = 366;

    /** Weeks shown in the dashboard charts, the current one included. */
    public static final int DASHBOARD_WEEKS = 12;

    private static final Set<TimesheetStatus> FINAL = EnumSet.of(TimesheetStatus.APPROVED, TimesheetStatus.INVOICED);

    private final ReportQueries queries;
    private final EmployeeRepository employees;
    private final Clock clock;

    public ReportService(ReportQueries queries, EmployeeRepository employees, Clock clock) {
        this.queries = queries;
        this.employees = employees;
        this.clock = clock;
    }

    /** Counters and recent weeks of the logged in employee. */
    public record MyDashboard(long draftWeeks, long rejectedWeeks, long submittedWeeks, List<WeekHours> weeks) {
    }

    /** Counters and approved hours of the whole company, for managers. */
    public record TeamDashboard(long activeEmployees, long openProjects, long pendingApproval, long pendingInvoicing,
            List<WeekHours> weeks) {
    }

    public List<HoursRow> hours(HoursGrouping grouping, LocalDate from, LocalDate to) {
        checkPeriod(from, to);
        return queries.hours(Objects.requireNonNull(grouping, "grouping"), from, to);
    }

    public List<ProfitabilityRow> profitability(LocalDate from, LocalDate to) {
        checkPeriod(from, to);
        return queries.profitability(from, to);
    }

    public MyDashboard myDashboard(Long userAccountId) {
        Employee employee = employees.findByUserAccountId(userAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee of user", userAccountId));
        Map<TimesheetStatus, Long> byStatus = queries.timesheetsByStatus(employee.getId());
        // Their own weeks in any status: the employee wants to see what they logged, approved or not
        List<WeekHours> weeks = lastWeeks(EnumSet.allOf(TimesheetStatus.class), employee.getId());
        return new MyDashboard(
                byStatus.getOrDefault(TimesheetStatus.DRAFT, 0L),
                byStatus.getOrDefault(TimesheetStatus.REJECTED, 0L),
                byStatus.getOrDefault(TimesheetStatus.SUBMITTED, 0L),
                weeks);
    }

    public TeamDashboard teamDashboard() {
        Map<TimesheetStatus, Long> byStatus = queries.timesheetsByStatus(null);
        return new TeamDashboard(
                queries.activeEmployees(),
                queries.openProjects(LocalDate.now(clock)),
                byStatus.getOrDefault(TimesheetStatus.SUBMITTED, 0L),
                byStatus.getOrDefault(TimesheetStatus.APPROVED, 0L),
                lastWeeks(FINAL, null));
    }

    /** The last {@link #DASHBOARD_WEEKS} weeks, including those without hours (as zeros). */
    private List<WeekHours> lastWeeks(Set<TimesheetStatus> statuses, Long employeeId) {
        LocalDate currentWeek = LocalDate.now(clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate firstWeek = currentWeek.minusWeeks(DASHBOARD_WEEKS - 1);
        Map<LocalDate, WeekHours> withHours = queries.weeklyHours(statuses, employeeId, firstWeek, currentWeek).stream()
                .collect(Collectors.toMap(WeekHours::weekStart, Function.identity()));
        return Stream.iterate(firstWeek, week -> !week.isAfter(currentWeek), week -> week.plusWeeks(1))
                .map(week -> withHours.getOrDefault(week, WeekHours.empty(week)))
                .toList();
    }

    private static void checkPeriod(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("The end of the period is before its start");
        }
        if (ChronoUnit.DAYS.between(from, to) >= MAX_PERIOD_DAYS) {
            throw new IllegalArgumentException("A report covers at most " + MAX_PERIOD_DAYS + " days");
        }
    }
}
