package com.rohit.kvstore;

import com.rohit.kvstore.storage.LRUCache;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LRUCacheTest {

    @Test
    void shouldEvictLeastRecentlyUsedKey() {

        LRUCache cache =
                new LRUCache(2);

        cache.put("A", "1");
        cache.put("B", "2");

        /*
         * A becomes recently used.
         */
        assertEquals(
                "1",
                cache.get("A")
        );

        /*
         * B is now the least recently used.
         */
        cache.put("C", "3");

        assertTrue(
                cache.containsKey("A")
        );

        assertFalse(
                cache.containsKey("B")
        );

        assertTrue(
                cache.containsKey("C")
        );
    }

    @Test
    void shouldRespectCapacity() {

        LRUCache cache =
                new LRUCache(3);

        cache.put("A", "1");
        cache.put("B", "2");
        cache.put("C", "3");
        cache.put("D", "4");

        assertEquals(
                3,
                cache.size()
        );
    }
}