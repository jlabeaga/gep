package com.example.gep.infrastructure.persistence.employee;

import com.example.gep.domain.employee.EmployeeSearch;
import jakarta.persistence.criteria.Predicate;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.data.jpa.domain.Specification;

/**
 * Builds the WHERE clause of the employee search from the optional filters. Each filter is a small
 * {@link Specification} ({@code null} when the filter is not used) and {@code allOf} combines the
 * ones in use with AND. No JPQL string concatenation and no explosion of {@code findByXAndYAndZ}
 * methods.
 */
final class EmployeeSpecifications {

    private EmployeeSpecifications() {
    }

    static Specification<EmployeeEntity> matching(EmployeeSearch search) {
        // Spring Data 4 rejects null specifications, so the unused filters are removed first
        return Specification.allOf(Stream.of(
                        containsAllWords(search.text()),
                        equalTo("departmentId", search.departmentId()),
                        equalTo("active", search.active()))
                .filter(Objects::nonNull)
                .toList());
    }

    /**
     * "marta lopez" matches Marta López: every word must appear in some field, ignoring case and
     * accents. The column side uses PostgreSQL's {@code unaccent} (extension created in V5); the
     * words are normalised the same way in Java.
     */
    private static Specification<EmployeeEntity> containsAllWords(String text) {
        if (text == null) {
            return null;
        }
        String[] words = normalize(text).split("\\s+");
        return (root, query, cb) -> cb.and(Arrays.stream(words)
                .map(word -> "%" + escapeLike(word) + "%")
                .map(pattern -> cb.or(Stream.of("firstName", "lastName", "email", "nationalId")
                        .map(attribute -> cb.like(
                                cb.function("unaccent", String.class, cb.lower(root.get(attribute))),
                                pattern, '\\'))
                        .toArray(Predicate[]::new)))
                .toArray(Predicate[]::new));
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    private static Specification<EmployeeEntity> equalTo(String attribute, Object value) {
        return value == null ? null : (root, query, cb) -> cb.equal(root.get(attribute), value);
    }

    /** User input must not act as LIKE wildcards: "100%" searches for the text "100%". */
    private static String escapeLike(String word) {
        return word.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
