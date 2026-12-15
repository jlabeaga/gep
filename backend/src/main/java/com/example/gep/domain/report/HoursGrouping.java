package com.example.gep.domain.report;

/** How the hours report adds up the hours. */
public enum HoursGrouping {
    /** Project hours per project. */
    PROJECT,
    /** Project hours per client of the project. */
    CLIENT,
    /** All hours (projects, activities, vacation) per department of the employee. */
    DEPARTMENT
}
