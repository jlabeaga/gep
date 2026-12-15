package com.example.gep.infrastructure.persistence.timesheet;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.timesheet.EntryType;
import com.example.gep.domain.timesheet.TimeEntry;
import com.example.gep.domain.timesheet.Timesheet;
import com.example.gep.domain.timesheet.TimesheetLine;
import com.example.gep.domain.timesheet.TimesheetSearch;
import com.example.gep.domain.timesheet.TimesheetStatus;
import com.example.gep.support.PersistenceAdapterTest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@PersistenceAdapterTest
@Import({ TimesheetPersistenceAdapter.class, TimesheetEntityMapperImpl.class })
class TimesheetPersistenceAdapterTest {

    private static final LocalDate FUTURE_MONDAY = LocalDate.of(2030, 1, 7);

    @Autowired
    TimesheetPersistenceAdapter timesheets;

    @Autowired
    JdbcTemplate jdbc;

    private Long employeeId(String email) {
        return jdbc.queryForObject("select id from employee where email = ?", Long.class, email);
    }

    private Long projectId(String code) {
        return jdbc.queryForObject("select id from project where code = ?", Long.class, code);
    }

    @Test
    void the_sample_data_has_a_snapshot_on_every_approved_project_line() {
        Integer withoutSnapshot = jdbc.queryForObject("""
                select count(*) from timesheet_line l join timesheet t on t.id = l.timesheet_id
                where t.status in ('APPROVED', 'INVOICED') and l.type = 'PROJECT' and l.hourly_rate is null
                """, Integer.class);
        Integer daysOverLimit = jdbc.queryForObject("""
                select count(*) from (select l.timesheet_id, e.work_date from timesheet_entry e
                join timesheet_line l on l.id = e.line_id group by 1, 2 having sum(e.hours) > 12) as days
                """, Integer.class);

        assertThat(withoutSnapshot).isZero();
        assertThat(daysOverLimit).isZero();
    }

    @Test
    void loads_a_sample_week_with_its_lines_and_entries() {
        Timesheet week = timesheets.findByEmployeeIdAndWeekStart(
                employeeId("marta.lopez@gep.example"), LocalDate.of(2026, 9, 7)).orElseThrow();

        assertThat(week.getStatus()).isEqualTo(TimesheetStatus.INVOICED);
        assertThat(week.totalHours()).isEqualByComparingTo("40");
        assertThat(week.getLines()).extracting(TimesheetLine::type)
                .containsExactly(EntryType.PROJECT, EntryType.PROJECT, EntryType.ACTIVITY);
    }

    @Test
    void saving_replaces_the_lines_and_increments_the_version() {
        Long marta = employeeId("marta.lopez@gep.example");
        Long project = projectId("BANK-CORE");
        Timesheet draft = Timesheet.start(marta, FUTURE_MONDAY);
        draft.replaceLines(List.of(
                TimesheetLine.project(project, List.of(entry(0, "8"), entry(1, "8"))),
                TimesheetLine.vacation(List.of(entry(4, "8")))));
        Timesheet saved = timesheets.save(draft);

        saved.replaceLines(List.of(TimesheetLine.project(project, List.of(entry(2, "4.5")))));
        Timesheet updated = timesheets.save(saved);

        assertThat(updated.getVersion()).isEqualTo(saved.getVersion() + 1);
        assertThat(timesheets.findById(saved.getId()).orElseThrow().getLines())
                .singleElement()
                .satisfies(line -> assertThat(line.entries()).containsExactly(entry(2, "4.5")));
        assertThat(jdbc.queryForObject("select count(*) from timesheet_line where timesheet_id = ?", Integer.class,
                saved.getId())).isEqualTo(1);
    }

    @Test
    void searches_by_status_most_recent_weeks_first() {
        var submitted = timesheets.search(new TimesheetSearch(TimesheetStatus.SUBMITTED, null, null, null),
                PageQuery.of(0, 100));

        assertThat(submitted.content()).isNotEmpty()
                .allMatch(timesheet -> timesheet.getStatus() == TimesheetStatus.SUBMITTED)
                .extracting(Timesheet::getWeekStart)
                .isSortedAccordingTo((a, b) -> b.compareTo(a));
    }

    @Test
    void keeps_only_the_unapproved_weeks_of_the_qa_without_rate() {
        var paula = timesheets.search(new TimesheetSearch(null, employeeId("paula.diaz@gep.example"), null, null),
                PageQuery.of(0, 20));

        assertThat(paula.content()).extracting(Timesheet::getStatus)
                .doesNotContain(TimesheetStatus.APPROVED, TimesheetStatus.INVOICED)
                .isNotEmpty();
    }

    private static TimeEntry entry(int day, String hours) {
        return new TimeEntry(FUTURE_MONDAY.plusDays(day), new BigDecimal(hours));
    }
}
