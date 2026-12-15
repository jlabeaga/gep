package com.example.gep.acceptance.steps;

import io.cucumber.java.After;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Scenarios share one database, so the data they create must not leak into the next ones.
 * By convention test data uses codes starting with TEST and client names starting with "Test ".
 */
public class CatalogSteps {

    private final JdbcTemplate jdbc;

    public CatalogSteps(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @After("@catalogData")
    public void deleteTestData() {
        jdbc.update("delete from client where name like 'Test %'");
        for (String table : new String[] {"department", "sector", "activity"}) {
            jdbc.update("delete from " + table + " where code like 'TEST%'");
        }
    }
}
