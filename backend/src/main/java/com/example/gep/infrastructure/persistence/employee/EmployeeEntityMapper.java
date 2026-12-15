package com.example.gep.infrastructure.persistence.employee;

import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.Employee.EmployeeProfile;
import com.example.gep.domain.employee.NationalId;
import com.example.gep.infrastructure.persistence.PersistenceValueMappers;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Nested domain ↔ flat table. {@code source = "."} builds the profile from the entity's own
 * properties; {@code target = "."} spreads the profile's properties over the entity.
 */
@Mapper
interface EmployeeEntityMapper extends PersistenceValueMappers {

    @Mapping(target = "profile", source = ".")
    Employee toDomain(EmployeeEntity entity);

    EmployeeProfile toProfile(EmployeeEntity entity);

    @Mapping(target = ".", source = "profile")
    EmployeeEntity toEntity(Employee employee);

    default NationalId toNationalId(String value) {
        return value == null ? null : NationalId.of(value);
    }

    default String fromNationalId(NationalId nationalId) {
        return nationalId == null ? null : nationalId.value();
    }
}
