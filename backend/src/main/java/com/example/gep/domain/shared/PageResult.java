package com.example.gep.domain.shared;

import java.util.List;
import java.util.function.Function;

/**
 * Framework-free page of results.
 *
 * @param content       items of the current page
 * @param page          zero-based page index
 * @param size          requested page size
 * @param totalElements total number of items matching the query
 */
public record PageResult<T>(List<T> content, int page, int size, long totalElements) {

    public PageResult {
        content = List.copyOf(content);
    }

    public int totalPages() {
        return size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
    }

    public <R> PageResult<R> map(Function<? super T, ? extends R> mapper) {
        return new PageResult<>(content.stream().<R>map(mapper).toList(), page, size, totalElements);
    }
}
