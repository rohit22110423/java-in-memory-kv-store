package com.rohit.kvstore.server;

import com.rohit.kvstore.persistence.WriteAheadLog;
import com.rohit.kvstore.protocol.CommandParser;
import com.rohit.kvstore.storage.InMemoryStore;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class KeyValueServer {

    private static final int PORT = 6379;

    private static final int CACHE_CAPACITY = 10_000;

    private static final int THREAD_POOL_SIZE = 200;

    private static final String WAL_FILE =
            "data/kvstore.log";

    private final InMemoryStore store;

    private final ExecutorService threadPool;

    public KeyValueServer() {

        WriteAheadLog wal =
                new WriteAheadLog(WAL_FILE);

        store =
                new InMemoryStore(
                        CACHE_CAPACITY,
                        wal
                );

        /*
         * Replay previous operations so that
         * data survives server restarts.
         *
         * We directly populate the cache
         * without writing those operations
         * back to the WAL.
         */
        wal.replay(
                (key, value) ->
                        storeFromRecovery(
                                key,
                                value
                        ),

                key ->
                        deleteFromRecovery(key),

                () ->
                        clearFromRecovery()
        );

        threadPool =
                Executors.newFixedThreadPool(
                        THREAD_POOL_SIZE
                );
    }

    /*
     * Recovery helpers.
     */
    private void storeFromRecovery(
            String key,
            String value
    ) {

        try {

            java.lang.reflect.Field field =
                    InMemoryStore.class
                            .getDeclaredField("cache");

            field.setAccessible(true);

            Object cache =
                    field.get(store);

            LRURecoveryHelper.put(
                    cache,
                    key,
                    value
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Recovery failed",
                    e
            );
        }
    }

    private void deleteFromRecovery(
            String key
    ) {

        try {

            java.lang.reflect.Field field =
                    InMemoryStore.class
                            .getDeclaredField("cache");

            field.setAccessible(true);

            Object cache =
                    field.get(store);

            LRURecoveryHelper.remove(
                    cache,
                    key
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Recovery failed",
                    e
            );
        }
    }

    private void clearFromRecovery() {

        try {

            java.lang.reflect.Field field =
                    InMemoryStore.class
                            .getDeclaredField("cache");

            field.setAccessible(true);

            Object cache =
                    field.get(store);

            LRURecoveryHelper.clear(cache);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Recovery failed",
                    e
            );
        }
    }

    public void start() {

        System.out.println(
                "================================="
        );

        System.out.println(
                "Java In-Memory Key-Value Store"
        );

        System.out.println(
                "================================="
        );

        System.out.println(
                "Port: " + PORT
        );

        System.out.println(
                "Cache Capacity: "
                        + CACHE_CAPACITY
        );

        System.out.println(
                "Thread Pool: "
                        + THREAD_POOL_SIZE
        );

        System.out.println(
                "Persistence: "
                        + WAL_FILE
        );

        System.out.println(
                "Server is ready..."
        );

        try (
                ServerSocket serverSocket =
                        new ServerSocket(PORT)
        ) {

            while (true) {

                Socket clientSocket =
                        serverSocket.accept();

                threadPool.submit(
                        new ClientHandler(
                                clientSocket,
                                store
                        )
                );
            }

        } catch (IOException e) {

            System.err.println(
                    "Server error: "
                            + e.getMessage()
            );

        } finally {

            threadPool.shutdown();
        }
    }

    public static void main(
            String[] args
    ) {

        KeyValueServer server =
                new KeyValueServer();

        server.start();
    }

    private static class ClientHandler
            implements Runnable {

        private final Socket socket;

        private final InMemoryStore store;

        ClientHandler(
                Socket socket,
                InMemoryStore store
        ) {

            this.socket = socket;
            this.store = store;
        }

        @Override
        public void run() {

            try (
                    BufferedReader reader =
                            new BufferedReader(
                                    new InputStreamReader(
                                            socket.getInputStream()
                                    )
                            );

                    PrintWriter writer =
                            new PrintWriter(
                                    socket.getOutputStream(),
                                    true
                            )
            ) {

                writer.println(
                        "WELCOME TO JAVA KEY-VALUE STORE"
                );

                writer.println(
                        "Type HELP for commands"
                );

                String command;

                while (
                        (command =
                                reader.readLine()) != null
                ) {

                    if (command
                            .equalsIgnoreCase("QUIT")) {

                        writer.println("BYE");

                        break;
                    }

                    String response =
                            execute(command);

                    writer.println(response);
                }

            } catch (IOException e) {

                System.err.println(
                        "Client error: "
                                + e.getMessage()
                );

            } finally {

                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }

        private String execute(
                String command
        ) {

            String[] parts =
                    CommandParser.parse(command);

            if (parts.length == 0) {

                return "ERROR Empty command";
            }

            String operation =
                    parts[0].toUpperCase();

            try {

                switch (operation) {

                    case "SET":

                        if (parts.length < 3) {

                            return
                                    "ERROR Usage: SET key value";
                        }

                        store.set(
                                parts[1],
                                parts[2]
                        );

                        return "OK";

                    case "GET":

                        if (parts.length != 2) {

                            return
                                    "ERROR Usage: GET key";
                        }

                        String value =
                                store.get(parts[1]);

                        return value == null
                                ? "NULL"
                                : value;

                    case "DELETE":

                        if (parts.length != 2) {

                            return
                                    "ERROR Usage: DELETE key";
                        }

                        return store.delete(parts[1])
                                ? "OK"
                                : "NOT_FOUND";

                    case "EXISTS":

                        if (parts.length != 2) {

                            return
                                    "ERROR Usage: EXISTS key";
                        }

                        return store.exists(parts[1])
                                ? "TRUE"
                                : "FALSE";

                    case "SIZE":

                        return String.valueOf(
                                store.size()
                        );

                    case "CAPACITY":

                        return String.valueOf(
                                store.capacity()
                        );

                    case "CLEAR":

                        store.clear();

                        return "OK";

                    case "HELP":

                        return """
                                SET key value
                                GET key
                                DELETE key
                                EXISTS key
                                SIZE
                                CAPACITY
                                CLEAR
                                HELP
                                QUIT
                                """;

                    default:

                        return
                                "ERROR Unknown command";
                }

            } catch (Exception e) {

                return "ERROR "
                        + e.getMessage();
            }
        }
    }

    /*
     * Small helper used only during startup
     * recovery.
     */
    private static class LRURecoveryHelper {

        static void put(
                Object cache,
                String key,
                String value
        ) {

            ((com.rohit.kvstore.storage.LRUCache)
                    cache)
                    .put(key, value);
        }

        static void remove(
                Object cache,
                String key
        ) {

            ((com.rohit.kvstore.storage.LRUCache)
                    cache)
                    .remove(key);
        }

        static void clear(
                Object cache
        ) {

            ((com.rohit.kvstore.storage.LRUCache)
                    cache)
                    .clear();
        }
    }
}