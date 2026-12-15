package com.example.gep.infrastructure.persistence.project;

import com.example.gep.domain.project.ProjectAssignment;
import com.example.gep.domain.project.ProjectAssignmentRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class ProjectAssignmentPersistenceAdapter implements ProjectAssignmentRepository {

    private final ProjectAssignmentJpaRepository repository;
    private final ProjectEntityMapper mapper;

    ProjectAssignmentPersistenceAdapter(ProjectAssignmentJpaRepository repository, ProjectEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<ProjectAssignment> findByProjectId(Long projectId) {
        return repository.findByProjectIdOrderByStartDateAscIdAsc(projectId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<ProjectAssignment> findByEmployeeId(Long employeeId) {
        return repository.findByEmployeeIdOrderByStartDateAscIdAsc(employeeId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<ProjectAssignment> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public ProjectAssignment save(ProjectAssignment assignment) {
        return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(assignment)));
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
        repository.flush();
    }
}
