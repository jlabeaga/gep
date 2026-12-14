package com.example.gep.domain.timesheet;

/**
 * Lifecycle of a weekly timesheet.
 *
 * <pre>
 *   DRAFT ──submit──▶ SUBMITTED ──approve──▶ APPROVED ──invoice──▶ INVOICED (final)
 *                        │  ▲                   │
 *                 reject │  │ submit     reject │
 *                        ▼  │                   │
 *                      REJECTED ◀───────────────┘
 * </pre>
 */
public enum TimesheetStatus {
    DRAFT,
    SUBMITTED,
    APPROVED,
    REJECTED,
    INVOICED;

    /** The employee can only change the hours while the timesheet is a draft or was rejected. */
    public boolean isEditable() {
        return this == DRAFT || this == REJECTED;
    }
}
