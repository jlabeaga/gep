package com.example.gep.acceptance;

import com.jayway.jsonpath.JsonPath;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;

/**
 * State shared between the step definition classes of one scenario (a new instance per scenario):
 * the authentication token, the last HTTP response and named variables (e.g. the id of a created
 * resource) that later steps reference as {@code {name}}.
 */
@Component
@ScenarioScope
public class ScenarioContext {

    private static final Pattern VARIABLE = Pattern.compile("\\{(\\w+)}");

    private final Map<String, String> variables = new HashMap<>();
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

    /**
     * Reads a value of the last JSON response, e.g. {@code read("$.content[0].email")}. A filter
     * expression that matches exactly one element, like {@code $[?(@.code == 'DEV')].id}, returns
     * that element instead of a one-element list.
     */
    public Object read(String jsonPath) {
        Object value = JsonPath.read(lastBody, jsonPath);
        return value instanceof List<?> list && list.size() == 1 && jsonPath.contains("?(") ? list.getFirst() : value;
    }

    public void variable(String name, String value) {
        variables.put(name, value);
    }

    /** Replaces {@code {name}} placeholders with the saved variables; unknown names are left as they are. */
    public String resolve(String text) {
        Matcher matcher = VARIABLE.matcher(text);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String value = variables.getOrDefault(matcher.group(1), matcher.group());
            matcher.appendReplacement(result, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
