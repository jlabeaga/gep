package com.example.gep.infrastructure.rest;

import com.example.gep.domain.shared.PageResult;
import java.util.List;
import java.util.function.Function;

/**
 * JSON representation of a page. Defined explicitly instead of serialising Spring's {@code Page},
 * so the API contract is stable and documented in OpenAPI.
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <D, T> PageResponse<T> from(PageResult<D> result, Function<? super D, ? extends T> mapper) {
        return new PageResponse<>(
                result.content().stream().<T>map(mapper).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages());
    }
}
