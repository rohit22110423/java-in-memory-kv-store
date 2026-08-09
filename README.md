# Java In-Memory Key-Value Store

A lightweight Redis-inspired key-value store built from scratch using Java.

The project provides a custom TCP networking layer, concurrent request
processing, thread-safe in-memory storage, LRU eviction, and disk-based
write-ahead logging for persistence.

## Features

- Custom TCP server
- Multiple concurrent clients
- Thread-pool based request processing
- Thread-safe storage
- LRU eviction policy
- Write-ahead logging
- Disk persistence
- Automatic recovery after restart
- SET / GET / DELETE operations
- EXISTS operation
- CLEAR operation
- Concurrent benchmark client
- JUnit tests

## Tech Stack

- Java 17+
- Java Socket API
- ExecutorService
- Concurrent data structures
- LinkedHashMap
- Maven
- JUnit 5

## Architecture

```text
                    TCP Clients
                         |
                         v
                 +---------------+
                 |  TCP Server   |
                 +-------+-------+
                         |
                         v
                 +---------------+
                 |  Thread Pool  |
                 +-------+-------+
                         |
                         v
                 +---------------+
                 | ClientHandler |
                 +-------+-------+
                         |
                         v
                 +---------------+
                 |Command Parser |
                 +-------+-------+
                         |
                         v
                 +---------------+
                 | Storage Engine|
                 +-------+-------+
                         |
                 +-------+-------+
                 |               |
                 v               v
            +---------+     +-----------+
            | LRU     |     | Write     |
            | Cache   |     | Ahead Log |
            +---------+     +-----------+
                                |
                                v
                           Disk Storage