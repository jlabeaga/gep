package com.example.gep.domain.report;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Profitability of a project in a period, computed from the snapshot of the approved timesheets.
 *
 * @param billable hours × rate of approved and invoiced weeks
 * @param invoiced the part of {@code billable} already invoiced
 * @param cost     hours × hourly cost of the employees
 */
public record ProfitabilityRow(
        Long projectId,
        String code,
        String name,
        String clientName,
        BigDecimal hours,
        BigDecimal billable,
        BigDecimal invoiced,
        BigDecimal cost) {

    public BigDecimal profit() {
        return billable.subtract(cost);
    }

    /** Profit as a fraction of the billable amount (0.25 = 25 %); null when nothing is billable. */
    public BigDecimal margin() {
        return billable.signum() == 0 ? null : profit().divide(billable, 4, RoundingMode.HALF_UP);
    }
}
