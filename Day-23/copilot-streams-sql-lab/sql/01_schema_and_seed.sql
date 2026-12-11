-- Day 23: Deterministic Test Dataset with Known Hand-Computed Answers
-- Compatible with MySQL 8.x and H2 MODE=MySQL

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
    customer_id   INT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    tier          VARCHAR(20)  NOT NULL,
    city          VARCHAR(60)  NOT NULL
);

CREATE TABLE products (
    product_id    INT PRIMARY KEY,
    product_name  VARCHAR(120)   NOT NULL,
    category      VARCHAR(60)    NOT NULL,
    list_price    DECIMAL(10, 2) NOT NULL
);

CREATE TABLE orders (
    order_id      INT PRIMARY KEY,
    customer_id   INT            NOT NULL,
    order_date    DATE           NOT NULL,
    status        VARCHAR(20)    NOT NULL,
    shipping_fee  DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    item_id       INT PRIMARY KEY,
    order_id      INT            NOT NULL,
    product_id    INT            NOT NULL,
    quantity      INT            NOT NULL,
    unit_price    DECIMAL(10, 2) NOT NULL,
    discount_pct  DECIMAL(5, 2)  NOT NULL,
    CONSTRAINT fk_items_order   FOREIGN KEY (order_id)   REFERENCES orders(order_id),
    CONSTRAINT fk_items_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

INSERT INTO customers (customer_id, customer_name, tier, city) VALUES
(101, 'Aarav Mehta', 'VIP',     'Bengaluru'),
(102, 'Diya Nair',   'REGULAR', 'Kochi'),
(103, 'Rohan Verma', 'VIP',     'Pune'),
(104, 'Sneha Iyer',  'REGULAR', 'Chennai');

INSERT INTO products (product_id, product_name, category, list_price) VALUES
(1, 'Laptop Pro 15',       'Electronics', 1000.00),
(2, 'Mechanical Keyboard', 'Peripherals',  100.00),
(3, '4K Monitor',          'Electronics',  400.00),
(4, 'USB-C Hub',           'Peripherals',   50.00),
(5, 'Ergo Chair',          'Furniture',    300.00);

INSERT INTO orders (order_id, customer_id, order_date, status, shipping_fee) VALUES
(1001, 101, '2026-11-01', 'COMPLETED', 50.00),
(1002, 101, '2026-11-08', 'COMPLETED', 25.00),
(1003, 102, '2026-11-04', 'COMPLETED', 30.00),
(1004, 102, '2026-11-05', 'CANCELLED', 20.00),
(1005, 103, '2026-11-06', 'COMPLETED', 40.00),
(1006, 103, '2026-11-07', 'REFUNDED',  50.00);

-- Known line-item net totals:
-- 1001 (Aarav, COMPLETED): 1*1000*0.90 = 900.00 + 2*100*1.00 = 200.00 -> items=1100.00, ship=50.00
-- 1002 (Aarav, COMPLETED): 1*300*1.00  = 300.00                        -> items=300.00,  ship=25.00
-- 1003 (Diya,  COMPLETED): 1*400*0.90  = 360.00                        -> items=360.00,  ship=30.00
-- 1004 (Diya,  CANCELLED): 3*50*1.00   = 150.00 (excluded)
-- 1005 (Rohan, COMPLETED): 2*300*1.00  = 600.00                        -> items=600.00,  ship=40.00
-- 1006 (Rohan, REFUNDED):  1*1000*0.80 = 800.00 (excluded)
INSERT INTO order_items (item_id, order_id, product_id, quantity, unit_price, discount_pct) VALUES
(1, 1001, 1, 1, 1000.00, 10.00),
(2, 1001, 2, 2,  100.00,  0.00),
(3, 1002, 5, 1,  300.00,  0.00),
(4, 1003, 3, 1,  400.00, 10.00),
(5, 1004, 4, 3,   50.00,  0.00),
(6, 1005, 5, 2,  300.00,  0.00),
(7, 1006, 1, 1, 1000.00, 20.00);
