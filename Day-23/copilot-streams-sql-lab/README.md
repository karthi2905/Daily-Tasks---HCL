# Day 23 — Copilot Stream Pipelines & SQL Reports Verification Lab

## 1. Objective
Generate **3 Java Stream pipelines** and **3 SQL reports** from written business requirements via Copilot, verify every deliverable against a **deterministic known-answer test dataset**, log all defects produced by Copilot's initial outputs, and validate the corrected implementations via JUnit 5 and H2 (`MODE=MySQL`).

---

## 2. Verification Summary (6 / 6 Defects Logged & Fixed)

| ID | Task | Copilot Initial Error | Corrected Implementation | Known Answer Verified |
|---|---|---|---|---|
| **SP-1** | Net Completed Revenue by Category | Missed `COMPLETED` filter, subtracted flat discount, unsorted `HashMap` | Filter `COMPLETED`, `OrderRecord::netAmount`, descending `LinkedHashMap` | `Electronics=1260.00`, `Furniture=900.00`, `Peripherals=200.00` |
| **SP-2** | Latest Completed Order per Customer | 2-arg `Collectors.toMap` threw `IllegalStateException` on `CUST-101` | 4-arg `toMap` with `BinaryOperator.maxBy` & `TreeMap` | `CUST-101->ORD-07`, `CUST-102->ORD-03`, `CUST-103->ORD-05` |
| **SP-3** | Top-2 VIP Avg Order Value (`units >= 2`) | Filtered `qty >= 2` per order (dropped `ORD-01`, `ORD-07`) & ascending sort | Post-grouping `totalUnits >= 2`, `BigDecimal` avg, descending sort | `CUST-103=600.00`, `CUST-101=466.67` |
| **SQL-1** | Customer Lifetime Spend Report | `INNER JOIN` dropped `104`; fan-out double-counted order `1001` shipping | `order_item_totals` CTE + `LEFT JOIN ... AND status='COMPLETED'` | `101=1475.00`, `103=640.00`, `102=390.00`, `104=0.00` |
| **SQL-2** | Category Revenue & Share % | Nested aggregate `SUM(SUM(...))` caused SQL execution failure | `category_sales` CTE + `SUM(net_revenue) OVER ()` | `Electronics=53.39%`, `Furniture=38.14%`, `Peripherals=8.47%` |
| **SQL-3** | Above-Average Completed Products | Aggregate `SUM(...)` inside `WHERE` + item-level `AVG` mismatch | `product_sales` CTE + `(SELECT AVG(product_revenue) FROM product_sales)` | `1: Laptop Pro 15 (900.00)`, `5: Ergo Chair (900.00)` |

---

## 3. Directory Structure

```text
Day-23/copilot-streams-sql-lab/
├── pom.xml                                            # Maven POM (Java 17, H2 2.3.232 MySQL mode, JUnit 5)
├── run.bat                                            # Console runner / Maven test runner
├── README.md                                          # Day 23 documentation & verification summary
├── sample-output.png                                  # Terminal execution screenshot
├── .gitignore                                         # Ignores target/ and out/
├── evidence/
│   ├── written-requirements-and-prompts.md            # Requirements, prompts & hand-computed oracle
│   └── copilot-error-log.md                           # Detailed Copilot error log & corrected versions
├── sql/
│   ├── 01_schema_and_seed.sql                         # 4-table schema + deterministic seed dataset
│   ├── 02_copilot_initial_sql.sql                     # Initial Copilot SQL queries (logged defects)
│   └── 03_corrected_sql_reports.sql                   # Corrected & verified SQL reports
├── src/com/technova/copilotlab/
│   ├── model/                                         # CustomerTier, OrderStatus, OrderRecord, VipAverageResult
│   ├── data/KnownTestDataset.java                     # Deterministic dataset & expected ground truth
│   ├── streams/CopilotInitialStreams.java             # Preserved buggy Copilot Stream attempts
│   ├── streams/VerifiedStreamPipelines.java           # Corrected & verified Stream pipelines
│   ├── sql/SqlReportRunner.java                       # H2 MODE=MySQL SQL script & query runner
│   └── app/CopilotVerificationApp.java                # Console runner printing error log & PASS results
└── test/com/technova/copilotlab/
    └── CopilotVerificationTest.java                   # 6 JUnit 5 tests (reproduces bugs + verifies fixes)
```

---

## 4. Running & Testing

```powershell
# Run all 6 JUnit 5 verification tests
mvn test

# Run the full console verification report
mvn -q compile exec:java
```

Or via batch script:
```cmd
run.bat
run.bat --test
```
