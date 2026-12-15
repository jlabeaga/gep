package com.example.gep.domain.shared;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Short business identifier of catalog entries and projects, e.g. {@code DEV} or {@code TRAINING}.
 * Upper case letters, digits, '-' and '_', 2 to 20 characters.
 */
public record Code(String value) {

    private static final Pattern FORMAT = Pattern.compile("^[A-Z0-9][A-Z0-9_-]{1,19}$");

    public Code {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Code is required");
        }
        value = value.trim().toUpperCase(Locale.ROOT);
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid code: " + value);
        }
    }

    public static Code of(String value) {
        return new Code(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
