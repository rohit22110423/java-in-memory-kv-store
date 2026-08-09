package com.rohit.kvstore;

import com.rohit.kvstore.persistence.WriteAheadLog;
import com.rohit.kvstore.storage.InMemoryStore;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryStoreTest {

    private InMemoryStore createStore()
            throws Exception {

        Path tempFile =
                Files.createTempFile(
                        "kvstore-test",
                        ".log"
                );

        WriteAheadLog wal =
                new WriteAheadLog(
                        tempFile.toString()
                );

        return new InMemoryStore(
                100,
                wal
        );
    }

    @Test
    void shouldSetAndGet()
            throws Exception {

        InMemoryStore store =
                createStore();

        store.set(
                "name",
                "Rohit"
        );

        assertEquals(
                "Rohit",
                store.get("name")
        );
    }

    @Test
    void shouldDelete()
            throws Exception {

        InMemoryStore store =
                createStore();

        store.set(
                "name",
                "Rohit"
        );

        assertTrue(
                store.delete("name")
        );

        assertNull(
                store.get("name")
        );
    }

    @Test
    void shouldCheckExistence()
            throws Exception {

        InMemoryStore store =
                createStore();

        store.set(
                "language",
                "Java"
        );

        assertTrue(
                store.exists("language")
        );

        assertFalse(
                store.exists("python")
        );
    }

    @Test
    void shouldUpdateValue()
            throws Exception {

        InMemoryStore store =
                createStore();

        store.set(
                "name",
                "Rohit"
        );

        store.set(
                "name",
                "Rohit Kumar"
        );

        assertEquals(
                "Rohit Kumar",
                store.get("name")
        );
    }

    @Test
    void shouldReturnCorrectSize()
            throws Exception {

        InMemoryStore store =
                createStore();

        store.set("a", "1");
        store.set("b", "2");

        assertEquals(
                2,
                store.size()
        );
    }

    @Test
    void shouldClearStore()
            throws Exception {

        InMemoryStore store =
                createStore();

        store.set("a", "1");
        store.set("b", "2");

        store.clear();

        assertEquals(
                0,
                store.size()
        );
    }
}