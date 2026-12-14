package com.example.gep.infrastructure.persistence.project;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface ProjectAssignmentJpaRepository extends JpaRepository<ProjectAssignmentEntity, Long> {

    List<ProjectAssignmentEntity> findByProjectIdOrderByStartDateAscIdAsc(Long projectId);

    List<ProjectAssignmentEntity> findByEmployeeIdOrderByStartDateAscIdAsc(Long employeeId);
}
