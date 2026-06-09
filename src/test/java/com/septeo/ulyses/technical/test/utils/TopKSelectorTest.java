package com.septeo.ulyses.technical.test.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the custom {@link TopKSelector}.
 */
class TopKSelectorTest {

    private static Stream<Arguments> topKCases() {
        return Stream.of(
                // items, k, expected (descending)
                Arguments.of(List.of(3, 1, 4, 1, 5, 9, 2, 6), 3, List.of(9, 6, 5)),
                Arguments.of(List.of(3, 1, 2), 5, List.of(3, 2, 1)),   // k greater than size
                Arguments.of(List.of(), 5, List.of()),                 // empty source
                Arguments.of(List.of(1, 2, 3), 0, List.of())           // k = 0
        );
    }

    @ParameterizedTest(name = "topK(k={1}) -> {2}")
    @MethodSource("topKCases")
    void should_selectTopK(List<Integer> items, int k, List<Integer> expected) {
        // Act & Assert
        assertThat(TopKSelector.topK(items, k, Integer::longValue)).isEqualTo(expected);
    }

    @Test
    void should_keepEncounterOrder_when_valuesAreTied() {
        // Arrange : "a" and "c" share the highest value 5; "a" is encountered first
        record Item(String name, long value) {
        }
        List<Item> items = List.of(
                new Item("a", 5),
                new Item("b", 3),
                new Item("c", 5));

        // Act
        List<Item> result = TopKSelector.topK(items, 2, Item::value);

        // Assert
        assertThat(result).extracting(Item::name).containsExactly("a", "c");
    }
}
