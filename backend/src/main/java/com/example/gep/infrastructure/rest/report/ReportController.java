package com.example.gep.infrastructure.rest.report;

import com.example.gep.application.report.ReportService;
import com.example.gep.domain.report.HoursGrouping;
import com.example.gep.infrastructure.rest.report.ReportDtos.HoursRowResponse;
import com.example.gep.infrastructure.rest.report.ReportDtos.MyDashboardResponse;
import com.example.gep.infrastructure.rest.report.ReportDtos.ProfitabilityRowResponse;
import com.example.gep.infrastructure.rest.report.ReportDtos.TeamDashboardResponse;
import com.example.gep.infrastructure.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Reports (managers) and dashboards. Figures only include approved and invoiced weeks. */
@RestController
@RequestMapping("/api")
@Tag(name = "Reports")
class ReportController {

    private final ReportService service;
    private final CurrentUser currentUser;

    ReportController(ReportService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping("/reports/hours")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Approved hours of a period per project, client or department")
    List<HoursRowResponse> hoursReport(
            @RequestParam HoursGrouping groupBy,
            @Parameter(description = "First day (inclusive)") @RequestParam LocalDate from,
            @Parameter(description = "Last day (inclusive); at most a year after from") @RequestParam LocalDate to) {
        return service.hours(groupBy, from, to).stream().map(HoursRowResponse::from).toList();
    }

    @GetMapping("/reports/profitability")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Billable amount, cost, profit and margin per project in a period")
    List<ProfitabilityRowResponse> profitabilityReport(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        return service.profitability(from, to).stream().map(ProfitabilityRowResponse::from).toList();
    }

    @GetMapping("/dashboard/me")
    @Operation(summary = "Counters and recent hours of the logged in employee")
    MyDashboardResponse myDashboard() {
        return MyDashboardResponse.from(service.myDashboard(currentUser.userId()));
    }

    @GetMapping("/dashboard/team")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Company counters and approved hours of the last weeks")
    TeamDashboardResponse teamDashboard() {
        return TeamDashboardResponse.from(service.teamDashboard());
    }
}
