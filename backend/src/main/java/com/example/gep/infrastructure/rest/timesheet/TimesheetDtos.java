package com.example.gep.infrastructure.rest.timesheet;

import com.example.gep.domain.timesheet.EntryType;
import com.example.gep.domain.timesheet.TimesheetStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Timesheet DTOs. {@code @Nullable} (JSpecify) marks the response fields that may be null: springdoc
 * documents them as nullable, so the generated TypeScript types are {@code T | null}.
 */
public final class TimesheetDtos {

    private TimesheetDtos() {
    }

    public record TimesheetEntryRequest(@NotNull LocalDate date, @NotNull BigDecimal hours) {
    }

    public record TimesheetLineRequest(
            @NotNull EntryType type,
            @Schema(description = "Required for PROJECT lines") Long projectId,
            @Schema(description = "Required for ACTIVITY lines") Long activityId,
            @NotNull @Size(max = 7) List<@Valid TimesheetEntryRequest> entries) {
    }

    public record TimesheetRequest(
            @NotNull @Size(max = 30) List<@Valid TimesheetLineRequest> lines,
            @Schema(description = "Version read from the server. Required once the week has been saved.")
            Long version) {
    }

    public record VersionRequest(@NotNull Long version) {
    }

    public record RejectRequest(@NotBlank @Size(max = 500) String reason, @NotNull Long version) {
    }

    public record TimesheetEntryResponse(LocalDate date, BigDecimal hours) {
    }

    public record TimesheetLineResponse(
            EntryType type,
            @Nullable Long projectId,
            @Nullable String projectCode,
            @Nullable String projectName,
            @Nullable Long activityId,
            @Nullable String activityName,
            List<TimesheetEntryResponse> entries,
            BigDecimal totalHours,
            @Schema(description = "Snapshot taken on approval") @Nullable BigDecimal hourlyRate,
            @Schema(description = "Snapshot taken on approval") @Nullable BigDecimal hourlyCost) {
    }

    public record TimesheetResponse(
            @Schema(description = "Null while the week has never been saved") @Nullable Long id,
            Long employeeId,
            String employeeName,
            LocalDate weekStart,
            LocalDate weekEnd,
            TimesheetStatus status,
            @Nullable String rejectionReason,
            List<TimesheetLineResponse> lines,
            BigDecimal totalHours,
            @Schema(description = "Whether the employee can still change the hours") boolean editable,
            @Nullable Long version) {
    }

    public record TimesheetSummaryResponse(
            Long id,
            Long employeeId,
            String employeeName,
            LocalDate weekStart,
            TimesheetStatus status,
            BigDecimal totalHours,
            Long version) {
    }
}
