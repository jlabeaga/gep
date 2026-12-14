package com.example.gep.acceptance;

import com.example.gep.support.IntegrationTest;
import io.cucumber.spring.CucumberContextConfiguration;

/**
 * Tells cucumber-spring which Spring context the step definitions run in: the whole application on a
 * random port with a PostgreSQL container (the same context as the other integration tests).
 */
@CucumberContextConfiguration
@IntegrationTest
public class CucumberSpringConfiguration {
}
