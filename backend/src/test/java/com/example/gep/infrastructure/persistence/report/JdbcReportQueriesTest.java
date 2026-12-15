package com.example.gep.infrastructure.persistence.report;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.gep.domain.report.HoursGrouping;
import com.example.gep.domain.report.HoursRow;
import com.example.gep.domain.report.ProfitabilityRow;
import com.example.gep.domain.report.WeekHours;
import com.example.gep.domain.timesheet.TimesheetStatus;
import com.example.gep.support.PersistenceAdapterTest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/** Checked against the sample timesheets of V10 (September to December 2026). */
@PersistenceAdapterTest
@Import(JdbcReportQueries.class)
class JdbcReportQueriesTest {

    private static final LocalDate FROM = LocalDate.of(2026, 9, 1);
    private static final LocalDate TO = LocalDate.of(2026, 12, 31);

    @Autowired
    JdbcReportQueries queries;

    @Autowired
    JdbcTemplate jdbc;

    private static <T> BigDecimal sum(List<T> rows, Function<T, BigDecimal> value) {
        return rows.stream().map(value).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Test
    void the_three_groupings_add_up_to_the_same_project_hours() {
        BigDecimal approvedProjectHours = jdbc.queryForObject("""
                select sum(e.hours) from timesheet_entry e join timesheet_line l on l.id = e.line_id
                join timesheet t on t.id = l.timesheet_id
                where t.status in ('APPROVED', 'INVOICED') and l.type = 'PROJECT'
                """, BigDecimal.class);

        List<HoursRow> byProject = queries.hours(HoursGrouping.PROJECT, FROM, TO);
        List<HoursRow> byClient = queries.hours(HoursGrouping.CLIENT, FROM, TO);
        List<HoursRow> byDepartment = queries.hours(HoursGrouping.DEPARTMENT, FROM, TO);

        assertThat(sum(byProject, HoursRow::projectHours)).isEqualByComparingTo(approvedProjectHours);
        assertThat(sum(byClient, HoursRow::projectHours)).isEqualByComparingTo(approvedProjectHours);
        assertThat(sum(byDepartment, HoursRow::projectHours)).isEqualByComparingTo(approvedProjectHours);
        assertThat(byProject).extracting(HoursRow::totalHours).isSortedAccordingTo((a, b) -> b.compareTo(a));
        assertThat(sum(byDepartment, HoursRow::vacationHours)).isPositive();
        assertThat(sum(byDepartment, HoursRow::activityHours)).isPositive();
    }

    @Test
    void a_period_can_cut_a_week_in_half() {
        // Monday 2026-09-07 to Wednesday 2026-09-09: three working days of that week only
        LocalDate monday = LocalDate.of(2026, 9, 7);
        BigDecimal threeDays = sum(queries.hours(HoursGrouping.DEPARTMENT, monday, monday.plusDays(2)), HoursRow::totalHours);
        BigDecimal wholeWeek = sum(queries.hours(HoursGrouping.DEPARTMENT, monday, monday.plusDays(6)), HoursRow::totalHours);

        assertThat(threeDays).isPositive().isLessThan(wholeWeek);
    }

    @Test
    void profitability_uses_the_snapshot_and_separates_what_is_invoiced() {
        List<ProfitabilityRow> rows = queries.profitability(FROM, TO);

        assertThat(rows).isNotEmpty().allSatisfy(row -> {
            assertThat(row.billable()).isPositive();
            assertThat(row.invoiced()).isBetween(BigDecimal.ZERO, row.billable());
            assertThat(row.profit()).isEqualByComparingTo(row.billable().subtract(row.cost()));
        });
        // Only November is approved but not invoiced: a period inside it has nothing invoiced
        assertThat(queries.profitability(LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 29)))
                .allSatisfy(row -> assertThat(row.invoiced()).isZero());
        // ENERGY-IOT has approved weeks of its non-QA employees only
        assertThat(rows).extracting(ProfitabilityRow::code).contains("BANK-CORE", "ENERGY-IOT");
    }

    @Test
    void weekly_hours_can_be_limited_to_one_employee() {
        Long marta = jdbc.queryForObject("select id from employee where email = 'marta.lopez@gep.example'", Long.class);

        List<WeekHours> weeks = queries.weeklyHours(EnumSet.allOf(TimesheetStatus.class), marta,
                LocalDate.of(2026, 9, 7), LocalDate.of(2026, 9, 14));

        assertThat(weeks).hasSize(2).allSatisfy(week -> assertThat(
                week.projectHours().add(week.activityHours()).add(week.vacationHours())).isEqualByComparingTo("40"));
    }

    @Test
    void counts_timesheets_by_status_and_the_company_counters() {
        assertThat(queries.timesheetsByStatus(null)).containsKeys(TimesheetStatus.INVOICED, TimesheetStatus.SUBMITTED);
        assertThat(queries.activeEmployees()).isEqualTo(30);
        assertThat(queries.openProjects(LocalDate.of(2026, 3, 1))).isEqualTo(7); // TELCO-BSS ended in 2025
    }
}
