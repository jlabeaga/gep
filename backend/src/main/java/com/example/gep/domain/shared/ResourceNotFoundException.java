package com.example.gep.domain.shared;

/** The requested aggregate does not exist (HTTP 404). Code example: {@code EMPLOYEE_NOT_FOUND}. */
public class ResourceNotFoundException extends DomainException {

    public ResourceNotFoundException(String resource, Object id) {
        super(resource.toUpperCase() + "_NOT_FOUND", resource + " " + id + " not found");
    }
}
