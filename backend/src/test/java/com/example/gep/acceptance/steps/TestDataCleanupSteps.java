package com.example.gep.acceptance.steps;

import io.cucumber.java.After;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Scenarios share one database, so the data they create must not leak into the next ones.
 * Features tagged {@code @testData} follow a naming convention for what they create, and this hook
 * deletes it after each scenario (children first, because of the foreign keys):
 * <ul>
 *   <li>timesheets of weeks from 2030 on (the scenarios use future weeks, never the sample data)</li>
 *   <li>projects whose code starts with {@code TEST} (with their rates and assignments)</li>
 *   <li>assignments of test employees</li>
 *   <li>employees with an email starting with {@code test.}</li>
 *   <li>clients whose name starts with {@code Test }</li>
 *   <li>catalog entries whose code starts with {@code TEST}</li>
 * </ul>
 */
public class TestDataCleanupSteps {

    private final JdbcTemplate jdbc;

    public TestDataCleanupSteps(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @After("@testData")
    public void deleteTestData() {
        jdbc.update("delete from timesheet where week_start >= date '2030-01-01'"); // lines: on delete cascade
        jdbc.update("""
                delete from project_assignment
                where project_id in (select id from project where code like 'TEST%')
                   or employee_id in (select id from employee where email like 'test.%')
                """);
        jdbc.update("delete from project where code like 'TEST%'"); // rates: on delete cascade
        jdbc.update("delete from employee where email like 'test.%'");
        jdbc.update("delete from client where name like 'Test %'");
        for (String table : new String[] {"department", "sector", "activity"}) {
            jdbc.update("delete from " + table + " where code like 'TEST%'");
        }
    }
}
