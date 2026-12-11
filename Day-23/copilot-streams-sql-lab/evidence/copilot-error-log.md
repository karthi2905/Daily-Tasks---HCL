# Day 23 — Copilot Error Log & Corrected Versions

Every Copilot-generated snippet was executed against the deterministic test dataset (`KnownTestDataset` / `sql/01_schema_and_seed.sql`). Below is the complete defect log and verified remediation for all 6 deliverables.

---

## Part 1: Java Stream Pipelines (`CopilotInitialStreams` $\to$ `VerifiedStreamPipelines`)

### Error Log #1 (`SP-1`: Net Completed Revenue by Category)
- **Copilot Initial Code**: `CopilotInitialStreams.revenueByCategoryInitial`
- **Observed Failure on Test Dataset**:
  - Returned `{Electronics=2360.00, Furniture=900.00, Peripherals=450.00}` instead of `{Electronics=1260.00, Furniture=900.00, Peripherals=200.00}`.
- **Root Causes Logged**:
  1. Missing `.filter(o -> o.status() == OrderStatus.COMPLETED)` caused `CANCELLED` (`ORD-04`), `REFUNDED` (`ORD-06`), and `PENDING` (`ORD-08`) orders to be included.
  2. Subtracted `o.discountPct()` as a flat currency amount (`unitPrice * qty - discountPct`) instead of applying percentage multiplier `(1 - discountPct / 100)`.
  3. Default `Collectors.groupingBy` returned an unsorted `HashMap` instead of descending revenue order.
- **Corrected Version (`VerifiedStreamPipelines.revenueByCategory`)**:
  - Filters `OrderStatus.COMPLETED`, sums `OrderRecord::netAmount`, and collects sorted entries into a `LinkedHashMap`.

### Error Log #2 (`SP-2`: Latest Completed Order per Customer)
- **Copilot Initial Code**: `CopilotInitialStreams.latestCompletedOrderByCustomerCopilot2Arg`
- **Observed Failure on Test Dataset**:
  - Threw **`java.lang.IllegalStateException: Duplicate key CUST-101`** at runtime.
- **Root Cause Logged**:
  - Used the 2-argument `Collectors.toMap(OrderRecord::customerId, Function.identity())` without a merge `BinaryOperator`, which crashes whenever a customer has more than one completed order (`CUST-101` has `ORD-01`, `ORD-02`, `ORD-07`).
- **Corrected Version (`VerifiedStreamPipelines.latestCompletedOrderByCustomer`)**:
  - Uses 4-argument `Collectors.toMap(..., BinaryOperator.maxBy(Comparator.comparing(OrderRecord::orderDate).thenComparing(OrderRecord::orderId)), TreeMap::new)`.

### Error Log #3 (`SP-3`: Top-N VIP Customers by Average Completed Order Value)
- **Copilot Initial Code**: `CopilotInitialStreams.topVipCustomersInitial`
- **Observed Failure on Test Dataset**:
  - Returned `[CUST-101=200.00(orders=1,units=2), CUST-103=600.00(orders=1,units=2)]` instead of `[CUST-103=600.00(orders=1,units=2), CUST-101=466.67(orders=3,units=4)]`.
- **Root Causes Logged**:
  1. Applied `.filter(o -> o.quantity() >= 2)` **before** grouping, discarding `ORD-01` (`qty=1`, `900.00`) and `ORD-07` (`qty=1`, `300.00`) for `CUST-101` instead of checking total units `>= 2` **after** grouping per customer.
  2. Sorted ascending (`Comparator.comparing(...)`) instead of descending (`Comparator.reverseOrder()`).
- **Corrected Version (`VerifiedStreamPipelines.topVipCustomers`)**:
  - Groups VIP completed orders by `customerId`, aggregates `totalUnits` and `averageOrderValue`, filters `totalUnits >= 2` post-aggregation, and sorts descending before `.limit(limit)`.

---

## Part 2: SQL Reports (`sql/02_copilot_initial_sql.sql` $\to$ `sql/03_corrected_sql_reports.sql`)

### Error Log #4 (`SQL-1`: Customer Lifetime Spend Report)
- **Copilot Initial SQL**: Query 1 in `sql/02_copilot_initial_sql.sql`
- **Observed Failure on Test Dataset**:
  - Returned only **3 rows** (omitting `104 Sneha Iyer`) and inflated `101 Aarav Mehta` to `completed_orders = 3` and `shipping_total = 125.00` (`grand_total = 1525.00` instead of `1475.00`).
- **Root Causes Logged**:
  1. Used `INNER JOIN` + `WHERE o.status = 'COMPLETED'`, dropping zero-order customers.
  2. Joined `orders` directly to `order_items` before aggregating `shipping_fee`, causing a **many-to-one fan-out** on order `1001` (2 items $\to$ `shipping_fee = 50.00` counted twice = `100.00`, `COUNT(o.order_id)` inflated to `3`).
- **Corrected Version (`sql/03_corrected_sql_reports.sql`, Query 1)**:
  - Pre-aggregates `order_items` per `order_id` in CTE `order_item_totals`, uses `LEFT JOIN orders ... AND o.status = 'COMPLETED'`, and wraps sums with `COALESCE(..., 0.00)`.

### Error Log #5 (`SQL-2`: Category Revenue & Percentage Share)
- **Copilot Initial SQL**: Query 2 in `sql/02_copilot_initial_sql.sql`
- **Observed Failure on Test Dataset**:
  - Failed execution in H2 `MODE=MySQL` with SQL error: **`Invalid use of aggregate function "SUM((oi.quantity * oi.unit_price) * (1 - (oi.discount_pct / 100.0)))"`**.
- **Root Cause Logged**:
  - Attempted `SUM(SUM(...))` inside the same `GROUP BY` query block without a window clause or CTE.
- **Corrected Version (`sql/03_corrected_sql_reports.sql`, Query 2)**:
  - Aggregates category revenue in CTE `category_sales`, then computes share using window function `SUM(net_revenue) OVER ()`.

### Error Log #6 (`SQL-3`: Products Above Average Completed Product Revenue)
- **Copilot Initial SQL**: Query 3 in `sql/02_copilot_initial_sql.sql`
- **Observed Failure on Test Dataset**:
  - Failed execution in H2 `MODE=MySQL` with SQL error: **`Invalid use of aggregate function "SUM((oi.quantity * oi.unit_price) * (1 - (oi.discount_pct / 100.0)))"`** inside the `WHERE` clause.
- **Root Causes Logged**:
  1. Placed `SUM(...) > (...)` inside `WHERE` instead of filtering post-aggregation (`HAVING` / CTE).
  2. Subquery computed `AVG` over individual line items rather than per-product total revenue (`590.00`).
- **Corrected Version (`sql/03_corrected_sql_reports.sql`, Query 3)**:
  - Computes per-product totals in CTE `product_sales`, then filters `WHERE product_revenue > (SELECT AVG(product_revenue) FROM product_sales)`.
