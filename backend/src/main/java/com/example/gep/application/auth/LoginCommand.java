package com.example.gep.application.auth;

/** Input of the login use case. */
public record LoginCommand(String email, String password) {
}
