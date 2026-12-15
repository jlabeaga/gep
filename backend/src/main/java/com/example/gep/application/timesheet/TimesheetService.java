package com.example.gep.application.timesheet;

import com.example.gep.domain.catalog.Activity;
import com.example.gep.domain.catalog.ActivityRepository;
import com.example.gep.domain.employee.Employee;
import com.example.gep.domain.employee.EmployeeRepository;
import com.example.gep.domain.project.Project;
import com.example.gep.domain.project.ProjectAssignment;
import com.example.gep.domain.project.ProjectAssignmentRepository;
import com.example.gep.domain.project.ProjectRepository;
import com.example.gep.domain.shared.BusinessRuleException;
import com.example.gep.domain.shared.ConcurrentModificationException;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageResult;
import com.example.gep.domain.shared.ResourceNotFoundException;
import com.example.gep.domain.timesheet.EntryType;
import com.example.gep.domain.timesheet.TimeEntry;
import com.example.gep.domain.timesheet.Timesheet;
import com.example.gep.domain.timesheet.TimesheetLine;
import com.example.gep.domain.timesheet.TimesheetRepository;
import com.example.gep.domain.timesheet.TimesheetSearch;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Timesheet use cases. Employees work on their own weeks ("mine": the employee comes from the
 * login, never from the request); managers review everybody's by id.
 */
@Service
@Transactional
public class TimesheetService {

    public static final String PROJECT_NOT_ASSIGNED = "TIMESHEET_PROJECT_NOT_ASSIGNED";

    private final TimesheetRepository timesheets;
    private final EmployeeRepository employees;
    private final ProjectRepository projects;
    private final ProjectAssignmentRepository assignments;
    private final ActivityRepository activities;

    public TimesheetService(TimesheetRepository timesheets, EmployeeRepository employees, ProjectRepository projects,
            ProjectAssignmentRepository assignments, ActivityRepository activities) {
        this.timesheets = timesheets;
        this.employees = employees;
        this.projects = projects;
        this.assignments = assignments;
        this.activities = activities;
    }

    public record EntryCommand(LocalDate date, BigDecimal hours) {
    }

    public record LineCommand(EntryType type, Long projectId, Long activityId, List<EntryCommand> entries) {

        /** Empty cells of the grid (no hours or 0) are not entries. */
        TimesheetLine toLine() {
            List<TimeEntry> timeEntries = entries.stream()
                    .filter(entry -> entry.hours() != null && entry.hours().signum() != 0)
                    .map(entry -> new TimeEntry(entry.date(), entry.hours()))
                    .toList();
            return new TimesheetLine(type, projectId, activityId, timeEntries, null, null);
        }
    }

    /** Read model of one timesheet: the names of everything its lines refer to. */
    public record TimesheetView(Timesheet timesheet, Employee employee, Map<Long, Project> projects,
            Map<Long, Activity> activities) {
    }

    /** Read model of the lists. */
    public record TimesheetSummary(Timesheet timesheet, Employee employee) {
    }

    // ---- The logged in employee's weeks -------------------------------------------------------

    /** The week of the logged in employee: the stored one, or an empty (unsaved) draft. */
    @Transactional(readOnly = true)
    public TimesheetView myWeek(Long userAccountId, LocalDate weekStart) {
        Employee employee = employeeOf(userAccountId);
        Timesheet timesheet = timesheets.findByEmployeeIdAndWeekStart(employee.getId(), weekStart)
                .orElseGet(() -> Timesheet.start(employee.getId(), weekStart));
        return view(timesheet, employee);
    }

    @Transactional(readOnly = true)
    public PageResult<TimesheetSummary> myTimesheets(Long userAccountId, PageQuery page) {
        Employee employee = employeeOf(userAccountId);
        return timesheets.search(new TimesheetSearch(null, employee.getId(), null, null), page)
                .map(timesheet -> new TimesheetSummary(timesheet, employee));
    }

    /** Saves the whole grid. The first save of a week creates its timesheet. */
    public TimesheetView saveMyWeek(Long userAccountId, LocalDate weekStart, List<LineCommand> lines,
            Long expectedVersion) {
        Employee employee = employeeOf(userAccountId);
        Timesheet timesheet = timesheets.findByEmployeeIdAndWeekStart(employee.getId(), weekStart)
                .map(existing -> checkVersion(existing, expectedVersion))
                .orElseGet(() -> Timesheet.start(employee.getId(), weekStart));
        List<TimesheetLine> newLines = lines.stream().map(LineCommand::toLine).toList();
        checkReferences(employee, newLines);
        timesheet.replaceLines(newLines);
        return view(timesheets.save(timesheet), employee);
    }

    public TimesheetView submitMyWeek(Long userAccountId, LocalDate weekStart, Long expectedVersion) {
        Employee employee = employeeOf(userAccountId);
        Timesheet timesheet = timesheets.findByEmployeeIdAndWeekStart(employee.getId(), weekStart)
                .orElseThrow(() -> new ResourceNotFoundException("Timesheet of week", weekStart));
        checkVersion(timesheet, expectedVersion);
        timesheet.submit();
        return view(timesheets.save(timesheet), employee);
    }

