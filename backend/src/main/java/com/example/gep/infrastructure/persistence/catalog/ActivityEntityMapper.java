package com.example.gep.infrastructure.persistence.catalog;

import com.example.gep.domain.catalog.Activity;
import com.example.gep.infrastructure.persistence.PersistenceValueMappers;
import org.mapstruct.Mapper;

@Mapper
interface ActivityEntityMapper extends PersistenceValueMappers {

    Activity toDomain(ActivityEntity entity);

    ActivityEntity toEntity(Activity activity);
}
