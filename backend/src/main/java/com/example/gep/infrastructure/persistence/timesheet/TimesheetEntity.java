package com.example.gep.infrastructure.persistence.timesheet;

import com.example.gep.domain.timesheet.TimesheetStatus;
import com.example.gep.infrastructure.persistence.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "timesheet")
public class TimesheetEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TimesheetStatus status;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    /**
     * Unidirectional one-to-many: the line table holds the foreign key, the lines don't know their
     * timesheet. Saving a timesheet built from the domain replaces all its lines: the new ones are
     * inserted (in list order, so {@code order by id} keeps it) and orphanRemoval deletes the old.
     * Changing the lines also increments the timesheet's version.
     *
     * <p>LAZY + {@code default_batch_fetch_size} (application.yml): a page of timesheets loads all
     * their lines in one query instead of one query per timesheet (the "N+1" problem).
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "timesheet_id", nullable = false)
    @OrderBy("id")
    private List<TimesheetLineEntity> lines = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getWeekStart() {
        return weekStart;
    }

    public void setWeekStart(LocalDate weekStart) {
        this.weekStart = weekStart;
    }

    public TimesheetStatus getStatus() {
        return status;
    }

    public void setStatus(TimesheetStatus status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public List<TimesheetLineEntity> getLines() {
        return lines;
    }

    public void setLines(List<TimesheetLineEntity> lines) {
        this.lines = lines;
    }
}
