package com.example.gep.infrastructure.persistence.timesheet;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.time.LocalDate;

/** A row of timesheet_entry: the hours of a line on one day. */
@Embeddable
public class TimeEntryEmbeddable {

    @Column(name = "work_date", nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private BigDecimal hours;

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getHours() {
        return hours;
    }

    public void setHours(BigDecimal hours) {
        this.hours = hours;
    }
}
