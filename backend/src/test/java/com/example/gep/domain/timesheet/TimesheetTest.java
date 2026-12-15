package com.example.gep.domain.timesheet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.gep.domain.shared.BusinessRuleException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TimesheetTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 3, 2);
    private static final Long PROJECT = 10L;
    private static final Long OTHER_PROJECT = 11L;

    private static TimeEntry hours(int dayOfWeek, String hours) {
        return new TimeEntry(MONDAY.plusDays(dayOfWeek), new BigDecimal(hours));
    }

    private static Timesheet draftWithHours() {
        Timesheet timesheet = Timesheet.start(1L, MONDAY);
        timesheet.replaceLines(List.of(
                TimesheetLine.project(PROJECT, List.of(hours(0, "8"), hours(1, "7.5"))),
                TimesheetLine.vacation(List.of(hours(4, "8")))));
        return timesheet;
    }

    private static void assertRuleBroken(Runnable action, String code) {
        assertThatThrownBy(action::run).isInstanceOf(BusinessRuleException.class).extracting("code").isEqualTo(code);
    }

    @Nested
    class Hours {

        @ParameterizedTest
        @ValueSource(strings = { "0", "-1", "12.5", "7.25" })
        void must_be_positive_half_hours_up_to_12(String value) {
            assertThatIllegalArgumentException().isThrownBy(() -> hours(0, value));
        }

        @Test
        void are_added_up_per_day_and_week() {
            Timesheet timesheet = draftWithHours();

            assertThat(timesheet.totalHours()).isEqualByComparingTo("23.5");
            assertThat(timesheet.dailyTotals()).containsEntry(MONDAY.plusDays(1), new BigDecimal("7.5"));
        }

        @Test
        void cannot_exceed_12_per_day_across_lines() {
            Timesheet timesheet = Timesheet.start(1L, MONDAY);

            assertRuleBroken(() -> timesheet.replaceLines(List.of(
                    TimesheetLine.project(PROJECT, List.of(hours(2, "8"))),
                    TimesheetLine.project(OTHER_PROJECT, List.of(hours(2, "4.5"))))), Timesheet.DAY_LIMIT_EXCEEDED);
        }

        @Test
        void must_be_inside_the_week() {
            Timesheet timesheet = Timesheet.start(1L, MONDAY);

            assertThatIllegalArgumentException().isThrownBy(() -> timesheet.replaceLines(
                    List.of(TimesheetLine.vacation(List.of(hours(7, "8"))))));
        }

        @Test
        void the_same_project_cannot_appear_twice() {
            Timesheet timesheet = Timesheet.start(1L, MONDAY);

            assertRuleBroken(() -> timesheet.replaceLines(List.of(
                    TimesheetLine.project(PROJECT, List.of(hours(0, "4"))),
                    TimesheetLine.project(PROJECT, List.of(hours(1, "4"))))), Timesheet.DUPLICATED_LINE);
        }
    }

    @Test
    void a_week_starts_on_monday() {
        assertThatIllegalArgumentException().isThrownBy(() -> Timesheet.start(1L, MONDAY.plusDays(1)));
    }

    @Nested
    class Workflow {

        @Test
        void goes_from_draft_to_invoiced_taking_the_snapshot_on_approval() {
            Timesheet timesheet = draftWithHours();

            timesheet.submit();
            timesheet.approve(project -> Optional.of(new BigDecimal("60")), new BigDecimal("35"));

            assertThat(timesheet.getStatus()).isEqualTo(TimesheetStatus.APPROVED);
            TimesheetLine projectLine = timesheet.getLines().getFirst();
            assertThat(projectLine.hourlyRate()).isEqualByComparingTo("60");
            assertThat(projectLine.hourlyCost()).isEqualByComparingTo("35");
            assertThat(timesheet.getLines().get(1).hasSnapshot()).isFalse(); // vacation

            timesheet.invoice();
            assertThat(timesheet.getStatus()).isEqualTo(TimesheetStatus.INVOICED);
        }

        @Test
        void an_empty_week_cannot_be_submitted() {
            assertRuleBroken(Timesheet.start(1L, MONDAY)::submit, Timesheet.EMPTY);
        }

        @Test
        void cannot_be_approved_without_a_rate_for_the_job_role() {
            Timesheet timesheet = draftWithHours();
            timesheet.submit();

            assertRuleBroken(() -> timesheet.approve(project -> Optional.empty(), BigDecimal.TEN),
                    Timesheet.RATE_MISSING);
            assertThat(timesheet.getStatus()).isEqualTo(TimesheetStatus.SUBMITTED);
        }

        @Test
        void a_rejection_clears_the_snapshot_and_the_employee_can_fix_and_resubmit() {
            Timesheet timesheet = draftWithHours();
            timesheet.submit();
            timesheet.approve(project -> Optional.of(BigDecimal.TEN), BigDecimal.ONE);

            timesheet.reject("  Wrong project on Tuesday  ");

            assertThat(timesheet.getStatus()).isEqualTo(TimesheetStatus.REJECTED);
            assertThat(timesheet.getRejectionReason()).isEqualTo("Wrong project on Tuesday");
            assertThat(timesheet.getLines()).noneMatch(TimesheetLine::hasSnapshot);

            timesheet.replaceLines(List.of(TimesheetLine.vacation(List.of(hours(0, "8")))));
            timesheet.submit();
            assertThat(timesheet.getStatus()).isEqualTo(TimesheetStatus.SUBMITTED);
        }

        @Test
        void a_rejection_needs_a_reason() {
            Timesheet timesheet = draftWithHours();
            timesheet.submit();

            assertThatIllegalArgumentException().isThrownBy(() -> timesheet.reject(" "));
        }

        @Test
        void submitted_and_invoiced_weeks_cannot_be_edited() {
            Timesheet timesheet = draftWithHours();
            timesheet.submit();

            assertRuleBroken(() -> timesheet.replaceLines(List.of()), Timesheet.NOT_EDITABLE);
        }

        @Test
        void invoiced_is_final() {
            Timesheet timesheet = draftWithHours();
            timesheet.submit();
            timesheet.approve(project -> Optional.of(BigDecimal.TEN), BigDecimal.ONE);
            timesheet.invoice();

            assertRuleBroken(() -> timesheet.reject("Too late"), Timesheet.INVALID_TRANSITION);
            assertRuleBroken(timesheet::requireEditable, Timesheet.NOT_EDITABLE);
        }

        @Test
        void only_submitted_weeks_can_be_approved() {
            assertRuleBroken(() -> draftWithHours().approve(project -> Optional.of(BigDecimal.TEN), BigDecimal.ONE),
                    Timesheet.INVALID_TRANSITION);
        }
    }
}
