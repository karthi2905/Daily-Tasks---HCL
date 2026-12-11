# Day 23 — Written Requirements & Copilot Prompts

## 1. Domain & Shared Test Dataset Specification
All 6 tasks operate on the **TechNova Order Analytics** domain (`4` customers, `5` products, `8` stream order lines / `6` normalized orders with `7` line items). Every calculation is hand-computed below as the **Known-Answer Oracle**:

| Order | Customer | Tier | Category | Product | Qty | Unit Price | Discount | Status | Date | Net Line Total |
|---|---|---|---|---|---:|---:|---:|---|---|---:|
| `ORD-01` | `CUST-101` (Aarav Mehta) | `VIP` | `Electronics` | `Laptop Pro 15` | 1 | 1000.00 | 10% | `COMPLETED` | 2026-11-01 | **900.00** |
| `ORD-02` | `CUST-101` (Aarav Mehta) | `VIP` | `Peripherals` | `Mechanical Keyboard` | 2 | 100.00 | 0% | `COMPLETED` | 2026-11-03 | **200.00** |
| `ORD-03` | `CUST-102` (Diya Nair) | `REGULAR` | `Electronics` | `4K Monitor` | 1 | 400.00 | 10% | `COMPLETED` | 2026-11-04 | **360.00** |
| `ORD-04` | `CUST-102` (Diya Nair) | `REGULAR` | `Peripherals` | `USB-C Hub` | 3 | 50.00 | 0% | `CANCELLED` | 2026-11-05 | 150.00 *(excluded)* |
| `ORD-05` | `CUST-103` (Rohan Verma) | `VIP` | `Furniture` | `Ergo Chair` | 2 | 300.00 | 0% | `COMPLETED` | 2026-11-06 | **600.00** |
| `ORD-06` | `CUST-103` (Rohan Verma) | `VIP` | `Electronics` | `Laptop Pro 15` | 1 | 1000.00 | 20% | `REFUNDED` | 2026-11-07 | 800.00 *(excluded)* |
| `ORD-07` | `CUST-101` (Aarav Mehta) | `VIP` | `Furniture` | `Ergo Chair` | 1 | 300.00 | 0% | `COMPLETED` | 2026-11-08 | **300.00** |
| `ORD-08` | `CUST-102` (Diya Nair) | `REGULAR` | `Peripherals` | `Mechanical Keyboard` | 1 | 100.00 | 0% | `PENDING` | 2026-11-09 | 100.00 *(excluded)* |

In the relational SQL schema (`sql/01_schema_and_seed.sql`):
- Customer `104` (**Sneha Iyer**, `REGULAR`, `Chennai`) has **0 orders**.
- Order `1001` (`CUST-101`, `COMPLETED`, `2026-11-01`, `shipping_fee = 50.00`) contains **2 line items** (`ORD-01` + `ORD-02`), while `1002` (`CUST-101`, `COMPLETED`, `shipping_fee = 25.00`) contains `ORD-07`.

---

## 2. Written Requirements & Prompts Sent to Copilot

### Stream Pipeline 1 (`SP-1`): Net Completed Revenue by Category
- **Written Requirement**:
  > Compute the total net revenue (`quantity * unitPrice * (1 - discountPct / 100)`) grouped by `category` for `COMPLETED` orders only. Use `BigDecimal` rounded to 2 decimal places (`HALF_UP`), and return a `Map<String, BigDecimal>` ordered by revenue descending (ties broken alphabetically by category).
- **Prompt to Copilot**:
  > *"Write a Java Stream method `revenueByCategory(List<OrderRecord> orders)` returning `Map<String, BigDecimal>` with net revenue per category sorted descending by revenue."*
- **Known Answer**:
  - `Electronics`: `900.00 + 360.00 = 1260.00`
  - `Furniture`: `600.00 + 300.00 = 900.00`
  - `Peripherals`: `200.00`

