package com.example.gep.domain.project;

import java.util.List;
import java.util.Optional;

/** Output port for {@link ProjectAssignment}. */
public interface ProjectAssignmentRepository {

    /** Assignments of a project, ordered by start date. */
    List<ProjectAssignment> findByProjectId(Long projectId);

    /** Assignments of an employee to any project, ordered by start date. */
    List<ProjectAssignment> findByEmployeeId(Long employeeId);

    Optional<ProjectAssignment> findById(Long id);

    ProjectAssignment save(ProjectAssignment assignment);

    void deleteById(Long id);
}
