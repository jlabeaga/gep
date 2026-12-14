package com.example.gep.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata. The generated document is the contract used to generate the Angular client
 * (see {@code api/openapi.json} and {@code OpenApiContractTest}).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI gepOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("GEP API")
                        .description("Employee and project management portal")
                        .version("v1"))
                // A fixed server keeps the document stable: otherwise springdoc writes the URL of the
                // current request (a random port in tests) and the contract would change on every run.
                .servers(List.of(new Server().url("http://localhost:8080").description("Local")));
    }
}
