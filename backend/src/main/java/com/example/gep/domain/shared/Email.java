package com.example.gep.domain.shared;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Email address value object.
 *
 * <p>Value objects are immutable, validated on creation and compared by value. Once you hold an
 * {@code Email} you know it is well formed and normalised (trimmed, lower case), so the rest of
 * the code never re-validates strings.
 */
public record Email(String value) {

    private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int MAX_LENGTH = 254;

    public Email {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (value.length() > MAX_LENGTH || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid email: " + value);
        }
    }

    public static Email of(String value) {
        return new Email(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
