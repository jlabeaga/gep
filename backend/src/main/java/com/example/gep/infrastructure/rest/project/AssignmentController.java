package com.example.gep.infrastructure.rest.project;

import com.example.gep.application.project.AssignmentService;
import com.example.gep.infrastructure.rest.project.ProjectDtos.AssignmentRequest;
import com.example.gep.infrastructure.rest.project.ProjectDtos.AssignmentResponse;
import com.example.gep.infrastructure.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Managers assign employees to projects; every employee can read their own assignments. */
@RestController
@RequestMapping("/api")
@Tag(name = "Assignments")
class AssignmentController {

    private final AssignmentService service;
    private final ProjectRestMapper mapper;
    private final CurrentUser currentUser;

    AssignmentController(AssignmentService service, ProjectRestMapper mapper, CurrentUser currentUser) {
        this.service = service;
        this.mapper = mapper;
        this.currentUser = currentUser;
    }

    @GetMapping("/projects/{projectId}/assignments")
    @PreAuthorize("hasRole('MANAGER')")
    List<AssignmentResponse> listProjectAssignments(@PathVariable Long projectId) {
        return service.ofProject(projectId).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/projects/{projectId}/assignments")
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    AssignmentResponse assignEmployee(@PathVariable Long projectId, @Valid @RequestBody AssignmentRequest request) {
        return mapper.toResponse(service.assign(projectId, mapper.toCommand(request)));
    }

    @DeleteMapping("/projects/{projectId}/assignments/{assignmentId}")
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void unassignEmployee(@PathVariable Long projectId, @PathVariable Long assignmentId) {
        service.unassign(projectId, assignmentId);
    }

    @GetMapping("/employees/me/assignments")
    @Operation(summary = "Projects the logged in user is assigned to")
    List<AssignmentResponse> listMyAssignments() {
        return service.ofUser(currentUser.userId()).stream().map(mapper::toResponse).toList();
    }
}
