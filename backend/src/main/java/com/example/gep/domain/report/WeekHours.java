package com.example.gep.domain.report;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Hours of one week (its Monday), by what they were charged to. */
public record WeekHours(LocalDate weekStart, BigDecimal projectHours, BigDecimal activityHours,
        BigDecimal vacationHours) {

    public static WeekHours empty(LocalDate weekStart) {
        return new WeekHours(weekStart, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
