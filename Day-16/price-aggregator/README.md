# Day 16 — Price Aggregator (`ExecutorService`, `CompletableFuture.allOf` & `exceptionally`)

## 1. Objective
Implement a concurrent **Price Aggregator** querying three simulated slow suppliers (each sleeping `1.2–1.8 s`) and compare execution strategies, latencies, and failure resilience:
- **Sequential Fetch**: Calls each supplier one after another on the main thread, accumulating total latency (`~4.5 s`).
- **`ExecutorService` + `Callable`**: Submits `Callable<PriceQuote>` tasks to a fixed thread pool and collects `Future<PriceQuote>` results concurrently (`~1.8 s`).
- **`CompletableFuture.allOf`**: Dispatches asynchronous `supplyAsync` tasks, waits via `CompletableFuture.allOf(...).join()`, and aggregates quotes concurrently (`~1.8 s`).
- **Fault Recovery with `exceptionally`**: Simulates one supplier failing with `SupplierTimeoutException` and recovers gracefully via `.exceptionally(...)` into a fallback `PriceQuote`, allowing the remaining healthy suppliers to produce the best offer without aborting the batch.

---

## 2. Directory Structure

```text
Day-16/price-aggregator/
├── pom.xml                                                 # Maven POM (Java 17 target, JUnit 5)
├── run.bat                                                 # Direct javac + app / Maven test runner
├── README.md                                               # Day 16 documentation & observed timings
├── .gitignore                                              # Ignores target/ and out/
├── src/
│   └── com/
│       └── technova/
│           └── priceaggregator/
│               ├── exception/
│               │   └── SupplierTimeoutException.java       # Simulated supplier failure exception
│               ├── model/
│               │   ├── PriceQuote.java                     # Record for valid & fallback quotes
│               │   └── AggregationResult.java              # Mode, quotes, bestValidQuote & elapsedMs
│               ├── service/
│               │   ├── SupplierClient.java                 # Slow supplier simulator (1.2-1.8 s sleep)
│               │   └── PriceAggregatorService.java         # Sequential, ExecutorService & CompletableFuture
│               └── app/
│                   └── PriceAggregatorApplication.java     # Console benchmark & timing comparison
└── test/
    └── com/
        └── technova/
            └── priceaggregator/
                └── PriceAggregatorTest.java                # 5 JUnit 5 tests for concurrency & fallback
```

---

## 3. Running & Testing

```powershell
# Run all 5 JUnit 5 tests
mvn test

# Run the console Price Aggregator and timing comparison
mvn exec:java
```

Or via batch script:
```cmd
run.bat
run.bat --test
```

---

## 4. Observed Timing Comparison (`LAPTOP-PRO-16`)

Simulated supplier latencies: `AlphaCloud` (`1200 ms`, `\$1249.00`), `BetaTech` (`1500 ms`, `\$1189.50`), `GammaSupply` (`1800 ms`, `\$1215.00`; fails at `1300 ms` in degraded run).

| Execution Mode | Elapsed (ms) | Speedup | Best Valid Offer |
|---|---:|---:|---|
| **Sequential** | `4508 ms` | `1.00x` | `BetaTech` (`\$1189.50`) |
| **`ExecutorService` + `Callable`** | `1810 ms` | `2.49x` | `BetaTech` (`\$1189.50`) |
| **`CompletableFuture.allOf`** | `1812 ms` | `2.49x` | `BetaTech` (`\$1189.50`) |
| **`CompletableFuture.allOf` + `exceptionally`** | `1501 ms` | `3.00x` | `BetaTech` (`\$1189.50`, `GammaSupply` fallback) |

- **Test Results (`mvn test`)**: 5 tests run, 0 failures, 0 errors, 0 skipped.
