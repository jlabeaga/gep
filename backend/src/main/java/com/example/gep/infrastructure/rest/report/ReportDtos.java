package com.example.gep.infrastructure.rest.report;

import com.example.gep.application.report.ReportService.MyDashboard;
import com.example.gep.application.report.ReportService.TeamDashboard;
import com.example.gep.domain.report.HoursRow;
import com.example.gep.domain.report.ProfitabilityRow;
import com.example.gep.domain.report.WeekHours;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Report DTOs. They copy the read models and add the derived figures (totals, profit, margin). */
public final class ReportDtos {

    private ReportDtos() {
    }

    public record HoursRowResponse(Long id, String code, String name, BigDecimal projectHours, BigDecimal activityHours,
            BigDecimal vacationHours, BigDecimal totalHours) {

        static HoursRowResponse from(HoursRow row) {
            return new HoursRowResponse(row.id(), row.code(), row.name(), row.projectHours(), row.activityHours(),
                    row.vacationHours(), row.totalHours());
        }
    }

    public record ProfitabilityRowResponse(
            Long projectId,
            String code,
            String name,
            String clientName,
            BigDecimal hours,
            BigDecimal billable,
            BigDecimal invoiced,
            BigDecimal cost,
            BigDecimal profit,
            @Schema(description = "Profit / billable (0.25 = 25 %); null when nothing is billable")
            @Nullable BigDecimal margin) {

        static ProfitabilityRowResponse from(ProfitabilityRow row) {
            return new ProfitabilityRowResponse(row.projectId(), row.code(), row.name(), row.clientName(), row.hours(),
                    row.billable(), row.invoiced(), row.cost(), row.profit(), row.margin());
        }
    }

    public record WeekHoursResponse(LocalDate weekStart, BigDecimal projectHours, BigDecimal activityHours,
            BigDecimal vacationHours) {

        static List<WeekHoursResponse> from(List<WeekHours> weeks) {
            return weeks.stream()
                    .map(week -> new WeekHoursResponse(week.weekStart(), week.projectHours(), week.activityHours(),
                            week.vacationHours()))
                    .toList();
        }
    }

    public record MyDashboardResponse(long draftWeeks, long rejectedWeeks, long submittedWeeks,
            @Schema(description = "Own hours of the last 12 weeks, in any status") List<WeekHoursResponse> weeks) {

        static MyDashboardResponse from(MyDashboard dashboard) {
            return new MyDashboardResponse(dashboard.draftWeeks(), dashboard.rejectedWeeks(),
                    dashboard.submittedWeeks(), WeekHoursResponse.from(dashboard.weeks()));
        }
    }

    public record TeamDashboardResponse(long activeEmployees, long openProjects, long pendingApproval,
            long pendingInvoicing,
            @Schema(description = "Approved and invoiced hours of the last 12 weeks") List<WeekHoursResponse> weeks) {

        static TeamDashboardResponse from(TeamDashboard dashboard) {
            return new TeamDashboardResponse(dashboard.activeEmployees(), dashboard.openProjects(),
                    dashboard.pendingApproval(), dashboard.pendingInvoicing(), WeekHoursResponse.from(dashboard.weeks()));
        }
    }
}
