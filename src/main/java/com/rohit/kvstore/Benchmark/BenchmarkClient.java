package com.rohit.kvstore.Benchmark;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BenchmarkClient {

    private static final String HOST = "localhost";

    private static final int PORT = 6379;

    private static final int CLIENTS = 100;

    private static final int OPERATIONS_PER_CLIENT = 1000;

    public static void main(String[] args) throws Exception {

        System.out.println("Starting benchmark...");
        System.out.println("Clients: " + CLIENTS);
        System.out.println(
                "Operations per client: "
                        + OPERATIONS_PER_CLIENT
        );

        ExecutorService pool =
                Executors.newFixedThreadPool(
                        Math.min(CLIENTS, 200)
                );

        CountDownLatch startLatch =
                new CountDownLatch(1);

        CountDownLatch finishLatch =
                new CountDownLatch(CLIENTS);

        for (int clientId = 0;
             clientId < CLIENTS;
             clientId++) {

            final int id = clientId;

            pool.submit(() -> {

                try {

                    startLatch.await();

                    try (
                            Socket socket =
                                    new Socket(
                                            HOST,
                                            PORT
                                    );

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

                        reader.readLine();
                        reader.readLine();

                        for (
                                int i = 0;
                                i < OPERATIONS_PER_CLIENT;
                                i++
                        ) {

                            String key =
                                    "client"
                                            + id
                                            + "_key"
                                            + i;

                            writer.println(
                                    "SET "
                                            + key
                                            + " value"
                            );

                            reader.readLine();

                            writer.println(
                                    "GET "
                                            + key
                            );

                            reader.readLine();
                        }
                    }

                } catch (Exception e) {

                    System.err.println(
                            "Client "
                                    + id
                                    + " failed: "
                                    + e.getMessage()
                    );

                } finally {

                    finishLatch.countDown();
                }
            });
        }

        long benchmarkStart =
                System.nanoTime();

        startLatch.countDown();

        finishLatch.await();

        long benchmarkEnd =
                System.nanoTime();

        pool.shutdown();

        long totalOperations =
                (long) CLIENTS
                        * OPERATIONS_PER_CLIENT
                        * 2;

        double seconds =
                (benchmarkEnd
                        - benchmarkStart)
                        / 1_000_000_000.0;

        double throughput =
                totalOperations
                        / seconds;

        System.out.println();

        System.out.println(
                "======================================"
        );

        System.out.println(
                "         BENCHMARK RESULTS"
        );

        System.out.println(
                "======================================"
        );

        System.out.println(
                "Concurrent clients : "
                        + CLIENTS
        );

        System.out.println(
                "Operations/client  : "
                        + OPERATIONS_PER_CLIENT
        );

        System.out.println(
                "Total operations   : "
                        + totalOperations
        );

        System.out.printf(
                "Execution time     : %.3f seconds%n",
                seconds
        );

        System.out.printf(
                "Throughput         : %.2f ops/sec%n",
                throughput
        );

        System.out.println(
                "======================================"
        );
    }
}