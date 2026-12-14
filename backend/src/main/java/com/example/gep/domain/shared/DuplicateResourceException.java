package com.example.gep.domain.shared;

/** A unique attribute is already used by another aggregate (HTTP 409), e.g. an email. */
public class DuplicateResourceException extends DomainException {

    public DuplicateResourceException(String code, String message) {
        super(code, message);
    }
}
