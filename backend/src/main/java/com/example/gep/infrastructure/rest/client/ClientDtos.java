package com.example.gep.infrastructure.rest.client;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class ClientDtos {

    private ClientDtos() {
    }

    public record ClientRequest(
            @NotBlank @Size(max = 150) @Schema(example = "Banco Atlántico S.A.") String name,
            @NotBlank @Size(max = 12) @Schema(description = "Spanish company tax id (CIF)", example = "A58102344")
            String taxId,
            @NotNull Long sectorId,
            @Schema(description = "Version read from the server. Required when updating (optimistic locking).")
            Long version) {
    }

    public record ClientResponse(Long id, String name, String taxId, Long sectorId, String sectorName, Long version) {
    }
}
