package com.example.gep.domain.timesheet;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Hours of one line on one day: more than 0, at most {@value #MAX_HOURS_PER_DAY} and in steps of
 * half an hour. Days without hours have no entry.
 */
public record TimeEntry(LocalDate date, BigDecimal hours) {

    public static final int MAX_HOURS_PER_DAY = 12;
    static final BigDecimal MAX_HOURS = BigDecimal.valueOf(MAX_HOURS_PER_DAY);
    private static final BigDecimal HALF_HOUR = new BigDecimal("0.5");

    public TimeEntry {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(hours, "hours");
        if (hours.signum() <= 0 || hours.compareTo(MAX_HOURS) > 0) {
            throw new IllegalArgumentException("Hours must be more than 0 and at most " + MAX_HOURS_PER_DAY);
        }
        if (hours.remainder(HALF_HOUR).signum() != 0) {
            throw new IllegalArgumentException("Hours must be multiples of 0.5");
        }
        hours = hours.setScale(1, RoundingMode.UNNECESSARY);
    }
}
