package com.example.gep.infrastructure.rest.project;

import com.example.gep.domain.employee.JobRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ProjectDtos {

    private ProjectDtos() {
    }

    public record ProjectRateRequest(
            @NotNull JobRole jobRole,
            @NotNull @DecimalMin("0") @DecimalMax("9999.99") @Digits(integer = 4, fraction = 2) BigDecimal hourlyRate) {
    }

    public record ProjectRequest(
            @NotBlank @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9_-]{1,19}$") String code,
            @NotBlank @Size(max = 150) String name,
            @NotNull Long clientId,
            @NotNull LocalDate startDate,
            @Schema(description = "Empty for open-ended projects") LocalDate endDate,
            // @Valid cascades the validation to every element of the list
            @NotNull @Size(max = 8) List<@Valid ProjectRateRequest> rates,
            @Schema(description = "Version read from the server. Required when updating (optimistic locking).")
            Long version) {
    }

    public record ProjectRateResponse(JobRole jobRole, BigDecimal hourlyRate) {
    }

    public record ProjectResponse(
            Long id,
            String code,
            String name,
            Long clientId,
            String clientName,
            LocalDate startDate,
            @Schema(types = {"string", "null"}, format = "date") LocalDate endDate,
            List<ProjectRateResponse> rates,
            Long version) {
    }

    public record AssignmentRequest(
            @NotNull Long employeeId,
            @NotNull LocalDate startDate,
            @Schema(description = "Empty: until further notice") LocalDate endDate) {
    }

    public record AssignmentResponse(
            Long id,
            Long projectId,
            String projectCode,
            String projectName,
            Long employeeId,
            String employeeName,
            JobRole employeeJobRole,
            LocalDate startDate,
            @Schema(types = {"string", "null"}, format = "date") LocalDate endDate) {
    }
}
