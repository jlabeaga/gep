package com.example.gep.acceptance;

import com.jayway.jsonpath.JsonPath;
import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;

/**
 * State shared between the step definition classes of one scenario (a new instance per scenario):
 * the authentication token and the last HTTP response.
 */
@Component
@ScenarioScope
public class ScenarioContext {

    private String token;
    private int lastStatus;
    private String lastBody;

    public String token() {
        return token;
    }

    public void token(String token) {
        this.token = token;
    }

    public void lastResponse(int status, String body) {
        this.lastStatus = status;
        this.lastBody = body;
    }

    public int lastStatus() {
        return lastStatus;
    }

    public String lastBody() {
        return lastBody;
    }

    /** Reads a value of the last JSON response, e.g. {@code read("$.content[0].email")}. */
    public <T> T read(String jsonPath) {
        return JsonPath.read(lastBody, jsonPath);
    }
}
