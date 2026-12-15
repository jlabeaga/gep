package com.example.gep.application.employee;

import com.example.gep.domain.catalog.Department;
import com.example.gep.domain.catalog.DepartmentRepository;
import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.Employee.EmployeeProfile;
import com.example.gep.domain.employee.EmployeeRepository;
import com.example.gep.domain.employee.EmployeeSearch;
import com.example.gep.domain.employee.JobRole;
import com.example.gep.domain.employee.NationalId;
import com.example.gep.domain.shared.ConcurrentModificationException;
import com.example.gep.domain.shared.DuplicateResourceException;
import com.example.gep.domain.shared.Email;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageResult;
import com.example.gep.domain.shared.ResourceNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Employee use cases. Reads return {@link EmployeeView}: the employee plus its department name. */
@Service
@Transactional
public class EmployeeService {

    public static final String EMAIL_DUPLICATED = "EMPLOYEE_EMAIL_DUPLICATED";
    public static final String NATIONAL_ID_DUPLICATED = "EMPLOYEE_NATIONAL_ID_DUPLICATED";

    private final EmployeeRepository employees;
    private final DepartmentRepository departments;

    public EmployeeService(EmployeeRepository employees, DepartmentRepository departments) {
        this.employees = employees;
        this.departments = departments;
    }

    /** Input to hire or update an employee, with raw values still to be validated by the domain. */
    public record EmployeeCommand(
            String firstName,
            String lastName,
            String nationalId,
            String email,
            JobRole jobRole,
            Long departmentId,
            BigDecimal hourlyCost,
            LocalDate hireDate) {

        EmployeeProfile toProfile() {
            return new EmployeeProfile(firstName, lastName, NationalId.of(nationalId), Email.of(email), jobRole,
                    departmentId, hourlyCost, hireDate);
        }
    }

    /** Read model: employee + department name. */
    public record EmployeeView(Employee employee, String departmentName) {
    }

    @Transactional(readOnly = true)
    public PageResult<EmployeeView> search(EmployeeSearch search, PageQuery page) {
        Map<Long, String> departmentNames = departments.findAll().stream()
                .collect(Collectors.toMap(Department::getId, Department::getName));
        return employees.search(search, page)
                .map(employee -> new EmployeeView(employee, departmentNames.get(employee.getProfile().departmentId())));
    }

    @Transactional(readOnly = true)
    public EmployeeView get(Long id) {
        return view(find(id));
    }

    /** The employee record of the logged in user. */
    @Transactional(readOnly = true)
    public EmployeeView current(Long userAccountId) {
        return employees.findByUserAccountId(userAccountId)
                .map(this::view)
                .orElseThrow(() -> new ResourceNotFoundException("Employee of user", userAccountId));
    }

    /**
     * Whether no other employee uses the email. Backs the asynchronous validator of the form;
     * {@link #hire} and {@link #update} check it again, as the answer may be outdated by then.
     */
    @Transactional(readOnly = true)
    public boolean isEmailAvailable(String email, Long excludedEmployeeId) {
        return employees.findByEmail(Email.of(email))
                .map(existing -> existing.getId().equals(excludedEmployeeId))
                .orElse(true);
    }

    public EmployeeView hire(EmployeeCommand command) {
        EmployeeProfile profile = command.toProfile();
        validateReferences(profile, null);
        return view(employees.save(Employee.hire(profile)));
    }

    public EmployeeView update(Long id, EmployeeCommand command, Long expectedVersion) {
        Employee employee = find(id);
        ConcurrentModificationException.check("Employee", id, employee.getVersion(), expectedVersion);
        EmployeeProfile profile = command.toProfile();
        validateReferences(profile, id);
        employee.update(profile);
        return view(employees.save(employee));
    }

    public EmployeeView deactivate(Long id) {
        Employee employee = find(id);
        employee.deactivate();
        return view(employees.save(employee));
    }

    public EmployeeView activate(Long id) {
        Employee employee = find(id);
        employee.activate();
        return view(employees.save(employee));
    }

    private Employee find(Long id) {
        return employees.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    private EmployeeView view(Employee employee) {
        return new EmployeeView(employee, findDepartment(employee.getProfile().departmentId()).getName());
    }

    private Department findDepartment(Long departmentId) {
        return departments.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", departmentId));
    }

    /** The department must exist; email and national id must not belong to another employee. */
    private void validateReferences(EmployeeProfile profile, Long ownId) {
        findDepartment(profile.departmentId());
        employees.findByEmail(profile.email())
                .filter(existing -> !existing.getId().equals(ownId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(EMAIL_DUPLICATED, "Email " + profile.email() + " is already used");
                });
        employees.findByNationalId(profile.nationalId())
                .filter(existing -> !existing.getId().equals(ownId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(NATIONAL_ID_DUPLICATED,
                            "National id " + profile.nationalId() + " is already used");
                });
    }
}
