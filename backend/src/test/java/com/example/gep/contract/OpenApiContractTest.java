package com.example.gep.contract;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.gep.support.IntegrationTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.client.RestTestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Keeps {@code api/openapi.json} (the contract used to generate the Angular client) in sync with the code.
 *
 * <p>Works like a snapshot test: when the API changes, the test rewrites the file and fails once, so the
 * change shows up in the git diff and the frontend client is regenerated on purpose
 * ({@code npm run generate:api} in {@code frontend}). Running the tests again passes.
 */
@IntegrationTest
class OpenApiContractTest {

    private static final Path CONTRACT = Path.of("..", "api", "openapi.json");

    @Autowired
    RestTestClient client;

    @Autowired
    JsonMapper jsonMapper;

    @Test
    void contract_file_matches_the_api() throws IOException {
        String body = client.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .returnResult(String.class)
                .getResponseBody();

        JsonNode document = jsonMapper.readTree(body);
        // Always "\n" line endings, whatever the OS, so the file is identical on Windows, Linux and CI
        String current = jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(document)
                .replace("\r\n", "\n") + "\n";
        String stored = Files.exists(CONTRACT) ? Files.readString(CONTRACT).replace("\r\n", "\n") : null;

        if (!current.equals(stored)) {
            Files.createDirectories(CONTRACT.getParent());
            Files.writeString(CONTRACT, current);
        }
        assertThat(stored)
                .as("api/openapi.json was outdated and has been regenerated: review it, run "
                        + "'npm run generate:api' in frontend and commit both")
                .isEqualTo(current);
    }
}
