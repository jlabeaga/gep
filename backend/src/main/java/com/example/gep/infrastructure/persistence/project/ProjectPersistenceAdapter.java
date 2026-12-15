package com.example.gep.infrastructure.persistence.project;

import com.example.gep.domain.project.Project;
import com.example.gep.domain.project.ProjectRepository;
import com.example.gep.domain.project.ProjectSearch;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageResult;
import com.example.gep.infrastructure.persistence.TextSearch;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
class ProjectPersistenceAdapter implements ProjectRepository {

    private static final Map<String, String> SORT_PROPERTIES = Map.of(
            "code", "code", "name", "name", "startDate", "startDate", "endDate", "endDate");

    private final ProjectJpaRepository repository;
    private final ProjectEntityMapper mapper;

    ProjectPersistenceAdapter(ProjectJpaRepository repository, ProjectEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public PageResult<Project> search(ProjectSearch search, PageQuery page) {
        Specification<ProjectEntity> where = Specification.allOf(Stream.of(
                        TextSearch.<ProjectEntity>containsAllWords(search.text(), "code", "name"),
                        clientIs(search.clientId()),
                        openOn(search.openOn()))
                .filter(Objects::nonNull)
                .toList());
        Page<ProjectEntity> result = repository.findAll(where, PageRequest.of(page.page(), page.size(), sort(page)));
        return new PageResult<>(result.map(mapper::toDomain).getContent(), page.page(), page.size(),
                result.getTotalElements());
    }

    @Override
    public Optional<Project> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Project> findAllById(Collection<Long> ids) {
        return repository.findAllById(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Project> findByCode(Code code) {
        return repository.findByCode(code.value()).map(mapper::toDomain);
    }

    @Override
    public Project save(Project project) {
        return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(project)));
    }

    private static Specification<ProjectEntity> clientIs(Long clientId) {
        return clientId == null ? null : (root, query, cb) -> cb.equal(root.get("clientId"), clientId);
    }

    /** start <= date and (end is null or end >= date). */
    private static Specification<ProjectEntity> openOn(LocalDate date) {
        return date == null ? null : (root, query, cb) -> cb.and(
                cb.lessThanOrEqualTo(root.get("startDate"), date),
                cb.or(cb.isNull(root.get("endDate")), cb.greaterThanOrEqualTo(root.get("endDate"), date)));
    }

    private static Sort sort(PageQuery page) {
        String key = page.sort() == null ? "code" : page.sort();
        String property = SORT_PROPERTIES.get(key);
        if (property == null) {
            throw new IllegalArgumentException("Unsupported sort property: " + key);
        }
        Sort.Direction direction = page.direction() == PageQuery.SortDirection.DESC
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direction, property).and(Sort.by("id"));
    }
}
