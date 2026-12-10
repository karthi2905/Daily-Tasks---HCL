-- ============================================================================
-- Day 21: Composite Index & Reporting View
-- ============================================================================

-- Composite index targeting status + order_date range queries
CREATE INDEX idx_orders_status_date ON orders (status, order_date);

-- Reporting view summarizing fulfilled sales by category
CREATE OR REPLACE VIEW vw_category_sales_summary AS
SELECT cat.category_id,
       cat.category_name,
       COUNT(DISTINCT o.order_id)              AS fulfilled_orders,
       SUM(oi.quantity)                        AS total_units_sold,
       SUM(oi.quantity * oi.unit_price)        AS total_revenue,
       ROUND(AVG(oi.quantity * oi.unit_price), 2) AS avg_line_value
FROM categories cat
JOIN products p     ON cat.category_id = p.category_id
JOIN order_items oi ON p.product_id = oi.product_id
JOIN orders o       ON oi.order_id = o.order_id
WHERE o.status IN ('COMPLETED', 'SHIPPED')
GROUP BY cat.category_id, cat.category_name;
