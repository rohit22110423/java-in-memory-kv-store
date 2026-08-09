package com.rohit.kvstore.storage;

import com.rohit.kvstore.persistence.WriteAheadLog;

public class InMemoryStore implements KeyValueStore {

    private final LRUCache cache;

    private final WriteAheadLog writeAheadLog;

    public InMemoryStore(
            int capacity,
            WriteAheadLog writeAheadLog
    ) {

        this.cache = new LRUCache(capacity);
        this.writeAheadLog = writeAheadLog;
    }

    @Override
    public synchronized void set(
            String key,
            String value
    ) {

        validateKey(key);
        validateValue(value);

        cache.put(key, value);

        writeAheadLog.appendSet(
                key,
                value
        );
    }

    @Override
    public synchronized String get(
            String key
    ) {

        validateKey(key);

        return cache.get(key);
    }

    @Override
    public synchronized boolean delete(
            String key
    ) {

        validateKey(key);

        String removed =
                cache.remove(key);

        if (removed != null) {

            writeAheadLog.appendDelete(key);

            return true;
        }

        return false;
    }

    @Override
    public synchronized boolean exists(
            String key
    ) {

        validateKey(key);

        return cache.containsKey(key);
    }

    @Override
    public synchronized int size() {

        return cache.size();
    }

    @Override
    public synchronized void clear() {

        cache.clear();

        writeAheadLog.appendClear();
    }

    public int capacity() {

        return cache.capacity();
    }

    private void validateKey(String key) {

        if (key == null || key.isBlank()) {

            throw new IllegalArgumentException(
                    "Key cannot be empty"
            );
        }
    }

    private void validateValue(String value) {

        if (value == null) {

            throw new IllegalArgumentException(
                    "Value cannot be null"
            );
        }
    }
}