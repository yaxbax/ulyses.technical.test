package com.septeo.ulyses.technical.test.utils;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for the reusable {@link Pagination} helper.
 */
class PaginationTest {

    private static List<Integer> range(int size) {
        return IntStream.rangeClosed(1, size).boxed().toList();
    }

    private static Stream<Arguments> paginationCases() {
        return Stream.of(
                // sourceSize, page, expectedContent, expectedTotalElements, expectedTotalPages
                Arguments.of(25, 1, List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), 25L, 3),
                Arguments.of(25, 3, List.of(21, 22, 23, 24, 25), 25L, 3),
                Arguments.of(25, 99, List.of(), 25L, 3),   // page beyond data -> empty page
                Arguments.of(0, 1, List.of(), 0L, 0)       // empty source -> empty first page
        );
    }

    @ParameterizedTest(name = "size={0}, page={1} -> content={2}")
    @MethodSource("paginationCases")
    void should_paginate(int sourceSize, int page, List<Integer> expectedContent,
                         long expectedTotalElements, int expectedTotalPages) {
        // Act
        PagedResponse<Integer> result = Pagination.paginate(range(sourceSize), page);

        // Assert
        assertThat(result.content()).isEqualTo(expectedContent);
        assertThat(result.page()).isEqualTo(page);
        assertThat(result.size()).isEqualTo(Pagination.DEFAULT_PAGE_SIZE);
        assertThat(result.totalElements()).isEqualTo(expectedTotalElements);
        assertThat(result.totalPages()).isEqualTo(expectedTotalPages);
    }

    @ParameterizedTest(name = "page={0}, size={1} -> IllegalArgumentException(\"{2}\")")
    @CsvSource({
            "0,  10, Page number",
            "-1, 10, Page number",
            "1,  0,  Page size"
    })
    void should_throw_when_argumentIsInvalid(int page, int size, String messageFragment) {
        // Act & Assert
        assertThatThrownBy(() -> Pagination.paginate(range(10), page, size))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(messageFragment);
    }
}
