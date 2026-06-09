package com.septeo.ulyses.technical.test.utils;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link ExpiringCache}: caching, expiry, invalidation, error handling
 * and — most importantly — single computation under concurrent access (no stampede).
 */
class ExpiringCacheTest {

    private static final long ONE_MINUTE_MILLIS = 60_000L;

    @Test
    void should_callLoaderOnce_andServeFromCache() {
        // Arrange
        ExpiringCache<String, Integer> cache = new ExpiringCache<>(ONE_MINUTE_MILLIS);
        AtomicInteger calls = new AtomicInteger();
        Supplier<Integer> loader = () -> {
            calls.incrementAndGet();
            return 42;
        };

        // Act
        int first = cache.get("key", loader);
        int second = cache.get("key", loader);

        // Assert
        assertThat(first).isEqualTo(42);
        assertThat(second).isEqualTo(42);
        assertThat(calls.get()).isEqualTo(1);
    }

    @Test
    void should_loadOncePerKey() {
        // Arrange
        ExpiringCache<String, Integer> cache = new ExpiringCache<>(ONE_MINUTE_MILLIS);
        AtomicInteger calls = new AtomicInteger();

        // Act
        cache.get("a", () -> {
            calls.incrementAndGet();
            return 1;
        });
        cache.get("b", () -> {
            calls.incrementAndGet();
            return 2;
        });

        // Assert
        assertThat(calls.get()).isEqualTo(2);
    }

    @Test
    void should_recompute_when_entryHasExpired() {
        // Arrange : controllable clock, TTL = 1000 ms (1_000_000_000 ns)
        AtomicLong clock = new AtomicLong(0);
        ExpiringCache<String, Integer> cache = new ExpiringCache<>(1000L, clock::get);
        AtomicInteger calls = new AtomicInteger();
        Supplier<Integer> loader = () -> {
            calls.incrementAndGet();
            return 7;
        };

        // Act & Assert : two reads within the TTL -> a single load
        cache.get("key", loader);
        cache.get("key", loader);
        assertThat(calls.get()).isEqualTo(1);

        // Advance time past the TTL -> the next read reloads
        clock.set(1_000_000_000L);
        cache.get("key", loader);
        assertThat(calls.get()).isEqualTo(2);
    }

    @Test
    void should_reload_afterInvalidate() {
        // Arrange
        ExpiringCache<String, Integer> cache = new ExpiringCache<>(ONE_MINUTE_MILLIS);
        AtomicInteger calls = new AtomicInteger();
        Supplier<Integer> loader = () -> {
            calls.incrementAndGet();
            return 9;
        };

        // Act
        cache.get("key", loader);
        cache.invalidate("key");
        cache.get("key", loader);

        // Assert
        assertThat(calls.get()).isEqualTo(2);
    }

    @Test
    void should_notCacheFailures() {
        // Arrange
        ExpiringCache<String, Integer> cache = new ExpiringCache<>(ONE_MINUTE_MILLIS);

        // Act & Assert : a failing load propagates and is not cached
        assertThatThrownBy(() -> cache.get("key", () -> {
            throw new IllegalStateException("boom");
        })).isInstanceOf(IllegalStateException.class);

        // A subsequent working load succeeds (the failure was not memoized)
        assertThat(cache.get("key", () -> 5)).isEqualTo(5);
    }

    @Test
    void should_callLoaderOnce_underConcurrentAccess() throws Exception {
        // Arrange : many threads hit the same missing key at once
        ExpiringCache<String, Integer> cache = new ExpiringCache<>(ONE_MINUTE_MILLIS);
        AtomicInteger loaderCalls = new AtomicInteger();
        int threadCount = 20;
        CountDownLatch startGate = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);

        Supplier<Integer> slowLoader = () -> {
            loaderCalls.incrementAndGet();
            sleep(50);
            return 42;
        };

        // Act : release all threads simultaneously
        List<Future<Integer>> results = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            results.add(pool.submit(() -> {
                startGate.await();
                return cache.get("key", slowLoader);
            }));
        }
        startGate.countDown();

        // Assert : every thread gets the same value, loaded exactly once
        for (Future<Integer> result : results) {
            assertThat(result.get()).isEqualTo(42);
        }
        assertThat(loaderCalls.get()).isEqualTo(1);

        pool.shutdownNow();
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
