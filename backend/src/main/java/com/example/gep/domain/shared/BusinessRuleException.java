package com.example.gep.domain.shared;

/** A business rule was violated (HTTP 422), e.g. "more than 12 hours in a day". */
public class BusinessRuleException extends DomainException {

    public BusinessRuleException(String code, String message) {
        super(code, message);
    }
}
