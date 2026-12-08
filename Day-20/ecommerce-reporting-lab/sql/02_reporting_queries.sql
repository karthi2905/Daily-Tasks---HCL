-- ============================================================================
-- Day 20: 10 E-Commerce Reporting SQL Questions
-- ============================================================================

-- Q1: Customers with NO orders (LEFT JOIN + IS NULL)
SELECT c.customer_id, c.full_name, c.email, c.city, c.signup_date
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;

-- Q2: Revenue per category (excluding CANCELLED orders)
SELECT cat.category_name,
       COUNT(DISTINCT o.order_id)               AS order_count,
       SUM(oi.quantity)                         AS total_units,
       SUM(oi.quantity * oi.unit_price)         AS total_revenue
FROM categories cat
JOIN products p     ON cat.category_id = p.category_id
JOIN order_items oi ON p.product_id = oi.product_id
JOIN orders o       ON oi.order_id = o.order_id
WHERE o.status IN ('COMPLETED', 'SHIPPED')
GROUP BY cat.category_id, cat.category_name
ORDER BY total_revenue DESC;

-- Q3: Categories with average order value > 25,000.00 (GROUP BY + HAVING)
SELECT cat.category_name,
       COUNT(DISTINCT o.order_id)                    AS qualifying_orders,
       ROUND(AVG(oi.quantity * oi.unit_price), 2)    AS avg_order_line_value
FROM categories cat
JOIN products p     ON cat.category_id = p.category_id
JOIN order_items oi ON p.product_id = oi.product_id
JOIN orders o       ON oi.order_id = o.order_id
WHERE o.status IN ('COMPLETED', 'SHIPPED')
GROUP BY cat.category_id, cat.category_name
HAVING AVG(oi.quantity * oi.unit_price) > 25000.00
ORDER BY avg_order_line_value DESC;

-- Q4: Employee-Manager pairs (SELF JOIN)
SELECT e.emp_id,
       e.full_name                           AS employee_name,
       e.role                                AS employee_role,
       COALESCE(m.full_name, 'TOP-LEVEL')    AS manager_name,
       COALESCE(m.role, '-')                 AS manager_role
FROM employees e
LEFT JOIN employees m ON e.manager_id = m.emp_id
ORDER BY e.emp_id;

-- Q5: Full list of products and suppliers (UNION)
SELECT 'PRODUCT'                      AS record_type,
       CAST(product_id AS VARCHAR(20)) AS code,
       product_name                   AS name,
       CONCAT('Price: ', unit_price)  AS details
FROM products
UNION
SELECT 'SUPPLIER'                      AS record_type,
       CAST(supplier_id AS VARCHAR(20)) AS code,
       supplier_name                   AS name,
       CONCAT('City: ', city)          AS details
FROM suppliers
ORDER BY record_type ASC, name ASC;

-- Q6: Customer lifetime order count & total spend (LEFT JOIN + COALESCE)
SELECT c.customer_id,
       c.full_name,
       COUNT(DISTINCT CASE WHEN o.status IN ('COMPLETED', 'SHIPPED') THEN o.order_id END) AS fulfilled_orders,
       COALESCE(SUM(CASE WHEN o.status IN ('COMPLETED', 'SHIPPED') THEN oi.quantity * oi.unit_price ELSE 0 END), 0.00) AS total_spend
FROM customers c
LEFT JOIN orders o       ON c.customer_id = o.customer_id
LEFT JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.customer_id, c.full_name
ORDER BY total_spend DESC, c.customer_id ASC;

-- Q7: Products never ordered (LEFT JOIN + IS NULL)
SELECT p.product_id, p.product_name, cat.category_name, p.unit_price, p.stock_qty
FROM products p
JOIN categories cat      ON p.category_id = cat.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
WHERE oi.order_item_id IS NULL
ORDER BY p.product_id;

-- Q8: Top 3 best-selling products by revenue (fulfilled orders)
SELECT p.product_id,
       p.product_name,
       SUM(oi.quantity)                 AS units_sold,
       SUM(oi.quantity * oi.unit_price) AS product_revenue
FROM products p
JOIN order_items oi ON p.product_id = oi.product_id
JOIN orders o       ON oi.order_id = o.order_id
WHERE o.status IN ('COMPLETED', 'SHIPPED')
GROUP BY p.product_id, p.product_name
ORDER BY product_revenue DESC
LIMIT 3;

-- Q9: Supplier performance (SKU count + fulfilled revenue)
SELECT s.supplier_id,
       s.supplier_name,
       COUNT(DISTINCT p.product_id) AS catalog_skus,
       COALESCE(SUM(CASE WHEN o.status IN ('COMPLETED', 'SHIPPED') THEN oi.quantity * oi.unit_price ELSE 0 END), 0.00) AS supplier_revenue
FROM suppliers s
LEFT JOIN products p     ON s.supplier_id = p.supplier_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
LEFT JOIN orders o       ON oi.order_id = o.order_id
GROUP BY s.supplier_id, s.supplier_name
ORDER BY supplier_revenue DESC;

-- Q10: Orders breakdown by customer city & order status
SELECT c.city,
       o.status,
       COUNT(DISTINCT o.order_id)       AS order_count,
       SUM(oi.quantity * oi.unit_price) AS gross_amount
FROM customers c
JOIN orders o       ON c.customer_id = o.customer_id
JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.city, o.status
ORDER BY c.city ASC, o.status ASC;
