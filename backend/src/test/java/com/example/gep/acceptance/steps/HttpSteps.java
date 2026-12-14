package com.example.gep.acceptance.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.gep.acceptance.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Generic HTTP steps reusable by every feature: send a request, check the status, read JSON fields.
 * Feature-specific steps (login, create employee...) live in their own classes and share the
 * {@link ScenarioContext}.
 */
public class HttpSteps {

    private final RestTestClient client;
    private final ScenarioContext context;

    public HttpSteps(RestTestClient client, ScenarioContext context) {
        this.client = client;
        this.context = context;
    }

    @When("I send a GET request to {string}")
    public void iSendAGetRequestTo(String uri) {
        store(client.get().uri(uri)
                .headers(this::authenticate)
                .exchange()
                .returnResult(String.class));
    }

    @When("I send a POST request to {string} with body:")
    public void iSendAPostRequestTo(String uri, String body) {
        store(client.post().uri(uri)
                .headers(this::authenticate)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .returnResult(String.class));
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int status) {
        assertThat(context.lastStatus()).as("HTTP status, body: %s", context.lastBody()).isEqualTo(status);
    }

    @Then("the response field {string} is {string}")
    public void theResponseFieldIs(String jsonPath, String expected) {
        Object actual = context.read(jsonPath);
        assertThat(String.valueOf(actual)).isEqualTo(expected);
    }

    private void authenticate(HttpHeaders headers) {
        if (context.token() != null) {
            headers.setBearerAuth(context.token());
        }
    }

    private void store(EntityExchangeResult<String> result) {
        context.lastResponse(result.getStatus().value(), result.getResponseBody());
    }
}
