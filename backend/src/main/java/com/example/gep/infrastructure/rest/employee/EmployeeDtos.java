package com.example.gep.infrastructure.rest.employee;

import com.example.gep.domain.employee.JobRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class EmployeeDtos {

    private EmployeeDtos() {
    }

    public record EmployeeRequest(
            @NotBlank @Size(max = 80) String firstName,
            @NotBlank @Size(max = 80) String lastName,
            @NotBlank @Size(max = 12) @Schema(description = "Spanish DNI or NIE", example = "12345678Z")
            String nationalId,
            @NotBlank @Email @Size(max = 254) String email,
            @NotNull JobRole jobRole,
            @NotNull Long departmentId,
            @NotNull @DecimalMin("0") @DecimalMax("9999.99") @Digits(integer = 4, fraction = 2)
            @Schema(description = "Cost of one hour of work for the company, in euros", example = "35.50")
            BigDecimal hourlyCost,
            @NotNull LocalDate hireDate,
            @Schema(description = "Version read from the server. Required when updating (optimistic locking).")
            Long version) {
    }

    public record EmployeeResponse(
            Long id,
            String firstName,
            String lastName,
            String fullName,
            String nationalId,
            String email,
            JobRole jobRole,
            Long departmentId,
            String departmentName,
            BigDecimal hourlyCost,
            LocalDate hireDate,
            boolean active,
            Long version) {
    }

    public record EmailAvailabilityResponse(boolean available) {
    }
}
