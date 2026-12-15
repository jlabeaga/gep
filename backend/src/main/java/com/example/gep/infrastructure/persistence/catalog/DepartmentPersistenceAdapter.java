package com.example.gep.infrastructure.persistence.catalog;

import com.example.gep.domain.catalog.Department;
import com.example.gep.domain.catalog.DepartmentRepository;
import org.springframework.stereotype.Component;

@Component
class DepartmentPersistenceAdapter extends CatalogPersistenceAdapter<Department, DepartmentEntity> implements DepartmentRepository {

    DepartmentPersistenceAdapter(DepartmentJpaRepository repository, DepartmentEntityMapper mapper) {
        super(repository, mapper::toDomain, mapper::toEntity, "Department");
    }
}
