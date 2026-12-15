package com.example.gep.infrastructure.rest.catalog;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTOs shared by the department, sector and activity endpoints. */
public final class CatalogDtos {

    private CatalogDtos() {
    }

    public record CatalogItemRequest(
            @NotBlank @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9_-]{1,19}$") @Schema(example = "DEV") String code,
            @NotBlank @Size(max = 100) @Schema(example = "Software Development") String name,
            @Schema(description = "Version read from the server. Required when updating (optimistic locking).")
            Long version) {
    }

    public record CatalogItemResponse(Long id, String code, String name, Long version) {
    }
}
