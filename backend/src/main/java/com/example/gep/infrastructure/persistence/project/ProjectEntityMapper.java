package com.example.gep.infrastructure.persistence.project;

import com.example.gep.domain.project.Project;
import com.example.gep.domain.project.ProjectAssignment;
import com.example.gep.domain.project.ProjectRate;
import com.example.gep.infrastructure.persistence.PersistenceValueMappers;
import org.mapstruct.Mapper;

/** MapStruct maps the rate lists element by element with the two rate methods. */
@Mapper
interface ProjectEntityMapper extends PersistenceValueMappers {

    Project toDomain(ProjectEntity entity);

    ProjectEntity toEntity(Project project);

    ProjectRate toDomain(ProjectRateEmbeddable rate);

    ProjectRateEmbeddable toEmbeddable(ProjectRate rate);

    ProjectAssignment toDomain(ProjectAssignmentEntity entity);

    ProjectAssignmentEntity toEntity(ProjectAssignment assignment);
}
