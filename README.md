# Java Redis Server

A multithreaded, in-memory key-value store (Redis clone) built from scratch in pure Java. It supports concurrent TCP client connections, 16-segment partitioned caching, O(1) LRU eviction, and active TTL expiration via a background daemon thread.

## Key Features

* **Multithreaded TCP Server (`RedisServer` & `ClientHandler`):** Accepts incoming TCP socket connections and handles each client on a dedicated worker thread.
* **16-Segment Lock-Striping (`ConcurrentCache`):** Partitions the keyspace across 16 independent `LRUSegment` instances using key hashing (`Math.abs(key.hashCode()) % 16`) to reduce lock contention under concurrent access.
* **O(1) LRU Eviction (`LRUSegment`):** Combines a `HashMap` with a custom Doubly Linked List (`head`/`tail`) to achieve constant-time `GET`, `SET`, and Least Recently Used (LRU) eviction per segment.
* **Thread Safety:** Synchronizes segment-level operations using `ReentrantReadWriteLock`.
* **Active TTL Expiration:** Tracks key expirations in a Min-Heap (`PriorityQueue`) ordered by expiry timestamp, cleaned up every 1 second by a background daemon sweeper thread.

## Supported Commands

| Command | Description | Example | Response |
| :--- | :--- | :--- | :--- |
| `SET <key> <value>` | Store a key-value pair | `SET name shubham` | `OK` |
| `SET <key> <value> <ttl>` | Store a key-value pair with TTL (in seconds) | `SET session abc 60` | `OK` |
| `GET <key>` | Retrieve the value for a key | `GET name` | `shubham` (or `NIL` if not found) |

## Architecture Overview

```text
Client (TCP) ──▶ RedisServer (ServerSocket)
                      │
                      ▼ (Thread per client)
                ClientHandler ──▶ CommandParser
                                        │
                                        ▼
                                 ConcurrentCache
                                 ├── 16x LRUSegment (HashMap + DLL + ReentrantReadWriteLock)
                                 ├── Min-Heap PriorityQueue (TTL Tracking)
                                 └── Background Daemon Sweeper Thread (1s interval)
