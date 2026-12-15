package com.example.gep.application.project;

import com.example.gep.domain.client.Client;
import com.example.gep.domain.client.ClientRepository;
import com.example.gep.domain.employee.JobRole;
import com.example.gep.domain.project.Project;
import com.example.gep.domain.project.ProjectRate;
import com.example.gep.domain.project.ProjectRepository;
import com.example.gep.domain.project.ProjectSearch;
import com.example.gep.domain.shared.Code;
import com.example.gep.domain.shared.ConcurrentModificationException;
import com.example.gep.domain.shared.DuplicateResourceException;
import com.example.gep.domain.shared.PageQuery;
import com.example.gep.domain.shared.PageResult;
import com.example.gep.domain.shared.ResourceNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Project use cases. Reads return {@link ProjectView}: the project plus its client name. */
@Service
@Transactional
public class ProjectService {

    public static final String CODE_DUPLICATED = "PROJECT_CODE_DUPLICATED";

    private final ProjectRepository projects;
    private final ClientRepository clients;

    public ProjectService(ProjectRepository projects, ClientRepository clients) {
        this.projects = projects;
        this.clients = clients;
    }

    public record RateCommand(JobRole jobRole, BigDecimal hourlyRate) {
    }

    public record ProjectCommand(String code, String name, Long clientId, LocalDate startDate, LocalDate endDate,
            List<RateCommand> rates) {

        List<ProjectRate> toRates() {
            return rates == null ? List.of()
                    : rates.stream().map(rate -> new ProjectRate(rate.jobRole(), rate.hourlyRate())).toList();
        }
    }

    public record ProjectView(Project project, String clientName) {
    }

    @Transactional(readOnly = true)
    public PageResult<ProjectView> search(ProjectSearch search, PageQuery page) {
        Map<Long, String> clientNames = clients.findAll().stream()
                .collect(Collectors.toMap(Client::getId, Client::getName));
        return projects.search(search, page)
                .map(project -> new ProjectView(project, clientNames.get(project.getClientId())));
    }

    @Transactional(readOnly = true)
    public ProjectView get(Long id) {
        return view(find(id));
    }

    public ProjectView create(ProjectCommand command) {
        Code code = Code.of(command.code());
        validate(code, command.clientId(), null);
        Project project = Project.create(code, command.name(), command.clientId(), command.startDate(),
                command.endDate(), command.toRates());
        return view(projects.save(project));
    }

    public ProjectView update(Long id, ProjectCommand command, Long expectedVersion) {
        Project project = find(id);
        ConcurrentModificationException.check("Project", id, project.getVersion(), expectedVersion);
        Code code = Code.of(command.code());
        validate(code, command.clientId(), id);
        project.update(code, command.name(), command.clientId(), command.startDate(), command.endDate(),
                command.toRates());
        return view(projects.save(project));
    }

    private Project find(Long id) {
        return projects.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project", id));
    }

    private ProjectView view(Project project) {
        return new ProjectView(project, findClient(project.getClientId()).getName());
    }

    private Client findClient(Long clientId) {
        return clients.findById(clientId).orElseThrow(() -> new ResourceNotFoundException("Client", clientId));
    }

    private void validate(Code code, Long clientId, Long ownId) {
        findClient(clientId);
        projects.findByCode(code)
                .filter(existing -> !existing.getId().equals(ownId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(CODE_DUPLICATED, "Project code " + code + " is already used");
                });
    }
}
