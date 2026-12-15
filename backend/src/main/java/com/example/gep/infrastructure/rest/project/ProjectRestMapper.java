package com.example.gep.infrastructure.rest.project;

import com.example.gep.application.project.AssignmentService.AssignCommand;
import com.example.gep.application.project.AssignmentService.AssignmentView;
import com.example.gep.application.project.ProjectService.ProjectCommand;
import com.example.gep.application.project.ProjectService.ProjectView;
import com.example.gep.domain.shared.Code;
import com.example.gep.infrastructure.rest.project.ProjectDtos.AssignmentRequest;
import com.example.gep.infrastructure.rest.project.ProjectDtos.AssignmentResponse;
import com.example.gep.infrastructure.rest.project.ProjectDtos.ProjectRequest;
import com.example.gep.infrastructure.rest.project.ProjectDtos.ProjectResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
interface ProjectRestMapper {

    @Mapping(target = ".", source = "project")
    ProjectResponse toResponse(ProjectView view);

    ProjectCommand toCommand(ProjectRequest request);

    @Mapping(target = ".", source = "assignment")
    @Mapping(target = "projectCode", source = "project.code")
    @Mapping(target = "projectName", source = "project.name")
    @Mapping(target = "employeeName", expression = "java(view.employee().getProfile().fullName())")
    @Mapping(target = "employeeJobRole", source = "employee.profile.jobRole")
    AssignmentResponse toResponse(AssignmentView view);

    AssignCommand toCommand(AssignmentRequest request);

    default String map(Code code) {
        return code.value();
    }
}
