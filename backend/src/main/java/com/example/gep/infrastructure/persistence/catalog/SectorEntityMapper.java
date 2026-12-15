package com.example.gep.infrastructure.persistence.catalog;

import com.example.gep.domain.catalog.Sector;
import com.example.gep.infrastructure.persistence.PersistenceValueMappers;
import org.mapstruct.Mapper;

@Mapper
interface SectorEntityMapper extends PersistenceValueMappers {

    Sector toDomain(SectorEntity entity);

    SectorEntity toEntity(Sector sector);
}
