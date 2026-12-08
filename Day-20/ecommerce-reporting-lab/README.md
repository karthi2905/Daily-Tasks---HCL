# Day 20 — E-Commerce Reporting Lab (Joins, `HAVING`, Self Join & `UNION`)

## 1. Objective
Answer **10 SQL reporting questions** over a normalized e-commerce sample database (`categories`, `suppliers`, `products`, `customers`, `employees`, `orders`, `order_items`), verified against H2 in `MODE=MySQL` with JUnit 5 tests.

---

## 2. Directory Structure

```text
Day-20/ecommerce-reporting-lab/
├── pom.xml                                                 # Maven POM (Java 17, H2 2.3.232 MySQL mode, JUnit 5)
├── run.bat                                                 # Console runner / Maven test runner
├── README.md                                               # Day 20 documentation
├── sample-output.png                                       # Terminal screenshot of all 10 reporting queries
├── .gitignore                                              # Ignores target/ and out/
├── sql/
│   ├── 01_schema_and_seed.sql                              # E-commerce DDL + seed data
│   └── 02_reporting_queries.sql                            # 10 SQL reporting questions
├── src/
│   └── com/technova/ecommerce/
│       └── EcommerceReportApp.java                         # Executes SQL scripts against H2 MODE=MySQL
└── test/
    └── com/technova/ecommerce/
        └── EcommerceReportTest.java                        # 6 JUnit 5 tests verifying all key reports
```

---

## 3. 10 Reporting Questions Answered

1. **Q1 — Customers with No Orders (`LEFT JOIN` + `IS NULL`)**: Identifies `Gautam Rao` and `Harini Menon`.
2. **Q2 — Revenue per Category (`JOIN` + `GROUP BY` + `SUM`)**: Ranks `Electronics` (`266,000.00`), `Furniture` (`110,000.00`), `Accessories`, `Software`, and `Peripherals` across fulfilled orders.
3. **Q3 — Categories with Average Order Value > `25,000.00` (`HAVING`)**: Filters to `Electronics` (`66,500.00`) and `Furniture` (`36,666.67`).
4. **Q4 — Employee–Manager Pairs (`SELF JOIN`)**: Maps all 6 employees to their direct manager (`TOP-LEVEL` for `Vikram Sen`).
5. **Q5 — Full List of Products and Suppliers (`UNION`)**: Combines 10 `PRODUCT` rows and 4 `SUPPLIER` rows into a unified 14-row catalog directory.
6. **Q6 — Customer Lifetime Order Count & Spend (`LEFT JOIN` + `COALESCE`)**: Computes order totals per customer including zero-spend accounts.
7. **Q7 — Products Never Ordered (`LEFT JOIN` + `IS NULL`)**: Flags unsold inventory (`Smart Conference Webcam`).
8. **Q8 — Top 3 Best-Selling Products (`ORDER BY` + `LIMIT 3`)**: Lists `ProBook 16 Laptop`, `UltraView 27 4K Monitor`, and `ErgoMesh Executive Chair`.
9. **Q9 — Supplier Performance (`LEFT JOIN` + `GROUP BY`)**: Summarizes SKU counts and revenue per supplier.
10. **Q10 — Orders Breakdown by City & Status (`GROUP BY`)**: Groups order count and gross amount across customer cities and statuses.

---

## 4. Running & Testing

```powershell
# Run JUnit 5 verification tests
mvn test

# Run all 10 e-commerce reporting queries
mvn -q compile exec:java
```

Or via batch script:
```cmd
run.bat
run.bat --test
```

- **Test Results (`mvn test`)**: 6 tests run, 0 failures, 0 errors, 0 skipped (`BUILD SUCCESS`).
