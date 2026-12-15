package com.example.gep.domain.project;

import java.time.LocalDate;

/**
 * Filters of the project list; {@code null} means "any".
 *
 * @param text     words to find in the code or the name
 * @param clientId only projects of this client
 * @param openOn   only projects open on this date
 */
public record ProjectSearch(String text, Long clientId, LocalDate openOn) {

    public ProjectSearch {
        text = text == null || text.isBlank() ? null : text.trim();
    }
}
