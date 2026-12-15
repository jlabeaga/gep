package com.example.gep.infrastructure.config;

import io.swagger.v3.core.jackson.ModelResolver;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import java.util.ArrayList;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata. The generated document is the contract used to generate the Angular client
 * (see {@code api/openapi.json} and {@code OpenApiContractTest}).
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER = "bearerAuth";

    static {
        // Java enums become shared component schemas ($ref), e.g. a single "SecurityRole" type in
        // TypeScript instead of one inline enum per DTO property ("UserResponseRoleEnum"...).
        ModelResolver.enumsAsRef = true;
    }

    @Bean
    OpenAPI gepOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("GEP API")
                        .description("Employee and project management portal")
                        .version("v1"))
                // A fixed server keeps the document stable: otherwise springdoc writes the URL of the
                // current request (a random port in tests) and the contract would change on every run.
                .servers(List.of(new Server().url("http://localhost:8080").description("Local")))
                // "Authorize" button in Swagger UI; every operation requires the JWT unless it opts out
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }

    /**
     * Response DTOs always serialise every property (null included), so all their properties are
     * marked as required. The generated TypeScript then has {@code name: string} instead of
     * {@code name?: string}; properties annotated with JSpecify {@code @Nullable} become
     * {@code name: string | null} (see {@code springdoc.model-converters} in application.yml).
     */
    @Bean
    OpenApiCustomizer responsePropertiesAreRequired() {
        return openApi -> openApi.getComponents().getSchemas().forEach((name, schema) -> {
            if (name.endsWith("Response") && schema.getProperties() != null) {
                schema.setRequired(new ArrayList<>(schema.getProperties().keySet()));
            }
        });
    }
}
