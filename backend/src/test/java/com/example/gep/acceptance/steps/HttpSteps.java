package com.example.gep.acceptance.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.gep.acceptance.ScenarioContext;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.assertj.core.api.InstanceOfAssertFactories;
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
        store(client.get().uri(context.resolve(uri))
                .headers(this::authenticate)
                .exchange()
                .returnResult(String.class));
    }

    @When("I send a POST request to {string} with body:")
    public void iSendAPostRequestTo(String uri, String body) {
        store(client.post().uri(context.resolve(uri))
                .headers(this::authenticate)
                .contentType(MediaType.APPLICATION_JSON)
                .body(context.resolve(body))
                .exchange()
                .returnResult(String.class));
    }

    @When("I send a PUT request to {string} with body:")
    public void iSendAPutRequestTo(String uri, String body) {
        store(client.put().uri(context.resolve(uri))
                .headers(this::authenticate)
                .contentType(MediaType.APPLICATION_JSON)
                .body(context.resolve(body))
                .exchange()
                .returnResult(String.class));
    }

    @When("I send a DELETE request to {string}")
    public void iSendADeleteRequestTo(String uri) {
        store(client.delete().uri(context.resolve(uri))
                .headers(this::authenticate)
                .exchange()
                .returnResult(String.class));
    }

    @When("I save the response field {string} as {string}")
    public void iSaveTheResponseFieldAs(String jsonPath, String name) {
        context.variable(name, String.valueOf(context.read(jsonPath)));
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

    @Then("the response list has an element whose {string} is {string}")
    public void theResponseListHasAnElementWhoseIs(String field, String expected) {
        Object matches = JsonPath.read(context.lastBody(), "$[*]." + field);
        assertThat(matches).asInstanceOf(InstanceOfAssertFactories.LIST)
                .extracting(String::valueOf)
                .contains(expected);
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