    /** Throws away a week that was never sent or came back rejected. */
    public void discardMyWeek(Long userAccountId, LocalDate weekStart) {
        Employee employee = employeeOf(userAccountId);
        Timesheet timesheet = timesheets.findByEmployeeIdAndWeekStart(employee.getId(), weekStart)
                .orElseThrow(() -> new ResourceNotFoundException("Timesheet of week", weekStart));
        timesheet.requireEditable();
        timesheets.deleteById(timesheet.getId());
    }

    // ---- Review by managers -------------------------------------------------------------------

    @Transactional(readOnly = true)
    public PageResult<TimesheetSummary> search(TimesheetSearch search, PageQuery page) {
        PageResult<Timesheet> result = timesheets.search(search, page);
        Map<Long, Employee> employeesById = byId(
                employees.findAllById(result.content().stream().map(Timesheet::getEmployeeId).distinct().toList()),
                Employee::getId);
        return result.map(timesheet -> new TimesheetSummary(timesheet, employeesById.get(timesheet.getEmployeeId())));
    }

    @Transactional(readOnly = true)
    public TimesheetView get(Long id) {
        Timesheet timesheet = find(id);
        return view(timesheet, findEmployee(timesheet.getEmployeeId()));
    }

    /** Approves and takes the snapshot of rates (project + the employee's job role) and cost. */
    public TimesheetView approve(Long id, Long expectedVersion) {
        Timesheet timesheet = checkVersion(find(id), expectedVersion);
        Employee employee = findEmployee(timesheet.getEmployeeId());
        Map<Long, Project> projectsById = projectsOf(List.of(timesheet));
        timesheet.approve(
                projectId -> projectsById.get(projectId).rateFor(employee.getProfile().jobRole()),
                employee.getProfile().hourlyCost());
        return view(timesheets.save(timesheet), employee);
    }

    public TimesheetView reject(Long id, String reason, Long expectedVersion) {
        Timesheet timesheet = checkVersion(find(id), expectedVersion);
        timesheet.reject(reason);
        return view(timesheets.save(timesheet), findEmployee(timesheet.getEmployeeId()));
    }

    public TimesheetView invoice(Long id, Long expectedVersion) {
        Timesheet timesheet = checkVersion(find(id), expectedVersion);
        timesheet.invoice();
        return view(timesheets.save(timesheet), findEmployee(timesheet.getEmployeeId()));
    }

    // ---- Helpers ------------------------------------------------------------------------------

    /**
     * Hours can only go to existing activities, and to projects that are open and that the employee
     * is assigned to on each of those days.
     */
    private void checkReferences(Employee employee, List<TimesheetLine> lines) {
        List<ProjectAssignment> employeeAssignments = assignments.findByEmployeeId(employee.getId());
        for (TimesheetLine line : lines) {
            if (line.type() == EntryType.ACTIVITY) {
                activities.findById(line.activityId())
                        .orElseThrow(() -> new ResourceNotFoundException("Activity", line.activityId()));
            }
            if (line.type() == EntryType.PROJECT) {
                Project project = projects.findById(line.projectId())
                        .orElseThrow(() -> new ResourceNotFoundException("Project", line.projectId()));
                for (TimeEntry entry : line.entries()) {
                    boolean assigned = employeeAssignments.stream()
                            .anyMatch(assignment -> assignment.getProjectId().equals(project.getId())
                                    && assignment.coversDate(entry.date()));
                    if (!assigned || !project.isOpenOn(entry.date())) {
                        throw new BusinessRuleException(PROJECT_NOT_ASSIGNED, "Hours on " + entry.date() + " in project "
                                + project.getCode().value() + ", which the employee is not assigned to on that day");
                    }
                }
            }
        }
    }

    private TimesheetView view(Timesheet timesheet, Employee employee) {
        boolean hasActivities = timesheet.getLines().stream().anyMatch(line -> line.type() == EntryType.ACTIVITY);
        Map<Long, Activity> activitiesById = hasActivities ? byId(activities.findAll(), Activity::getId) : Map.of();
        return new TimesheetView(timesheet, employee, projectsOf(List.of(timesheet)), activitiesById);
    }

    private Map<Long, Project> projectsOf(List<Timesheet> list) {
        List<Long> ids = list.stream()
                .flatMap(timesheet -> timesheet.getLines().stream())
                .map(TimesheetLine::projectId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        return ids.isEmpty() ? Map.of() : byId(projects.findAllById(ids), Project::getId);
    }

    private static <T> Map<Long, T> byId(List<T> items, Function<T, Long> id) {
        return items.stream().collect(Collectors.toMap(id, Function.identity()));
    }

    private static Timesheet checkVersion(Timesheet timesheet, Long expectedVersion) {
        ConcurrentModificationException.check("Timesheet", timesheet.getId(), timesheet.getVersion(), expectedVersion);
        return timesheet;
    }

    private Employee employeeOf(Long userAccountId) {
        return employees.findByUserAccountId(userAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee of user", userAccountId));
    }

    private Employee findEmployee(Long id) {
        return employees.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    private Timesheet find(Long id) {
        return timesheets.findById(id).orElseThrow(() -> new ResourceNotFoundException("Timesheet", id));
    }
}
