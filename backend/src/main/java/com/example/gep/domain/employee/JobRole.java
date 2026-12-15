package com.example.gep.domain.employee;

/**
 * Professional role of an employee. Projects define an hourly billing rate per job role, so it
 * decides how much the client is charged for each hour.
 */
public enum JobRole {
    DEV_JUNIOR,
    DEV_SENIOR,
    QA_JUNIOR,
    QA_SENIOR,
    ANALYST,
    SCRUM_MASTER,
    TEAM_LEADER,
    PM
}
