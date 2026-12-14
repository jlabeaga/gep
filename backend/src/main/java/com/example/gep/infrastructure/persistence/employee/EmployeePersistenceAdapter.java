package com.example.gep.infrastructure.persistence.employee;

import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.EmployeeRepository;
import com.example.gep.domain.employee.EmployeeSearch;
import com.example.gep.domain.employee.NationalId;
import com.example.gep.domain.shared.Email;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageResult;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
class EmployeePersistenceAdapter implements EmployeeRepository {

    /** API sort keys → entity properties. Unknown keys are rejected instead of reaching the query. */
    private static final Map<String, List<String>> SORT_PROPERTIES = Map.of(
            "name", List.of("lastName", "firstName"),
            "email", List.of("email"),
            "jobRole", List.of("jobRole"),
            "hireDate", List.of("hireDate"),
            "hourlyCost", List.of("hourlyCost"));

    private final EmployeeJpaRepository repository;
    private final EmployeeEntityMapper mapper;

    EmployeePersistenceAdapter(EmployeeJpaRepository repository, EmployeeEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public PageResult<Employee> search(EmployeeSearch search, PageQuery page) {
        Page<EmployeeEntity> result = repository.findAll(EmployeeSpecifications.matching(search),
                PageRequest.of(page.page(), page.size(), sort(page)));
        return new PageResult<>(result.map(mapper::toDomain).getContent(), page.page(), page.size(),
                result.getTotalElements());
    }

    @Override
    public Optional<Employee> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Employee> findAllById(Collection<Long> ids) {
        return repository.findAllById(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Employee> findByUserAccountId(Long userAccountId) {
        return repository.findByUserAccountId(userAccountId).map(mapper::toDomain);
    }

    @Override
    public Optional<Employee> findByEmail(Email email) {
        return repository.findByEmail(email.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<Employee> findByNationalId(NationalId nationalId) {
        return repository.findByNationalId(nationalId.value()).map(mapper::toDomain);
    }

    @Override
    public Employee save(Employee employee) {
        return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(employee)));
    }

    private static Sort sort(PageQuery page) {
        String key = page.sort() == null ? "name" : page.sort();
        List<String> properties = SORT_PROPERTIES.get(key);
        if (properties == null) {
            throw new IllegalArgumentException("Unsupported sort property: " + key);
        }
        Sort.Direction direction = page.direction() == PageQuery.SortDirection.DESC
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        // The id as last criterion makes the order stable: no row repeats or disappears between pages
        return Sort.by(direction, properties.toArray(String[]::new)).and(Sort.by("id"));
    }
}
