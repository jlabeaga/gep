package com.example.gep.infrastructure.persistence.timesheet;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface TimesheetJpaRepository extends JpaRepository<TimesheetEntity, Long>,
        JpaSpecificationExecutor<TimesheetEntity> {

    Optional<TimesheetEntity> findByEmployeeIdAndWeekStart(Long employeeId, LocalDate weekStart);
}
