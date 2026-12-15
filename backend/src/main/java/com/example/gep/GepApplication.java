package com.example.gep;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the GEP backend.
 *
 * <p>The code follows the hexagonal architecture:
 * <ul>
 *   <li>{@code domain}: business model and ports, framework free.</li>
 *   <li>{@code application}: use cases orchestrating the domain.</li>
 *   <li>{@code infrastructure}: adapters (REST, JPA, security) and Spring configuration.</li>
 * </ul>
 */
@SpringBootApplication
public class GepApplication {

    public static void main(String[] args) {
        SpringApplication.run(GepApplication.class, args);
    }
}
