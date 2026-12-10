# Day 21 — E-Commerce Constraints, Composite Index (`EXPLAIN`), View & Cascading Deletes

## 1. Objective
Extend Day 20's e-commerce database with **explicit relational constraints**, **composite index performance analysis (`EXPLAIN ANALYZE`)**, a **reporting view**, and **cascading deletes (`ON DELETE CASCADE`)**, verified in H2 `MODE=MySQL` with JUnit 5 tests.

---

## 2. Features & Observed Results

### 1. Explicit Constraints & Bad-Data Rejection Proofs (`sql/01_schema_with_constraints.sql`)
- **`PRIMARY KEY`**: Rejects duplicate `customer_id = 201` (`SQLState=23505`).
- **`UNIQUE`**: Rejects duplicate `email = 'aarav@client.in'` (`SQLState=23505`).
- **`NOT NULL`**: Rejects `NULL` `product_name` (`SQLState=23502`).
- **`CHECK`**: Rejects negative `unit_price = -50.00` (`chk_product_price`), invalid order status `'ARCHIVED'` (`chk_order_status`), and malformed email `'bad-email'` (`chk_customer_email`) (`SQLState=23513`).
- **`FOREIGN KEY`**: Rejects order referencing missing `customer_id = 999` (`fk_ord_customer`, `SQLState=23506`).

### 2. Composite Index & `EXPLAIN ANALYZE` Before/After (`idx_orders_status_date`)
Evaluated across **2,007 orders** for:
```sql
SELECT order_id, customer_id, order_date, status
FROM orders
WHERE status = 'COMPLETED' AND order_date BETWEEN '2026-02-01' AND '2026-02-05';
```
- **BEFORE Index**: `public.orders.tableScan` — **`scanCount: 2008`**
- **AFTER `CREATE INDEX idx_orders_status_date ON orders (status, order_date)`**: Index range scan on `public.idx_orders_status_date` — **`scanCount: 13`** (**154x fewer rows scanned**)

### 3. Reporting View (`vw_category_sales_summary`)
Aggregates fulfilled (`COMPLETED`/`SHIPPED`) order counts, units sold, total revenue, and average line value per category (`Electronics`: `184,000.00`, `Furniture`: `86,000.00`, `Software`: `24,000.00`, `Accessories`: `15,100.00`, `Peripherals`: `6,500.00`).

### 4. Cascading Delete Test (`ON DELETE CASCADE`)
- `orders.customer_id` $\to$ `customers(customer_id) ON DELETE CASCADE`
- `order_items.order_id` $\to$ `orders(order_id) ON DELETE CASCADE`
- Deleting `customer_id = 202` (`Bhavya Nair`) automatically cascaded to remove all `335` child `orders` and both `order_items` for order `1002`.

---

## 3. Directory Structure

```text
Day-21/ecommerce-constraints-indexing/
├── pom.xml                                                 # Maven POM (Java 17, H2 2.3.232 MySQL mode, JUnit 5)
├── run.bat                                                 # Console runner / Maven test runner
├── README.md                                               # Day 21 documentation & observed results
├── sample-output.png                                       # Terminal screenshot of all 4 sections
├── .gitignore                                              # Ignores target/ and out/
├── sql/
│   ├── 01_schema_with_constraints.sql                      # Constrained DDL + ON DELETE CASCADE
│   ├── 02_seed_base_data.sql                               # Base seed rows
│   └── 03_index_and_view.sql                               # Composite index & reporting view
├── src/
│   └── com/technova/ecomadvanced/
│       └── EcommerceConstraintsApp.java                    # Runs constraint proofs, EXPLAIN, view & cascade
└── test/
    └── com/technova/ecomadvanced/
        └── EcommerceConstraintsTest.java                   # 4 JUnit 5 tests verifying all requirements
```

---

## 4. Running & Testing

```powershell
# Run JUnit 5 verification tests
mvn test

# Run constraints, EXPLAIN before/after, view, and cascade demo
mvn -q compile exec:java
```

- **Test Results (`mvn test`)**: 4 tests run, 0 failures, 0 errors, 0 skipped (`BUILD SUCCESS`).
