package com.example.gep.infrastructure.persistence.catalog;

import com.example.gep.domain.catalog.Department;
import com.example.gep.infrastructure.persistence.PersistenceValueMappers;
import org.mapstruct.Mapper;

@Mapper
interface DepartmentEntityMapper extends PersistenceValueMappers {

    Department toDomain(DepartmentEntity entity);

    DepartmentEntity toEntity(Department department);
}
