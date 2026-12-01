# Day 14 — Sales Analytics: Java Streams, Collectors & Parallel Benchmark

## 1. Objective
Implement an enterprise **Sales Analytics** engine operating over a deterministic dataset of **1,000 sales orders**, demonstrating Java Streams & Collectors and empirically benchmarking sequential vs. parallel stream execution on a CPU-heavy `map` transformation:
- **Revenue by Category**: `Collectors.groupingBy(Order::getCategory, Collectors.summingDouble(Order::getTotalAmount))`
- **Top 3 Customers**: Customer revenue aggregation, descending comparator sorting, and `.limit(3)`
- **Orders Partitioned by Status**: `Collectors.partitioningBy(...)` splitting fulfilled vs. non-fulfilled orders (plus per-status breakdown via `Collectors.groupingBy`)
- **Average Basket Size**: Monetary average (`Collectors.averagingDouble`) and unit quantity average (`Collectors.averagingInt`)
- **Comma-Joined Product List**: Deduplicated, alphabetically sorted product catalog via `.distinct().sorted().collect(Collectors.joining(", "))`
- **Sequential vs. Parallel Benchmark**: Timing a stateless, CPU-intensive trigonometric/floating-point `mapToDouble` transform across 1,000 orders with JIT warmup and checksum verification

---

## 2. Directory Structure

```text
Day-14/sales-analytics/
├── pom.xml                                        # Maven POM (Java 17 target, JUnit 5)
├── run.bat                                        # Direct javac + app / Maven test runner
├── README.md                                      # Day 14 documentation & observed results
├── .gitignore                                     # Ignores target/ and out/
├── src/
│   └── com/
│       └── technova/
│           └── salesanalytics/
│               ├── model/
│               │   ├── Order.java                 # Immutable order entity with strict validation
│               │   └── OrderStatus.java           # COMPLETED, PENDING, CANCELLED enum
│               ├── util/
│               │   └── OrderDatasetGenerator.java # Deterministic Supplier<List<Order>> (1,000 orders)
│               ├── service/
│               │   └── SalesAnalyticsService.java # Streams analytics & parallel benchmark
│               └── app/
│                   └── SalesAnalyticsApplication.java # Formatted console report runner
└── test/
    └── com/
        └── technova/
            └── salesanalytics/
                └── SalesAnalyticsTest.java        # 8 JUnit 5 tests covering all metrics & edge cases
```

---

## 3. Running & Testing

```powershell
# Run all 8 JUnit 5 tests
mvn test

# Run the console analytics report and benchmark
mvn exec:java
```

Or via batch script:
```cmd
run.bat
run.bat --test
```

---

## 4. Observed Output (1,000 Orders, 16 CPU Cores)

- **Revenue by Category (`groupingBy` + `summingDouble`)**:
  - `Furniture`: \$703,771.00 (54.0%)
  - `Electronics`: \$251,296.50 (19.3%)
  - `Networking`: \$225,528.00 (17.3%)
  - `Peripherals`: \$100,025.00 (7.7%)
  - `Office Supplies`: \$21,495.50 (1.7%)
  - **Total**: \$1,302,116.00
- **Top 3 Customers**:
  1. `Nimbus Cloud Corp` (`CUST-003`) — \$184,061.50 (139 orders)
  2. `Apex Global Solutions` (`CUST-001`) — \$171,065.50 (136 orders)
  3. `Vanguard Robotics` (`CUST-002`) — \$145,599.50 (112 orders)
- **Orders Partitioned by Status (`partitioningBy`)**:
  - `Completed (true)`: 730 orders
  - `Non-Completed (false)`: 270 orders (`Pending`: 164, `Cancelled`: 106)
- **Average Basket Size**: \$1,302.12 / order, 3.50 units / order
- **Comma-Joined Product List**: 15 distinct sorted products joined with `", "`
- **Sequential vs. Parallel Benchmark** (1,000 orders × 4,000 math iterations/order, 2 warmup runs, 5 measured runs):
  - **Sequential Avg**: `237.46 ms` (checksum `9176.4099`)
  - **Parallel Avg**: `30.14 ms` (checksum `9176.4099`)
  - **Speedup**: **7.88x**
- **Test Results (`mvn test`)**: 8 tests run, 0 failures, 0 errors, 0 skipped.
