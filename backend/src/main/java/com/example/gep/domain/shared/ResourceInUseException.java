package com.example.gep.domain.shared;

/** The aggregate can't be deleted because other data references it (HTTP 409). */
public class ResourceInUseException extends DomainException {

    public static final String CODE = "RESOURCE_IN_USE";

    public ResourceInUseException(String resource, Object id) {
        super(CODE, resource + " " + id + " is in use and can't be deleted");
    }
}
