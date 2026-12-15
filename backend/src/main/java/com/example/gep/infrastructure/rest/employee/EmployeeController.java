package com.example.gep.infrastructure.rest.employee;

import com.example.gep.application.employee.EmployeeService;
import com.example.gep.domain.employee.EmployeeSearch;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageQuery.SortDirection;
import com.example.gep.infrastructure.rest.PageResponse;
import com.example.gep.infrastructure.rest.employee.EmployeeDtos.EmailAvailabilityResponse;
import com.example.gep.infrastructure.rest.employee.EmployeeDtos.EmployeeRequest;
import com.example.gep.infrastructure.rest.employee.EmployeeDtos.EmployeeResponse;
import com.example.gep.infrastructure.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Managers browse employees; only administrators hire, edit, deactivate or reactivate them. */
@RestController
@RequestMapping("/api/employees")
@Tag(name = "Employees")
class EmployeeController {

    private final EmployeeService service;
    private final EmployeeRestMapper mapper;
    private final CurrentUser currentUser;

    EmployeeController(EmployeeService service, EmployeeRestMapper mapper, CurrentUser currentUser) {
        this.service = service;
        this.mapper = mapper;
        this.currentUser = currentUser;
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Searches employees, one page at a time")
    PageResponse<EmployeeResponse> searchEmployees(
            @Parameter(description = "Words to find in the name, email or national id")
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "name, email, jobRole, hireDate or hourlyCost")
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "ASC") SortDirection direction) {
        var result = service.search(new EmployeeSearch(search, departmentId, active),
                new PageQuery(page, size, sort, direction));
        return PageResponse.from(result, mapper::toResponse);
    }

    @GetMapping("/me")
    @Operation(summary = "Returns the employee record of the logged in user")
    EmployeeResponse currentEmployee() {
        return mapper.toResponse(service.current(currentUser.userId()));
    }

    @GetMapping("/email-availability")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Tells whether an email is free, optionally ignoring the employee being edited")
    EmailAvailabilityResponse checkEmployeeEmail(@RequestParam String email,
            @RequestParam(required = false) Long excludeId) {
        return new EmailAvailabilityResponse(service.isEmailAvailable(email, excludeId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    EmployeeResponse getEmployee(@PathVariable Long id) {
        return mapper.toResponse(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EmployeeResponse> hireEmployee(@Valid @RequestBody EmployeeRequest request) {
        EmployeeResponse created = mapper.toResponse(service.hire(mapper.toCommand(request)));
        return ResponseEntity.created(URI.create("/api/employees/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    EmployeeResponse updateEmployee(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return mapper.toResponse(service.update(id, mapper.toCommand(request), request.version()));
    }

    /** Actions that are not plain field edits get their own endpoint: intent is explicit and audited. */
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    EmployeeResponse deactivateEmployee(@PathVariable Long id) {
        return mapper.toResponse(service.deactivate(id));
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    EmployeeResponse activateEmployee(@PathVariable Long id) {
        return mapper.toResponse(service.activate(id));
    }
}
