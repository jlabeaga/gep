package com.example.gep.domain.employee;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Spanish personal id: DNI (8 digits + letter) or NIE (X, Y or Z + 7 digits + letter).
 *
 * <p>The letter is a checksum: {@code "TRWAGMYFPDXBNJZSQVHLCKE".charAt(number % 23)}. For a NIE the
 * initial X, Y or Z is replaced by 0, 1 or 2 to get the number.
 */
public record NationalId(String value) {

    private static final Pattern FORMAT = Pattern.compile("^[XYZ\\d]\\d{7}[A-Z]$");
    private static final String LETTERS = "TRWAGMYFPDXBNJZSQVHLCKE";

    public NationalId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("National id is required");
        }
        value = value.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (!FORMAT.matcher(value).matches() || !hasValidLetter(value)) {
            throw new IllegalArgumentException("Invalid national id (DNI/NIE): " + value);
        }
    }

    public static NationalId of(String value) {
        return new NationalId(value);
    }

    private static boolean hasValidLetter(String id) {
        String digits = switch (id.charAt(0)) {
            case 'X' -> "0" + id.substring(1, 8);
            case 'Y' -> "1" + id.substring(1, 8);
            case 'Z' -> "2" + id.substring(1, 8);
            default -> id.substring(0, 8);
        };
        return id.charAt(8) == LETTERS.charAt(Integer.parseInt(digits) % 23);
    }

    @Override
    public String toString() {
        return value;
    }
}
