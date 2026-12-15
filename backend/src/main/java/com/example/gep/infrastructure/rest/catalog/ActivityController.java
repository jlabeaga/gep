package com.example.gep.infrastructure.rest.catalog;

import com.example.gep.application.catalog.ActivityService;
import com.example.gep.infrastructure.rest.catalog.CatalogDtos.CatalogItemRequest;
import com.example.gep.infrastructure.rest.catalog.CatalogDtos.CatalogItemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Any authenticated user can read the catalog (forms need it); only administrators change it.
 * Method names become the OpenAPI operationIds, so they must be unique across controllers.
 */
@RestController
@RequestMapping("/api/activities")
@Tag(name = "Activities")
class ActivityController {

    private final ActivityService service;
    private final CatalogRestMapper mapper;

    ActivityController(ActivityService service, CatalogRestMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Lists all the activities ordered by name")
    List<CatalogItemResponse> listActivities() {
        return service.list().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    CatalogItemResponse getActivity(@PathVariable Long id) {
        return mapper.toResponse(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED) // documents 201 in OpenAPI; ResponseEntity adds the Location header
    ResponseEntity<CatalogItemResponse> createActivity(@Valid @RequestBody CatalogItemRequest request) {
        CatalogItemResponse created = mapper.toResponse(service.create(mapper.toCommand(request)));
        return ResponseEntity.created(URI.create("/api/activities/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    CatalogItemResponse updateActivity(@PathVariable Long id, @Valid @RequestBody CatalogItemRequest request) {
        return mapper.toResponse(service.update(id, mapper.toCommand(request), request.version()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteActivity(@PathVariable Long id) {
        service.delete(id);
    }
}
