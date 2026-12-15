package com.example.gep.infrastructure.persistence.catalog;

import com.example.gep.domain.catalog.Sector;
import com.example.gep.domain.catalog.SectorRepository;
import org.springframework.stereotype.Component;

@Component
class SectorPersistenceAdapter extends CatalogPersistenceAdapter<Sector, SectorEntity> implements SectorRepository {

    SectorPersistenceAdapter(SectorJpaRepository repository, SectorEntityMapper mapper) {
        super(repository, mapper::toDomain, mapper::toEntity, "Sector");
    }
}
