package com.example.gep.infrastructure.persistence.report;

import com.example.gep.domain.report.HoursGrouping;
import com.example.gep.domain.report.HoursRow;
import com.example.gep.domain.report.ProfitabilityRow;
import com.example.gep.domain.report.ReportQueries;
import com.example.gep.domain.report.WeekHours;
import com.example.gep.domain.timesheet.TimesheetStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Read side in plain SQL with {@link JdbcClient}: joins, {@code group by} and sums mapped straight
 * into records, without loading entities.
 *
 * <ul>
 *   <li>Hours come from {@code timesheet_entry} (one row per line and day), so a period can start
 *       or end in the middle of a week.</li>
 *   <li>Every query is a constant and every value a bind parameter: nothing from the request is
 *       concatenated into SQL.</li>
 *   <li>{@code sum(...) filter (where ...)} (PostgreSQL) adds up several categories in one pass.</li>
 * </ul>
 */
@Component
class JdbcReportQueries implements ReportQueries {

    private static final String HOURS_BY_PROJECT = """
            select p.id, p.code, p.name,
                   sum(e.hours) as project_hours, 0 as activity_hours, 0 as vacation_hours
            from timesheet_entry e
            join timesheet_line l on l.id = e.line_id
            join timesheet t on t.id = l.timesheet_id
            join project p on p.id = l.project_id
            where t.status in ('APPROVED', 'INVOICED')
              and e.work_date between :from and :to
            group by p.id, p.code, p.name
            order by project_hours desc, p.code
            """;

    private static final String HOURS_BY_CLIENT = """
            select c.id, c.tax_id as code, c.name,
                   sum(e.hours) as project_hours, 0 as activity_hours, 0 as vacation_hours
            from timesheet_entry e
            join timesheet_line l on l.id = e.line_id
            join timesheet t on t.id = l.timesheet_id
            join project p on p.id = l.project_id
            join client c on c.id = p.client_id
            where t.status in ('APPROVED', 'INVOICED')
              and e.work_date between :from and :to
            group by c.id, c.tax_id, c.name
            order by project_hours desc, c.name
            """;

    private static final String HOURS_BY_DEPARTMENT = """
            select d.id, d.code, d.name,
                   coalesce(sum(e.hours) filter (where l.type = 'PROJECT'), 0)  as project_hours,
                   coalesce(sum(e.hours) filter (where l.type = 'ACTIVITY'), 0) as activity_hours,
                   coalesce(sum(e.hours) filter (where l.type = 'VACATION'), 0) as vacation_hours
            from timesheet_entry e
            join timesheet_line l on l.id = e.line_id
            join timesheet t on t.id = l.timesheet_id
            join employee emp on emp.id = t.employee_id
            join department d on d.id = emp.department_id
            where t.status in ('APPROVED', 'INVOICED')
              and e.work_date between :from and :to
            group by d.id, d.code, d.name
            order by sum(e.hours) desc, d.name
            """;

    private static final String PROFITABILITY = """
            select p.id as project_id, p.code, p.name, c.name as client_name,
                   sum(e.hours) as hours,
                   sum(e.hours * l.hourly_rate) as billable,
                   coalesce(sum(e.hours * l.hourly_rate) filter (where t.status = 'INVOICED'), 0) as invoiced,
                   sum(e.hours * l.hourly_cost) as cost
            from timesheet_entry e
            join timesheet_line l on l.id = e.line_id
            join timesheet t on t.id = l.timesheet_id
            join project p on p.id = l.project_id
            join client c on c.id = p.client_id
            where t.status in ('APPROVED', 'INVOICED')
              and e.work_date between :from and :to
            group by p.id, p.code, p.name, c.name
            order by billable desc, p.code
            """;

    /** {@code cast(:employeeId as bigint) is null}: one query for "everybody" and "one employee". */
    private static final String WEEKLY_HOURS = """
            select t.week_start,
                   coalesce(sum(e.hours) filter (where l.type = 'PROJECT'), 0)  as project_hours,
                   coalesce(sum(e.hours) filter (where l.type = 'ACTIVITY'), 0) as activity_hours,
                   coalesce(sum(e.hours) filter (where l.type = 'VACATION'), 0) as vacation_hours
            from timesheet t
            join timesheet_line l on l.timesheet_id = t.id
            join timesheet_entry e on e.line_id = l.id
            where t.status in (:statuses)
              and t.week_start between :fromWeek and :toWeek
              and (cast(:employeeId as bigint) is null or t.employee_id = :employeeId)
            group by t.week_start
            order by t.week_start
            """;

    private final JdbcClient jdbc;

    JdbcReportQueries(JdbcTemplate jdbcTemplate) {
        this.jdbc = JdbcClient.create(jdbcTemplate);
    }

    @Override
    public List<HoursRow> hours(HoursGrouping grouping, LocalDate from, LocalDate to) {
        String sql = switch (grouping) {
            case PROJECT -> HOURS_BY_PROJECT;
            case CLIENT -> HOURS_BY_CLIENT;
            case DEPARTMENT -> HOURS_BY_DEPARTMENT;
        };
        return jdbc.sql(sql)
                .param("from", from)
                .param("to", to)
                .query(HoursRow.class) // columns → record components by name (project_hours → projectHours)
                .list();
    }

    @Override
    public List<ProfitabilityRow> profitability(LocalDate from, LocalDate to) {
        return jdbc.sql(PROFITABILITY)
                .param("from", from)
                .param("to", to)
                .query(ProfitabilityRow.class)
                .list();
    }

    @Override
    public List<WeekHours> weeklyHours(Collection<TimesheetStatus> statuses, Long employeeId, LocalDate fromWeek,
            LocalDate toWeek) {
        return jdbc.sql(WEEKLY_HOURS)
                .param("statuses", statuses.stream().map(Enum::name).toList())
                .param("fromWeek", fromWeek)
                .param("toWeek", toWeek)
                .param("employeeId", employeeId)
                .query(WeekHours.class)
                .list();
    }

    @Override
    public Map<TimesheetStatus, Long> timesheetsByStatus(Long employeeId) {
        Map<TimesheetStatus, Long> counts = new EnumMap<>(TimesheetStatus.class);
        jdbc.sql("""
                        select status, count(*) as total from timesheet
                        where cast(:employeeId as bigint) is null or employee_id = :employeeId
                        group by status
                        """)
                .param("employeeId", employeeId)
                .query(rs -> {
                    counts.put(TimesheetStatus.valueOf(rs.getString("status")), rs.getLong("total"));
                });
        return counts;
    }

    @Override
    public long activeEmployees() {
        return jdbc.sql("select count(*) from employee where active").query(Long.class).single();
    }

    @Override
    public long openProjects(LocalDate date) {
        return jdbc.sql("select count(*) from project where start_date <= :date and (end_date is null or end_date >= :date)")
                .param("date", date)
                .query(Long.class)
                .single();
    }
}
