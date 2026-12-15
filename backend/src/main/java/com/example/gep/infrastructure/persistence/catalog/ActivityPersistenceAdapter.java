package com.example.gep.infrastructure.persistence.catalog;

import com.example.gep.domain.catalog.Activity;
import com.example.gep.domain.catalog.ActivityRepository;
import org.springframework.stereotype.Component;

@Component
class ActivityPersistenceAdapter extends CatalogPersistenceAdapter<Activity, ActivityEntity> implements ActivityRepository {

    ActivityPersistenceAdapter(ActivityJpaRepository repository, ActivityEntityMapper mapper) {
        super(repository, mapper::toDomain, mapper::toEntity, "Activity");
    }
}
