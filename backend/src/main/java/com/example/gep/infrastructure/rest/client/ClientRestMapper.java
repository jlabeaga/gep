package com.example.gep.infrastructure.rest.client;

import com.example.gep.application.client.ClientService.ClientCommand;
import com.example.gep.application.client.ClientService.ClientView;
import com.example.gep.domain.client.TaxId;
import com.example.gep.infrastructure.rest.client.ClientDtos.ClientRequest;
import com.example.gep.infrastructure.rest.client.ClientDtos.ClientResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface ClientRestMapper {

    /** Flattens the read model: nested {@code client.*} properties become top-level fields. */
    @Mapping(target = "id", source = "client.id")
    @Mapping(target = "name", source = "client.name")
    @Mapping(target = "taxId", source = "client.taxId")
    @Mapping(target = "sectorId", source = "client.sectorId")
    @Mapping(target = "version", source = "client.version")
    ClientResponse toResponse(ClientView view);

    ClientCommand toCommand(ClientRequest request);

    default String map(TaxId taxId) {
        return taxId.value();
    }
}
