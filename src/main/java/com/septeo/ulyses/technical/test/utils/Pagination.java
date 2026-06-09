package com.septeo.ulyses.technical.test.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generic, reusable in-memory pagination helper.
 *
 * <p>Splits an already-loaded list into pages without any database-level
 * pagination. Page numbering is <b>1-based</b> ({@code page = 1} is the first page).
 *
 * <p>Usage: {@code Pagination.paginate(myList, page)} or
 * {@code Pagination.paginate(myList, page, size)}.
 */
public final class Pagination {

    /**
     * Default page size used when none is supplied.
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    private Pagination() {
        // Utility class: prevent instantiation.
    }

    /**
     * Paginates the given list using the {@link #DEFAULT_PAGE_SIZE default page size}.
     *
     * @param source the full list to paginate (may be {@code null}, treated as empty)
     * @param page   the requested page number (1-based)
     * @param <T>    the type of the items
     * @return a {@link PagedResponse} holding the requested page and its metadata
     * @throws IllegalArgumentException if {@code page} is lower than 1
     */
    public static <T> PagedResponse<T> paginate(List<T> source, int page) {
        return paginate(source, page, DEFAULT_PAGE_SIZE);
    }

    /**
     * Paginates the given list.
     *
     * @param source the full list to paginate (may be {@code null}, treated as empty)
     * @param page   the requested page number (1-based)
     * @param size   the maximum number of items per page
     * @param <T>    the type of the items
     * @return a {@link PagedResponse} holding the requested page and its metadata
     * @throws IllegalArgumentException if {@code page} or {@code size} is lower than 1
     */
    public static <T> PagedResponse<T> paginate(List<T> source, int page, int size) {
        if (page < 1) {
            throw new IllegalArgumentException("Page number must be greater than or equal to 1.");
        }
        if (size < 1) {
            throw new IllegalArgumentException("Page size must be greater than or equal to 1.");
        }

        List<T> safeSource = (source == null) ? Collections.emptyList() : source;
        long totalElements = safeSource.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        int fromIndex = (page - 1) * size;
        // Requested page is beyond the available data: return an empty page.
        if (fromIndex >= totalElements) {
            return new PagedResponse<>(Collections.emptyList(), page, size, totalElements, totalPages);
        }

        int toIndex = Math.min(fromIndex + size, (int) totalElements);
        // Defensive copy to avoid exposing a view backed by the full source list.
        List<T> content = new ArrayList<>(safeSource.subList(fromIndex, toIndex));

        return new PagedResponse<>(content, page, size, totalElements, totalPages);
    }
}
