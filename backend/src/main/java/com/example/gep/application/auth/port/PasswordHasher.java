package com.example.gep.application.auth.port;

/**
 * Output port for password hashing. Implemented with Spring Security's {@code PasswordEncoder}
 * in the infrastructure layer, so use cases stay independent of the security framework.
 */
public interface PasswordHasher {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String hash);
}
