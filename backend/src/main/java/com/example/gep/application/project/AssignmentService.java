package com.example.gep.application.project;

import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.EmployeeRepository;
import com.example.gep.domain.project.Project;
import com.example.gep.domain.project.ProjectAssignment;
import com.example.gep.domain.project.ProjectAssignmentRepository;
import com.example.gep.domain.project.ProjectRepository;
import com.example.gep.domain.shared.BusinessRuleException;
import com.example.gep.domain.shared.ResourceNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Assigning employees to projects. The rules span three aggregates, so they live in the use case. */
@Service
@Transactional
public class AssignmentService {

    public static final String EMPLOYEE_INACTIVE = "EMPLOYEE_INACTIVE";
    public static final String OUTSIDE_PROJECT_PERIOD = "ASSIGNMENT_OUTSIDE_PROJECT_PERIOD";
    public static final String OVERLAPPING = "ASSIGNMENT_OVERLAPS";

    private final ProjectAssignmentRepository assignments;
    private final ProjectRepository projects;
    private final EmployeeRepository employees;

    public AssignmentService(ProjectAssignmentRepository assignments, ProjectRepository projects,
            EmployeeRepository employees) {
        this.assignments = assignments;
        this.projects = projects;
        this.employees = employees;
    }

    public record AssignCommand(Long employeeId, LocalDate startDate, LocalDate endDate) {
    }

    /** Read model: assignment + employee and project data, for lists. */
    public record AssignmentView(ProjectAssignment assignment, Employee employee, Project project) {
    }

    @Transactional(readOnly = true)
    public List<AssignmentView> ofProject(Long projectId) {
        Project project = findProject(projectId);
        List<ProjectAssignment> list = assignments.findByProjectId(projectId);
        Map<Long, Employee> employeesById = employees.findAllById(
                        list.stream().map(ProjectAssignment::getEmployeeId).distinct().toList())
                .stream().collect(Collectors.toMap(Employee::getId, Function.identity()));
        return list.stream()
                .map(assignment -> new AssignmentView(assignment, employeesById.get(assignment.getEmployeeId()), project))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AssignmentView> ofEmployee(Long employeeId) {
        Employee employee = findEmployee(employeeId);
        List<ProjectAssignment> list = assignments.findByEmployeeId(employeeId);
        Map<Long, Project> projectsById = projects.findAllById(
                        list.stream().map(ProjectAssignment::getProjectId).distinct().toList())
                .stream().collect(Collectors.toMap(Project::getId, Function.identity()));
        return list.stream()
                .map(assignment -> new AssignmentView(assignment, employee, projectsById.get(assignment.getProjectId())))
                .toList();
    }

    /** Assignments of the employee linked to a login (used to build that user's timesheet). */
    @Transactional(readOnly = true)
    public List<AssignmentView> ofUser(Long userAccountId) {
        return employees.findByUserAccountId(userAccountId)
                .map(employee -> ofEmployee(employee.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Employee of user", userAccountId));
    }

    public AssignmentView assign(Long projectId, AssignCommand command) {
        Project project = findProject(projectId);
        Employee employee = findEmployee(command.employeeId());
        if (!employee.isActive()) {
            throw new BusinessRuleException(EMPLOYEE_INACTIVE, "Inactive employees cannot be assigned to projects");
        }
        if (!project.covers(command.startDate(), command.endDate())) {
            throw new BusinessRuleException(OUTSIDE_PROJECT_PERIOD, "The assignment is outside the project period");
        }
        boolean overlaps = assignments.findByProjectId(projectId).stream()
                .filter(existing -> existing.getEmployeeId().equals(employee.getId()))
                .anyMatch(existing -> existing.overlaps(command.startDate(), command.endDate()));
        if (overlaps) {
            throw new BusinessRuleException(OVERLAPPING,
                    "The employee is already assigned to the project in that period");
        }
        ProjectAssignment saved = assignments.save(
                ProjectAssignment.create(projectId, employee.getId(), command.startDate(), command.endDate()));
        return new AssignmentView(saved, employee, project);
    }

    public void unassign(Long projectId, Long assignmentId) {
        assignments.findById(assignmentId)
                .filter(assignment -> assignment.getProjectId().equals(projectId))
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", assignmentId));
        assignments.deleteById(assignmentId);
    }

    private Project findProject(Long id) {
        return projects.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project", id));
    }

    private Employee findEmployee(Long id) {
        return employees.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }
}
