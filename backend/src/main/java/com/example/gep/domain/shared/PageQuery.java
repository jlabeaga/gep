package com.example.gep.domain.shared;

/**
 * Framework-free pagination request.
 *
 * <p>The domain must not depend on Spring Data's {@code Pageable}; persistence adapters translate
 * this record into a {@code Pageable} and the result back into a {@link PageResult}.
 *
 * @param page      zero-based page index
 * @param size      page size (1..100)
 * @param sort      property to sort by, or {@code null} for the default order
 * @param direction sort direction
 */
public record PageQuery(int page, int size, String sort, SortDirection direction) {

    public static final int MAX_SIZE = 100;

    public enum SortDirection { ASC, DESC }

    public PageQuery {
        if (page < 0) {
            throw new IllegalArgumentException("page must be >= 0");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and " + MAX_SIZE);
        }
        direction = direction == null ? SortDirection.ASC : direction;
    }

    public static PageQuery of(int page, int size) {
        return new PageQuery(page, size, null, SortDirection.ASC);
    }
}
