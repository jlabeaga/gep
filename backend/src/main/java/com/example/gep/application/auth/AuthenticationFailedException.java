package com.example.gep.application.auth;

import com.example.gep.domain.shared.DomainException;

/**
 * Wrong email, wrong password or inactive account (HTTP 401).
 *
 * <p>The three cases share one generic error on purpose: telling them apart would let an attacker
 * discover which emails have an account.
 */
public class AuthenticationFailedException extends DomainException {

    public static final String CODE = "INVALID_CREDENTIALS";

    public AuthenticationFailedException() {
        super(CODE, "Invalid email or password");
    }
}
