package com.septeo.ulyses.technical.test.utils;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Generic, thread-safe cache with per-entry time-to-live (TTL), implemented from
 * scratch (no external caching library).
 *
 * <p>On {@link #get(Object, Supplier)}: if a fresh entry exists it is returned;
 * otherwise the supplied loader is invoked, its result stored with an expiry, and
 * returned.
 *
 * <p><b>Concurrency.</b> Entries are stored as {@link CompletableFuture} values in a
 * {@link ConcurrentHashMap}. When several threads request the same missing/expired
 * key at once, exactly one wins the {@code putIfAbsent} race and runs the loader
 * (outside of any map lock); the others simply {@code join} the same future and reuse
 * its result. This prevents the "cache stampede" (the loader runs once per key per TTL
 * window). A failed computation is not cached.
 *
 * @param <K> the key type
 * @param <V> the cached value type
 */
public class ExpiringCache<K, V> {

    private static final long NANOS_PER_MILLI = 1_000_000L;

    private final ConcurrentMap<K, CompletableFuture<Entry<V>>> entries = new ConcurrentHashMap<>();
    private final long ttlNanos;
    private final LongSupplier clock;

    /**
     * Creates a cache with the given TTL, using the system clock.
     *
     * @param ttlMillis the time-to-live of each entry, in milliseconds (must be positive)
     */
    public ExpiringCache(long ttlMillis) {
        this(ttlMillis, System::nanoTime);
    }

    /**
     * Creates a cache with an injectable time source (useful for deterministic tests).
     *
     * @param ttlMillis the time-to-live of each entry, in milliseconds (must be positive)
     * @param clock     supplies the current time in nanoseconds
     */
    public ExpiringCache(long ttlMillis, LongSupplier clock) {
        if (ttlMillis <= 0) {
            throw new IllegalArgumentException("TTL must be strictly positive.");
        }
        this.ttlNanos = ttlMillis * NANOS_PER_MILLI;
        this.clock = clock;
    }

    /**
     * Returns the cached value for {@code key}, loading it through {@code loader} on a
     * miss or when the existing entry has expired.
     *
     * @param key    the cache key
     * @param loader computes the value when it is missing or stale
     * @return the (possibly freshly loaded) value
     */
    public V get(K key, Supplier<V> loader) {
        while (true) {
            CompletableFuture<Entry<V>> current = entries.get(key);
            if (current != null) {
                Entry<V> entry = resolve(current);
                if (entry != null && !isExpired(entry)) {
                    return entry.value();
                }
                // Expired or failed computation: drop this future and retry.
                entries.remove(key, current);
                continue;
            }

            // Miss: try to become the single thread that loads this key.
            CompletableFuture<Entry<V>> promise = new CompletableFuture<>();
            CompletableFuture<Entry<V>> race = entries.putIfAbsent(key, promise);
            if (race != null) {
                // Another thread is already loading: loop and join its future.
                continue;
            }

            // We own the computation: run the loader outside of any map lock.
            try {
                V value = loader.get();
                promise.complete(new Entry<>(value, clock.getAsLong() + ttlNanos));
                return value;
            } catch (RuntimeException e) {
                // Do not cache failures.
                entries.remove(key, promise);
                promise.completeExceptionally(e);
                throw e;
            }
        }
    }

    /**
     * Removes the entry for the given key, forcing a reload on the next access.
     */
    public void invalidate(K key) {
        entries.remove(key);
    }

    /**
     * Clears the whole cache.
     */
    public void invalidateAll() {
        entries.clear();
    }

    /**
     * Waits for a computation to finish; treats a failed one as absent.
     */
    private Entry<V> resolve(CompletableFuture<Entry<V>> future) {
        try {
            return future.join();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private boolean isExpired(Entry<V> entry) {
        // Subtraction is safe against nanoTime overflow.
        return clock.getAsLong() - entry.expiresAtNanos() >= 0;
    }

    /**
     * A cached value together with its absolute expiry time (in nanoseconds).
     */
    private record Entry<V>(V value, long expiresAtNanos) {
    }
}
