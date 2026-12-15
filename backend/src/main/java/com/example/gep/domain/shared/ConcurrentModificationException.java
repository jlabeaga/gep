package com.example.gep.domain.shared;

import java.util.Objects;

/**
 * The client edited an old copy of an aggregate (HTTP 409).
 *
 * <p>Optimistic locking across HTTP: the client receives the {@code version} with the data and sends
 * it back when saving. If someone saved in between, the versions differ and the update is rejected
 * instead of silently overwriting the other change ("lost update").
 */
public class ConcurrentModificationException extends DomainException {

    public static final String CODE = "CONCURRENT_MODIFICATION";

    public ConcurrentModificationException(String resource, Object id) {
        super(CODE, resource + " " + id + " was modified by another user");
    }

    /** Throws if the version the client edited is not the current one. */
    public static void check(String resource, Object id, Long currentVersion, Long expectedVersion) {
        if (expectedVersion == null) {
            throw new IllegalArgumentException("The version of the edited " + resource + " is required");
        }
        if (!Objects.equals(currentVersion, expectedVersion)) {
            throw new ConcurrentModificationException(resource, id);
        }
    }
}
