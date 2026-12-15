package com.example.gep.infrastructure.rest.timesheet;

import com.example.gep.application.timesheet.TimesheetService;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.timesheet.TimesheetSearch;
import com.example.gep.domain.timesheet.TimesheetStatus;
import com.example.gep.infrastructure.rest.PageResponse;
import com.example.gep.infrastructure.rest.timesheet.TimesheetDtos.RejectRequest;
import com.example.gep.infrastructure.rest.timesheet.TimesheetDtos.TimesheetRequest;
import com.example.gep.infrastructure.rest.timesheet.TimesheetDtos.TimesheetResponse;
import com.example.gep.infrastructure.rest.timesheet.TimesheetDtos.TimesheetSummaryResponse;
import com.example.gep.infrastructure.rest.timesheet.TimesheetDtos.VersionRequest;
import com.example.gep.infrastructure.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Two kinds of endpoints:
 * <ul>
 *   <li>{@code /mine/...}: any employee, on their own weeks. The employee comes from the token, so
 *       nobody can read or change somebody else's hours by changing an id in the URL.</li>
 *   <li>{@code /{id}/...}: managers review everybody's timesheets.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/timesheets")
@Tag(name = "Timesheets")
class TimesheetController {

    private final TimesheetService service;
    private final TimesheetRestMapper mapper;
    private final CurrentUser currentUser;

    TimesheetController(TimesheetService service, TimesheetRestMapper mapper, CurrentUser currentUser) {
        this.service = service;
        this.mapper = mapper;
        this.currentUser = currentUser;
    }

    @GetMapping("/mine")
    @Operation(summary = "Timesheets of the logged in employee, most recent weeks first")
    PageResponse<TimesheetSummaryResponse> listMyTimesheets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return PageResponse.from(service.myTimesheets(currentUser.userId(), PageQuery.of(page, size)),
                mapper::toResponse);
    }

    @GetMapping("/mine/{weekStart}")
    @Operation(summary = "A week of the logged in employee (an empty draft if it was never saved)")
    TimesheetResponse getMyTimesheet(@Parameter(description = "Monday of the week") @PathVariable LocalDate weekStart) {
        return mapper.toResponse(service.myWeek(currentUser.userId(), weekStart));
    }

    @PutMapping("/mine/{weekStart}")
    @Operation(summary = "Saves all the lines of a week (only while DRAFT or REJECTED)")
    TimesheetResponse saveMyTimesheet(@PathVariable LocalDate weekStart, @Valid @RequestBody TimesheetRequest request) {
        return mapper.toResponse(service.saveMyWeek(currentUser.userId(), weekStart,
                mapper.toCommands(request.lines()), request.version()));
    }

    @PostMapping("/mine/{weekStart}/submit")
    @Operation(summary = "Sends a week for approval")
    TimesheetResponse submitMyTimesheet(@PathVariable LocalDate weekStart, @Valid @RequestBody VersionRequest request) {
        return mapper.toResponse(service.submitMyWeek(currentUser.userId(), weekStart, request.version()));
    }

    @DeleteMapping("/mine/{weekStart}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Discards a week that is still a draft or was rejected")
    void discardMyTimesheet(@PathVariable LocalDate weekStart) {
        service.discardMyWeek(currentUser.userId(), weekStart);
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Searches timesheets, most recent weeks first")
    PageResponse<TimesheetSummaryResponse> searchTimesheets(
            @RequestParam(required = false) TimesheetStatus status,
            @RequestParam(required = false) Long employeeId,
            @Parameter(description = "First week (Monday) to include") @RequestParam(required = false) LocalDate from,
            @Parameter(description = "Last week (Monday) to include") @RequestParam(required = false) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return PageResponse.from(
                service.search(new TimesheetSearch(status, employeeId, from, to), PageQuery.of(page, size)),
                mapper::toResponse);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    TimesheetResponse getTimesheet(@PathVariable Long id) {
        return mapper.toResponse(service.get(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Approves a submitted week and takes the snapshot of rates and costs")
    TimesheetResponse approveTimesheet(@PathVariable Long id, @Valid @RequestBody VersionRequest request) {
        return mapper.toResponse(service.approve(id, request.version()));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Sends a submitted or approved week back to the employee")
    TimesheetResponse rejectTimesheet(@PathVariable Long id, @Valid @RequestBody RejectRequest request) {
        return mapper.toResponse(service.reject(id, request.reason(), request.version()));
    }

    @PostMapping("/{id}/invoice")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Marks an approved week as invoiced (final)")
    TimesheetResponse invoiceTimesheet(@PathVariable Long id, @Valid @RequestBody VersionRequest request) {
        return mapper.toResponse(service.invoice(id, request.version()));
    }
}
