package com.example.gep.infrastructure.persistence.timesheet;

import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageResult;
import com.example.gep.domain.timesheet.Timesheet;
import com.example.gep.domain.timesheet.TimesheetRepository;
import com.example.gep.domain.timesheet.TimesheetSearch;
import com.example.gep.domain.timesheet.TimesheetStatus;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
class TimesheetPersistenceAdapter implements TimesheetRepository {

    /** Most recent weeks first; the id breaks ties so pages are stable. */
    private static final Sort ORDER = Sort.by(Sort.Direction.DESC, "weekStart").and(Sort.by("id"));

    private final TimesheetJpaRepository repository;
    private final TimesheetEntityMapper mapper;

    TimesheetPersistenceAdapter(TimesheetJpaRepository repository, TimesheetEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public PageResult<Timesheet> search(TimesheetSearch search, PageQuery page) {
        Specification<TimesheetEntity> where = Specification.allOf(Stream.of(
                        statusIs(search.status()),
                        employeeIs(search.employeeId()),
                        weekFrom(search.from()),
                        weekTo(search.to()))
                .filter(Objects::nonNull)
                .toList());
        Page<TimesheetEntity> result = repository.findAll(where, PageRequest.of(page.page(), page.size(), ORDER));
        return new PageResult<>(result.map(mapper::toDomain).getContent(), page.page(), page.size(),
                result.getTotalElements());
    }

    @Override
    public Optional<Timesheet> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Timesheet> findByEmployeeIdAndWeekStart(Long employeeId, LocalDate weekStart) {
        return repository.findByEmployeeIdAndWeekStart(employeeId, weekStart).map(mapper::toDomain);
    }

    @Override
    public Timesheet save(Timesheet timesheet) {
        return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(timesheet)));
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    private static Specification<TimesheetEntity> statusIs(TimesheetStatus status) {
        return status == null ? null : (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private static Specification<TimesheetEntity> employeeIs(Long employeeId) {
        return employeeId == null ? null : (root, query, cb) -> cb.equal(root.get("employeeId"), employeeId);
    }

    private static Specification<TimesheetEntity> weekFrom(LocalDate from) {
        return from == null ? null : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("weekStart"), from);
    }

    private static Specification<TimesheetEntity> weekTo(LocalDate to) {
        return to == null ? null : (root, query, cb) -> cb.lessThanOrEqualTo(root.get("weekStart"), to);
    }
}