### Stream Pipeline 2 (`SP-2`): Customer Latest Completed Order Lookup Map
- **Written Requirement**:
  > Build a `Map<String, OrderRecord>` mapping each `customerId` to their most recent `COMPLETED` order by `orderDate`, with keys sorted ascending by `customerId`.
- **Prompt to Copilot**:
  > *"Write a Java Stream method `latestCompletedOrderByCustomer(List<OrderRecord> orders)` returning a sorted map of customerId to their latest completed OrderRecord."*
- **Known Answer**:
  - `CUST-101` $\to$ `ORD-07` (`2026-11-08`)
  - `CUST-102` $\to$ `ORD-03` (`2026-11-04`)
  - `CUST-103` $\to$ `ORD-05` (`2026-11-06`)

### Stream Pipeline 3 (`SP-3`): Top-N VIP Customers by Average Completed Order Value
- **Written Requirement**:
  > For `VIP` customers whose **total completed units across all completed orders** is at least `2`, compute their average completed order value (`BigDecimal`, scale `2`, `HALF_UP`) and return the top `N` sorted by average order value descending.
- **Prompt to Copilot**:
  > *"Write a Java Stream method `topVipCustomers(List<OrderRecord> orders, int limit)` returning the top N VIP customers with at least 2 units purchased, ranked by average completed order value."*
- **Known Answer (`limit = 2`)**:
  1. `CUST-103` (`Rohan Verma`): `1` completed order, `2` units, avg = **`600.00`**
  2. `CUST-101` (`Aarav Mehta`): `3` completed orders (`900.00 + 200.00 + 300.00 = 1400.00`), `4` units, avg = **`466.67`**

---

### SQL Report 1 (`SQL-1`): Customer Lifetime Spend Report
- **Written Requirement**:
  > List **every customer** (`customer_id`, `customer_name`, `tier`), their `completed_orders` count, `items_spend` (sum of completed line item net totals), `shipping_total` (sum of `shipping_fee` across completed orders, **counted once per order**), and `grand_total` (`items_spend + shipping_total`), returning `0` / `0.00` for customers with zero completed orders, sorted by `grand_total DESC, customer_id ASC`.
- **Known Answer**:
  - `101 | Aarav Mehta | VIP`: `2` orders, `1400.00` items, `75.00` shipping, `1475.00` grand total
  - `103 | Rohan Verma | VIP`: `1` order, `600.00` items, `40.00` shipping, `640.00` grand total
  - `102 | Diya Nair | REGULAR`: `1` order, `360.00` items, `30.00` shipping, `390.00` grand total
  - `104 | Sneha Iyer | REGULAR`: `0` orders, `0.00` items, `0.00` shipping, `0.00` grand total

### SQL Report 2 (`SQL-2`): Category Revenue & Percentage Share
- **Written Requirement**:
  > Report each product `category`, `units_sold`, `net_revenue` (completed order items only, after `discount_pct`), and `revenue_share_pct` (percentage of total completed item revenue rounded to 2 decimal places), ordered by `net_revenue DESC, category ASC`.
- **Known Answer**:
  - `Electronics`: `2` units, `1260.00`, `53.39%`
  - `Furniture`: `3` units, `900.00`, `38.14%`
  - `Peripherals`: `2` units, `200.00`, `8.47%`

### SQL Report 3 (`SQL-3`): Products Above Average Completed Product Revenue
- **Written Requirement**:
  > Return products (`product_id`, `product_name`, `category`, `total_units`, `product_revenue`) whose total completed net revenue is strictly greater than the average completed net revenue across all sold products, ordered by `product_revenue DESC, product_id ASC`.
- **Known Answer**:
  - Sold products average = `(900.00 + 200.00 + 360.00 + 900.00) / 4 = 590.00`
  - Qualifying (`> 590.00`):
    1. `1 | Laptop Pro 15 | Electronics | 1 | 900.00`
    2. `5 | Ergo Chair | Furniture | 3 | 900.00`
