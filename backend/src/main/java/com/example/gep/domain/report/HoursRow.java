package com.example.gep.domain.report;

import java.math.BigDecimal;

/**
 * One group of the hours report. Project and client groups only have project hours; department
 * groups split all the hours by what they were charged to.
 */
public record HoursRow(
        Long id,
        String code,
        String name,
        BigDecimal projectHours,
        BigDecimal activityHours,
        BigDecimal vacationHours) {

    public BigDecimal totalHours() {
        return projectHours.add(activityHours).add(vacationHours);
    }
}
