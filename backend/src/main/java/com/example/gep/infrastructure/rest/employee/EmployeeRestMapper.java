package com.example.gep.infrastructure.rest.employee;

import com.example.gep.application.employee.EmployeeService.EmployeeCommand;
import com.example.gep.application.employee.EmployeeService.EmployeeView;
import com.example.gep.domain.employee.NationalId;
import com.example.gep.domain.shared.Email;
import com.example.gep.infrastructure.rest.employee.EmployeeDtos.EmployeeRequest;
import com.example.gep.infrastructure.rest.employee.EmployeeDtos.EmployeeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface EmployeeRestMapper {

    @Mapping(target = "id", source = "employee.id")
    @Mapping(target = "active", source = "employee.active")
    @Mapping(target = "version", source = "employee.version")
    @Mapping(target = ".", source = "employee.profile")
    @Mapping(target = "fullName", expression = "java(view.employee().getProfile().fullName())")
    EmployeeResponse toResponse(EmployeeView view);

    EmployeeCommand toCommand(EmployeeRequest request);

    default String map(Email email) {
        return email.value();
    }

    default String map(NationalId nationalId) {
        return nationalId.value();
    }
}
