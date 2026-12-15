package com.example.gep.domain.employee;

import com.example.gep.domain.shared.Email;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageResult;
import java.util.Optional;

/** Output port for {@link Employee}. */
public interface EmployeeRepository {

    /** Sort properties accepted by {@link #search}: name, email, jobRole, hireDate, hourlyCost. */
    PageResult<Employee> search(EmployeeSearch search, PageQuery page);

    Optional<Employee> findById(Long id);

    Optional<Employee> findByUserAccountId(Long userAccountId);

    Optional<Employee> findByEmail(Email email);

    Optional<Employee> findByNationalId(NationalId nationalId);

    Employee save(Employee employee);
}
