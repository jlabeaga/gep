package com.example.gep.infrastructure.rest.catalog;

import com.example.gep.application.catalog.CatalogItemCommand;
import com.example.gep.domain.catalog.CatalogItem;
import com.example.gep.domain.shared.Code;
import com.example.gep.infrastructure.rest.catalog.CatalogDtos.CatalogItemRequest;
import com.example.gep.infrastructure.rest.catalog.CatalogDtos.CatalogItemResponse;
import org.mapstruct.Mapper;

@Mapper
interface CatalogRestMapper {

    CatalogItemResponse toResponse(CatalogItem item);

    CatalogItemCommand toCommand(CatalogItemRequest request);

    default String map(Code code) {
        return code.value();
    }
}
