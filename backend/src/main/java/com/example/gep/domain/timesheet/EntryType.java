package com.example.gep.domain.timesheet;

/** What the hours of a timesheet line are charged to. */
public enum EntryType {
    /** Work on a project the employee is assigned to: billable to the client. */
    PROJECT,
    /** Internal activity (training, pre-sales...) from the activities catalog. */
    ACTIVITY,
    /** Holidays. There is no allowance to check. */
    VACATION
}
