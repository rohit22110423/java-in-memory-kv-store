package com.rohit.kvstore.storage;

import java.util.LinkedHashMap;
import java.util.Map;

public class LRUCache {

    private final int capacity;

    private final LinkedHashMap<String, String> cache;

    public LRUCache(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero"
            );
        }

        this.capacity = capacity;

        /*
         * accessOrder = true
         *
         * The map maintains entries based on
         * how recently they were accessed.
         */
        this.cache = new LinkedHashMap<>(
                capacity,
                0.75f,
                true
        );
    }

    public synchronized void put(
            String key,
            String value
    ) {

        cache.put(key, value);

        if (cache.size() > capacity) {

            String oldestKey =
                    cache.keySet()
                            .iterator()
                            .next();

            cache.remove(oldestKey);
        }
    }

    public synchronized String get(String key) {

        return cache.get(key);
    }

    public synchronized boolean containsKey(String key) {

        return cache.containsKey(key);
    }

    public synchronized String remove(String key) {

        return cache.remove(key);
    }

    public synchronized int size() {

        return cache.size();
    }

    public synchronized void clear() {

        cache.clear();
    }

    public int capacity() {

        return capacity;
    }
}