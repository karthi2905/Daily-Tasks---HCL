-- Day 23: Corrected & Verified SQL Reports

-- [CORRECTED SQL-1] Customer Lifetime Spend Report (All Customers, Zero Fan-Out)
WITH order_item_totals AS (
    SELECT
        order_id,
        CAST(SUM(quantity * unit_price * (1 - discount_pct / 100.0)) AS DECIMAL(12, 2)) AS items_total
    FROM order_items
    GROUP BY order_id
)
SELECT
    c.customer_id,
    c.customer_name,
    c.tier,
    COUNT(o.order_id) AS completed_orders,
    CAST(COALESCE(SUM(oit.items_total), 0.00) AS DECIMAL(12, 2)) AS items_spend,
    CAST(COALESCE(SUM(o.shipping_fee), 0.00) AS DECIMAL(12, 2)) AS shipping_total,
    CAST(COALESCE(SUM(oit.items_total), 0.00) + COALESCE(SUM(o.shipping_fee), 0.00) AS DECIMAL(12, 2)) AS grand_total
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
   AND o.status = 'COMPLETED'
LEFT JOIN order_item_totals oit
    ON o.order_id = oit.order_id
GROUP BY c.customer_id, c.customer_name, c.tier
ORDER BY grand_total DESC, c.customer_id ASC;

-- [CORRECTED SQL-2] Category Revenue & Percentage Share (CTE + Window Function)
WITH category_sales AS (
    SELECT
        p.category,
        SUM(oi.quantity) AS units_sold,
        CAST(SUM(oi.quantity * oi.unit_price * (1 - oi.discount_pct / 100.0)) AS DECIMAL(12, 2)) AS net_revenue
    FROM order_items oi
    JOIN orders o ON oi.order_id = o.order_id
    JOIN products p ON oi.product_id = p.product_id
    WHERE o.status = 'COMPLETED'
    GROUP BY p.category
)
SELECT
    category,
    units_sold,
    net_revenue,
    CAST(ROUND(net_revenue * 100.0 / SUM(net_revenue) OVER (), 2) AS DECIMAL(5, 2)) AS revenue_share_pct
FROM category_sales
ORDER BY net_revenue DESC, category ASC;

-- [CORRECTED SQL-3] High-Value Products Above Average Completed Product Revenue
WITH product_sales AS (
    SELECT
        p.product_id,
        p.product_name,
        p.category,
        SUM(oi.quantity) AS total_units,
        CAST(SUM(oi.quantity * oi.unit_price * (1 - oi.discount_pct / 100.0)) AS DECIMAL(12, 2)) AS product_revenue
    FROM products p
    JOIN order_items oi ON p.product_id = oi.product_id
    JOIN orders o ON oi.order_id = o.order_id
    WHERE o.status = 'COMPLETED'
    GROUP BY p.product_id, p.product_name, p.category
)
SELECT
    product_id,
    product_name,
    category,
    total_units,
    product_revenue
FROM product_sales
WHERE product_revenue > (SELECT AVG(product_revenue) FROM product_sales)
ORDER BY product_revenue DESC, product_id ASC;
