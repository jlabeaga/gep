package com.example.gep.infrastructure.persistence.timesheet;

import com.example.gep.domain.timesheet.EntryType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * A line of a timesheet. An entity (not an embeddable) only because it owns a collection of its
 * own (the entries); it has no repository and is always saved through its timesheet.
 */
@Entity
@Table(name = "timesheet_line")
public class TimesheetLineEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntryType type;

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "activity_id")
    private Long activityId;

    @ElementCollection
    @CollectionTable(name = "timesheet_entry", joinColumns = @JoinColumn(name = "line_id"))
    @OrderBy("date")
    private List<TimeEntryEmbeddable> entries = new ArrayList<>();

    @Column(name = "hourly_rate")
    private BigDecimal hourlyRate;

    @Column(name = "hourly_cost")
    private BigDecimal hourlyCost;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EntryType getType() {
        return type;
    }

    public void setType(EntryType type) {
        this.type = type;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public List<TimeEntryEmbeddable> getEntries() {
        return entries;
    }

    public void setEntries(List<TimeEntryEmbeddable> entries) {
        this.entries = entries;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getHourlyCost() {
        return hourlyCost;
    }

    public void setHourlyCost(BigDecimal hourlyCost) {
        this.hourlyCost = hourlyCost;
    }
}
