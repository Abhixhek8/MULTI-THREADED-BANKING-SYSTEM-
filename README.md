# MultiThreaded Banking System

A production-style Java console application simulating a banking system with high concurrency.

## Features
- Core Banking: Deposit, withdraw, and transfer functionalities.
- Thread Safety: Employs `ReentrantLock` with strict lock ordering to prevent deadlocks during transfers.
- Asynchronous Audit Logging: Background thread logs all transactions to `logs/transactions.log` using a `BlockingQueue`.
- High Concurrency Simulation: Capable of processing 1000+ random transactions concurrently across 50+ accounts.
- Background Tasks: A `ScheduledExecutorService` applies interest periodically.
- CLI Interface: Interactive menu to run simulations, view analytics, and check account statements.
- JUnit 5 Tests: Covers core logic and concurrent scenarios.

## Tech Stack
- Core Java 17
- Maven
- Concurrency APIs: `ExecutorService`, `ReentrantLock`, `BlockingQueue`, `CountDownLatch`
- JUnit 5 for Testing

## How to Run
1. Ensure you have Java 17 and Maven installed.
2. Build the project:
   ```bash
   mvn clean install
   ```
3. Run the tests:
   ```bash
   mvn test
   ```
4. Run the application:
   ```bash
   mvn exec:java
   ```

## Sample Output
```
======================================
  MultiThreaded Banking System  
======================================
Initialized 50 accounts.

--- CLI Menu ---
1. Run Transaction Simulation (2000 txns)
2. View Analytics Dashboard
3. Print Account Statement
4. Exit
Select an option: 1
Starting simulation with 2000 transactions...
Simulation completed in 1500 ms

--- CLI Menu ---
...
```
