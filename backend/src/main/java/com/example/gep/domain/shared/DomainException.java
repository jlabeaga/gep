package com.example.gep.domain.shared;

/**
 * Base class of every business error.
 *
 * <p>Each error carries a stable {@code code} (for example {@code EMPLOYEE_EMAIL_DUPLICATED}).
 * The REST adapter returns it inside the {@code ProblemDetail} body and the frontend uses it as an
 * i18n key, so error messages can be translated without parsing English text.
 */
public abstract class DomainException extends RuntimeException {

    private final String code;

    protected DomainException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
