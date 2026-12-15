package com.example.gep.infrastructure.persistence;

import jakarta.persistence.criteria.Predicate;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Stream;
import org.springframework.data.jpa.domain.Specification;

/**
 * Free-text search shared by the list screens: "marta lopez" matches Marta López because every
 * word must appear in some of the given attributes, ignoring case and accents. The column side uses
 * PostgreSQL's {@code unaccent} (extension created in migration V5); the words are normalised the
 * same way in Java.
 */
public final class TextSearch {

    private TextSearch() {
    }

    /** {@code null} when there is no text, so the filter is skipped. */
    public static <T> Specification<T> containsAllWords(String text, String... attributes) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String[] words = normalize(text).trim().split("\\s+");
        return (root, query, cb) -> cb.and(Arrays.stream(words)
                .map(word -> "%" + escapeLike(word) + "%")
                .map(pattern -> cb.or(Stream.of(attributes)
                        .map(attribute -> cb.like(
                                cb.function("unaccent", String.class, cb.lower(root.get(attribute))),
                                pattern, '\\'))
                        .toArray(Predicate[]::new)))
                .toArray(Predicate[]::new));
    }

    static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    /** User input must not act as LIKE wildcards: "100%" searches for the text "100%". */
    static String escapeLike(String word) {
        return word.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
