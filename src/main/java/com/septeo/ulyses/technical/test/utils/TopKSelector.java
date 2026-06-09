package com.septeo.ulyses.technical.test.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToLongFunction;

/**
 * Generic, reusable "top K" selector implemented without any built-in sort utility.
 *
 * <p>Returns the {@code k} items with the highest value (as computed by the supplied
 * extractor), in descending order. Instead of sorting the whole collection
 * ({@code O(n log n)}), it keeps a small buffer of the current best {@code k} items
 * and inserts each candidate in place.
 *
 * <p><b>Performance for large inputs.</b> The buffer is backed by a primitive
 * {@code long[]} of values (no autoboxing) and the smallest kept value is cached in a
 * {@code threshold} variable. The common case — a candidate that cannot enter the top
 * k — is therefore rejected with a single primitive comparison and zero memory access.
 * Complexity is {@code O(n * k)} worst case (input sorted ascending) but close to
 * {@code O(n)} in practice, with a very small constant — suitable for millions of items.
 *
 * <p>Ties keep their encounter order (stable).
 */
public final class TopKSelector {

    private TopKSelector() {
    }

    /**
     * Selects the {@code k} highest-valued items.
     *
     * @param items          the items to select from (may be {@code null})
     * @param k              the number of items to keep
     * @param valueExtractor extracts the comparable {@code long} value of an item
     * @param <T>            the type of the items
     * @return up to {@code k} items ordered by value, highest first
     */
    @SuppressWarnings("unchecked")
    public static <T> List<T> topK(List<T> items, int k, ToLongFunction<? super T> valueExtractor) {
        if (items == null || items.isEmpty() || k <= 0) {
            return new ArrayList<>();
        }

        Object[] topItems = new Object[k];
        long[] topValues = new long[k];
        int count = 0;
        // Smallest value currently kept; only meaningful once the buffer is full.
        long threshold = 0L;

        for (T item : items) {
            long value = valueExtractor.applyAsLong(item);

            // Fast reject: buffer full and the candidate cannot enter the top k.
            // Single primitive comparison, no memory access.
            if (count == k && value <= threshold) {
                continue;
            }

            // Highest index that may be overwritten (k-1 when full, 'count' while growing).
            int lastIndex = (count < k) ? count : k - 1;

            // Find the insertion position keeping the buffer in descending order.
            // We stop on equal values so ties remain in encounter order (stable).
            int position = lastIndex;
            while (position > 0 && topValues[position - 1] < value) {
                position--;
            }

            // Shift the slice [position, lastIndex - 1] one step to the right.
            int shiftLength = lastIndex - position;
            System.arraycopy(topValues, position, topValues, position + 1, shiftLength);
            System.arraycopy(topItems, position, topItems, position + 1, shiftLength);

            topValues[position] = value;
            topItems[position] = item;

            if (count < k) {
                count++;
            }
            if (count == k) {
                threshold = topValues[k - 1];
            }
        }

        List<T> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            result.add((T) topItems[i]);
        }
        return result;
    }
}
