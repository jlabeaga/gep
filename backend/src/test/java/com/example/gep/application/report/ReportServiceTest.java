package com.example.gep.application.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;

import com.example.gep.domain.employee.EmployeeRepository;
import com.example.gep.domain.report.HoursGrouping;
import com.example.gep.domain.report.ReportQueries;
import com.example.gep.domain.report.WeekHours;
import com.example.gep.domain.timesheet.TimesheetStatus;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    /** A Thursday: the current week started on Monday 2026-12-07. */
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-10T10:00:00Z"), ZoneId.of("Europe/Madrid"));

    @Mock
    ReportQueries queries;

    @Mock
    EmployeeRepository employees;

    ReportService service;

    @BeforeEach
    void setUp() {
        service = new ReportService(queries, employees, CLOCK);
    }

    @Test
    void rejects_periods_that_end_before_they_start_or_last_more_than_a_year() {
        LocalDate start = LocalDate.of(2026, 1, 1);

        assertThatIllegalArgumentException().isThrownBy(() -> service.hours(HoursGrouping.PROJECT, start, start.minusDays(1)));
        assertThatIllegalArgumentException().isThrownBy(() -> service.profitability(start, start.plusDays(366)));
        service.profitability(start, start.plusDays(365)); // a leap-year-long period is fine
    }

    @Test
    void the_team_dashboard_shows_the_last_12_weeks_filling_the_gaps_with_zeros() {
        LocalDate weekWithHours = LocalDate.of(2026, 11, 30);
        given(queries.weeklyHours(any(), isNull(), eq(LocalDate.of(2026, 9, 21)), eq(LocalDate.of(2026, 12, 7))))
                .willReturn(List.of(new WeekHours(weekWithHours, new BigDecimal("80"), BigDecimal.ZERO, BigDecimal.ZERO)));
        given(queries.timesheetsByStatus(null)).willReturn(Map.of(TimesheetStatus.SUBMITTED, 4L));

        var dashboard = service.teamDashboard();

        assertThat(dashboard.weeks()).hasSize(ReportService.DASHBOARD_WEEKS);
        assertThat(dashboard.weeks().getFirst().weekStart()).isEqualTo(LocalDate.of(2026, 9, 21));
        assertThat(dashboard.weeks().getLast().weekStart()).isEqualTo(LocalDate.of(2026, 12, 7));
        assertThat(dashboard.weeks().get(10).projectHours()).isEqualByComparingTo("80");
        assertThat(dashboard.weeks().get(11).projectHours()).isZero();
        assertThat(dashboard.pendingApproval()).isEqualTo(4);
        assertThat(dashboard.pendingInvoicing()).isZero();
    }
}
