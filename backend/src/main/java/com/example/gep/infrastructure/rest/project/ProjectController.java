package com.example.gep.infrastructure.rest.project;

import com.example.gep.application.project.ProjectService;
import com.example.gep.domain.project.ProjectSearch;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageQuery.SortDirection;
import com.example.gep.infrastructure.rest.PageResponse;
import com.example.gep.infrastructure.rest.project.ProjectDtos.ProjectRequest;
import com.example.gep.infrastructure.rest.project.ProjectDtos.ProjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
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

/** Managers browse projects; administrators create them and maintain their rates. */
@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projects")
class ProjectController {

    private final ProjectService service;
    private final ProjectRestMapper mapper;

    ProjectController(ProjectService service, ProjectRestMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Searches projects, one page at a time")
    PageResponse<ProjectResponse> searchProjects(
            @Parameter(description = "Words to find in the code or the name")
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long clientId,
            @Parameter(description = "Only projects open on this date")
            @RequestParam(required = false) LocalDate openOn,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "code, name, startDate or endDate")
            @RequestParam(defaultValue = "code") String sort,
            @RequestParam(defaultValue = "ASC") SortDirection direction) {
        var result = service.search(new ProjectSearch(search, clientId, openOn),
                new PageQuery(page, size, sort, direction));
        return PageResponse.from(result, mapper::toResponse);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    ProjectResponse getProject(@PathVariable Long id) {
        return mapper.toResponse(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request) {
        ProjectResponse created = mapper.toResponse(service.create(mapper.toCommand(request)));
        return ResponseEntity.created(URI.create("/api/projects/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    ProjectResponse updateProject(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
        return mapper.toResponse(service.update(id, mapper.toCommand(request), request.version()));
    }
}
