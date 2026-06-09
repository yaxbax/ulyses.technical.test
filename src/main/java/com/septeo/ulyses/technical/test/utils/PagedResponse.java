package com.septeo.ulyses.technical.test.utils;

import java.util.List;

/**
 * Generic, immutable container for a paginated result.
 *
 * <p>Returned by {@link Pagination} and reusable by any endpoint that needs to
 * expose a page of data along with its pagination metadata.
 *
 * @param content       the items of the current page
 * @param page          the current page number (1-based)
 * @param size          the maximum number of items per page
 * @param totalElements the total number of items across all pages
 * @param totalPages    the total number of pages
 * @param <T>           the type of the paginated items
 */
public record PagedResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
