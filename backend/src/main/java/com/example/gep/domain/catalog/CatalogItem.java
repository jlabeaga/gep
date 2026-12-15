package com.example.gep.domain.catalog;

import com.example.gep.domain.shared.Code;
import java.util.Objects;

/**
 * Base of the simple "code + name" catalogs: departments, sectors and activities.
 *
 * <p>They are different concepts (separate aggregates, tables and endpoints) that happen to share
 * their shape today; the common base avoids repeating the same rules three times.
 */
public abstract class CatalogItem {

    public static final int MAX_NAME_LENGTH = 100;

    private final Long id;
    private Code code;
    private String name;
    private final Long version;

    protected CatalogItem(Long id, Code code, String name, Long version) {
        this.id = id;
        this.code = Objects.requireNonNull(code, "code");
        this.name = validName(name);
        this.version = version;
    }

    public void update(Code newCode, String newName) {
        this.code = Objects.requireNonNull(newCode, "code");
        this.name = validName(newName);
    }

    public Long getId() {
        return id;
    }

    public Code getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Long getVersion() {
        return version;
    }

    private static String validName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Name is longer than " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }
}
