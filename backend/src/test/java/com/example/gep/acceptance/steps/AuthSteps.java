package com.example.gep.acceptance.steps;

import com.example.gep.acceptance.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Steps about authentication. Every demo user has the password "password". */
public class AuthSteps {

    public static final String DEMO_PASSWORD = "password";
    private static final String DEMO_PASSWORD_HASH =
            "{bcrypt}$2a$10$t22K1Jx4XC6KTDF7w/FK2OC4z.qqAU74cItbJWUORPCKV86e7N5dm";

    private final RestTestClient client;
    private final ScenarioContext context;
    private final JdbcTemplate jdbc;

    public AuthSteps(RestTestClient client, ScenarioContext context, JdbcTemplate jdbc) {
        this.client = client;
        this.context = context;
        this.jdbc = jdbc;
    }

    @Given("I am logged in as {string}")
    public void iAmLoggedInAs(String email) {
        iLogInAs(email, DEMO_PASSWORD);
        if (context.lastStatus() != 200) {
            throw new IllegalStateException("Login failed for " + email + ": " + context.lastBody());
        }
    }

    @Given("I am not logged in")
    public void iAmNotLoggedIn() {
        context.token(null);
    }

    @When("I log in as {string} with password {string}")
    public void iLogInAs(String email, String password) {
        EntityExchangeResult<String> result = client.post().uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"email": "%s", "password": "%s"}
                        """.formatted(email, password))
                .exchange()
                .returnResult(String.class);
        context.lastResponse(result.getStatus().value(), result.getResponseBody());
        context.token(result.getStatus().is2xxSuccessful() ? (String) context.read("$.accessToken") : null);
    }

    @When("I change my password from {string} to {string}")
    public void iChangeMyPassword(String current, String newPassword) {
        EntityExchangeResult<String> result = client.put().uri("/api/auth/password")
                .headers(headers -> headers.setBearerAuth(context.token()))
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"currentPassword": "%s", "newPassword": "%s"}
                        """.formatted(current, newPassword))
                .exchange()
                .returnResult(String.class);
        context.lastResponse(result.getStatus().value(), result.getResponseBody());
    }

    /**
     * Scenarios tagged {@code @changesPasswords} modify demo users. The database is shared by all
     * tests, so this hook restores the demo password afterwards.
     */
    @After("@changesPasswords")
    public void restoreDemoPasswords() {
        jdbc.update("update user_account set password_hash = ? where email like '%@gep.example'", DEMO_PASSWORD_HASH);
    }
}
