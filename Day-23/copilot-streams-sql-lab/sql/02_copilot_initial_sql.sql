-- Day 23: Copilot Initial SQL Queries (LOGGED ERRORS)
-- These queries preserve Copilot's initial flawed outputs prior to verification.

-- [BUGGY SQL-1] Customer Lifetime Spend Report
-- Errors:
--   1. INNER JOIN + WHERE status = 'COMPLETED' drops Sneha Iyer (customer_id 104) with 0 orders.
--   2. Fan-out join with order_items double-counts order 1001's shipping_fee (50.00 x 2 = 100.00)
--      and inflates completed_orders count for Aarav (3 instead of 2).
SELECT
    c.customer_id,
    c.customer_name,
    c.tier,
    COUNT(o.order_id) AS completed_orders,
    SUM(oi.quantity * oi.unit_price * (1 - oi.discount_pct / 100.0)) AS items_spend,
    SUM(o.shipping_fee) AS shipping_total,
    SUM(oi.quantity * oi.unit_price * (1 - oi.discount_pct / 100.0)) + SUM(o.shipping_fee) AS grand_total
FROM customers c
INNER JOIN orders o ON c.customer_id = o.customer_id
INNER JOIN order_items oi ON o.order_id = oi.order_id
WHERE o.status = 'COMPLETED'
GROUP BY c.customer_id, c.customer_name, c.tier
ORDER BY grand_total DESC, c.customer_id ASC;

-- [BUGGY SQL-2] Category Revenue & Percentage Share
-- Error:
--   Uses nested aggregate SUM(SUM(...)) instead of a window function or CTE,
--   causing an immediate SQL syntax/execution error.
SELECT
    p.category,
    SUM(oi.quantity) AS units_sold,
    ROUND(SUM(oi.quantity * oi.unit_price * (1 - oi.discount_pct / 100.0)), 2) AS net_revenue,
    ROUND(
        SUM(oi.quantity * oi.unit_price * (1 - oi.discount_pct / 100.0)) * 100.0
        / SUM(SUM(oi.quantity * oi.unit_price * (1 - oi.discount_pct / 100.0))),
        2
    ) AS revenue_share_pct
FROM order_items oi
JOIN orders o ON oi.order_id = o.order_id
JOIN products p ON oi.product_id = p.product_id
WHERE o.status = 'COMPLETED'
GROUP BY p.category
ORDER BY net_revenue DESC;

-- [BUGGY SQL-3] High-Value Products Above Average Completed Revenue
-- Error:
--   Places aggregate SUM(...) inside WHERE clause instead of HAVING / CTE,
--   triggering "Aggregate function not allowed in WHERE clause".
SELECT
    p.product_id,
    p.product_name,
    p.category,
    SUM(oi.quantity) AS total_units,
    ROUND(SUM(oi.quantity * oi.unit_price * (1 - oi.discount_pct / 100.0)), 2) AS product_revenue
FROM products p
JOIN order_items oi ON p.product_id = oi.product_id
JOIN orders o ON oi.order_id = o.order_id
WHERE o.status = 'COMPLETED'
  AND SUM(oi.quantity * oi.unit_price * (1 - oi.discount_pct / 100.0)) > (
      SELECT AVG(oi2.quantity * oi2.unit_price * (1 - oi2.discount_pct / 100.0))
      FROM order_items oi2
      JOIN orders o2 ON oi2.order_id = o2.order_id
      WHERE o2.status = 'COMPLETED'
  )
GROUP BY p.product_id, p.product_name, p.category
ORDER BY product_revenue DESC, p.product_id ASC;
