package com.example.gep.domain.client;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Spanish company tax id (CIF): an organisation letter, 7 digits and a control character.
 *
 * <p>The control character is computed from the digits: digits in odd positions are doubled and their
 * figures added, digits in even positions are added as they are; the control is
 * {@code (10 - sum % 10) % 10}, written as a digit or as the letter {@code "JABCDEFGHI".charAt(control)}.
 * Organisations of type K, P, Q and S always use the letter; A, B, E and H always use the digit.
 */
public record TaxId(String value) {

    private static final Pattern FORMAT = Pattern.compile("^[ABCDEFGHJKLMNPQRSUVW]\\d{7}[0-9A-J]$");
    private static final String CONTROL_LETTERS = "JABCDEFGHI";
    private static final String LETTER_CONTROL_TYPES = "KPQS";
    private static final String DIGIT_CONTROL_TYPES = "ABEH";

    public TaxId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Tax id is required");
        }
        value = value.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (!FORMAT.matcher(value).matches() || !hasValidControl(value)) {
            throw new IllegalArgumentException("Invalid tax id (CIF): " + value);
        }
    }

    public static TaxId of(String value) {
        return new TaxId(value);
    }

    private static boolean hasValidControl(String cif) {
        char type = cif.charAt(0);
        char control = cif.charAt(8);
        int expected = expectedControl(cif.substring(1, 8));
        char expectedLetter = CONTROL_LETTERS.charAt(expected);
        char expectedDigit = (char) ('0' + expected);

        if (LETTER_CONTROL_TYPES.indexOf(type) >= 0) {
            return control == expectedLetter;
        }
        if (DIGIT_CONTROL_TYPES.indexOf(type) >= 0) {
            return control == expectedDigit;
        }
        return control == expectedLetter || control == expectedDigit;
    }

    private static int expectedControl(String digits) {
        int sum = 0;
        for (int i = 0; i < digits.length(); i++) {
            int digit = digits.charAt(i) - '0';
            if (i % 2 == 0) {
                int doubled = digit * 2;
                sum += doubled / 10 + doubled % 10;
            } else {
                sum += digit;
            }
        }
        return (10 - sum % 10) % 10;
    }

    @Override
    public String toString() {
        return value;
    }
}
