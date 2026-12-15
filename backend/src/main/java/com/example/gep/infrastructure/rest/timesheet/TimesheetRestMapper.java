package com.example.gep.infrastructure.rest.timesheet;

import com.example.gep.application.timesheet.TimesheetService.EntryCommand;
import com.example.gep.application.timesheet.TimesheetService.LineCommand;
import com.example.gep.application.timesheet.TimesheetService.TimesheetSummary;
import com.example.gep.application.timesheet.TimesheetService.TimesheetView;
import com.example.gep.domain.catalog.Activity;
import com.example.gep.domain.project.Project;
import com.example.gep.domain.timesheet.Timesheet;
import com.example.gep.domain.timesheet.TimesheetLine;
import com.example.gep.infrastructure.rest.timesheet.TimesheetDtos.TimesheetEntryResponse;
import com.example.gep.infrastructure.rest.timesheet.TimesheetDtos.TimesheetLineRequest;
import com.example.gep.infrastructure.rest.timesheet.TimesheetDtos.TimesheetLineResponse;
import com.example.gep.infrastructure.rest.timesheet.TimesheetDtos.TimesheetResponse;
import com.example.gep.infrastructure.rest.timesheet.TimesheetDtos.TimesheetSummaryResponse;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Written by hand instead of with MapStruct: each line looks up the names of its project or
 * activity in the maps of the view, which would need as much configuration as code.
 */
@Component
class TimesheetRestMapper {

    TimesheetResponse toResponse(TimesheetView view) {
        Timesheet timesheet = view.timesheet();
        return new TimesheetResponse(
                timesheet.getId(),
                view.employee().getId(),
                view.employee().getProfile().fullName(),
                timesheet.getWeekStart(),
                timesheet.weekEnd(),
                timesheet.getStatus(),
                timesheet.getRejectionReason(),
                timesheet.getLines().stream().map(line -> toResponse(line, view)).toList(),
                timesheet.totalHours(),
                timesheet.getStatus().isEditable(),
                timesheet.getVersion());
    }

    TimesheetSummaryResponse toResponse(TimesheetSummary summary) {
        Timesheet timesheet = summary.timesheet();
        return new TimesheetSummaryResponse(
                timesheet.getId(),
                timesheet.getEmployeeId(),
                summary.employee().getProfile().fullName(),
                timesheet.getWeekStart(),
                timesheet.getStatus(),
                timesheet.totalHours(),
                timesheet.getVersion());
    }

    List<LineCommand> toCommands(List<TimesheetLineRequest> lines) {
        return lines.stream()
                .map(line -> new LineCommand(line.type(), line.projectId(), line.activityId(), line.entries().stream()
                        .map(entry -> new EntryCommand(entry.date(), entry.hours()))
                        .toList()))
                .toList();
    }

    private TimesheetLineResponse toResponse(TimesheetLine line, TimesheetView view) {
        Optional<Project> project = Optional.ofNullable(line.projectId()).map(view.projects()::get);
        Optional<Activity> activity = Optional.ofNullable(line.activityId()).map(view.activities()::get);
        return new TimesheetLineResponse(
                line.type(),
                line.projectId(),
                project.map(p -> p.getCode().value()).orElse(null),
                project.map(Project::getName).orElse(null),
                line.activityId(),
                activity.map(Activity::getName).orElse(null),
                line.entries().stream().map(entry -> new TimesheetEntryResponse(entry.date(), entry.hours())).toList(),
                line.totalHours(),
                line.hourlyRate(),
                line.hourlyCost());
    }
}
