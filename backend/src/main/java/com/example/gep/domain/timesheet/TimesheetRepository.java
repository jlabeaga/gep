package com.example.gep.domain.timesheet;

import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageResult;
import java.time.LocalDate;
import java.util.Optional;

/** Output port: how the application stores and finds timesheets. */
public interface TimesheetRepository {

    /** Most recent weeks first. */
    PageResult<Timesheet> search(TimesheetSearch search, PageQuery page);

    Optional<Timesheet> findById(Long id);

    Optional<Timesheet> findByEmployeeIdAndWeekStart(Long employeeId, LocalDate weekStart);

    Timesheet save(Timesheet timesheet);

    void deleteById(Long id);
}
