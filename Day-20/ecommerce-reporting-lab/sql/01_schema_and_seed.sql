-- ============================================================================
-- Day 20: E-Commerce Sample Database Schema & Seed Data
-- ============================================================================

CREATE TABLE categories (
    category_id   INT PRIMARY KEY,
    category_name VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE suppliers (
    supplier_id   INT PRIMARY KEY,
    supplier_name VARCHAR(100) NOT NULL UNIQUE,
    city          VARCHAR(60)  NOT NULL,
    contact_email VARCHAR(120) NOT NULL
);

CREATE TABLE products (
    product_id    INT PRIMARY KEY,
    product_name  VARCHAR(100) NOT NULL,
    category_id   INT NOT NULL,
    supplier_id   INT NOT NULL,
    unit_price    DECIMAL(10, 2) NOT NULL CHECK (unit_price > 0),
    stock_qty     INT NOT NULL CHECK (stock_qty >= 0),
    CONSTRAINT fk_prod_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
    CONSTRAINT fk_prod_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    city        VARCHAR(60)  NOT NULL,
    signup_date DATE         NOT NULL
);

CREATE TABLE employees (
    emp_id     INT PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    role       VARCHAR(60)  NOT NULL,
    manager_id INT          NULL,
    CONSTRAINT fk_emp_mgr FOREIGN KEY (manager_id) REFERENCES employees(emp_id)
);

CREATE TABLE orders (
    order_id          INT PRIMARY KEY,
    customer_id       INT NOT NULL,
    handled_by_emp_id INT NOT NULL,
    order_date        DATE NOT NULL,
    status            VARCHAR(20) NOT NULL CHECK (status IN ('COMPLETED', 'SHIPPED', 'CANCELLED')),
    CONSTRAINT fk_ord_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    CONSTRAINT fk_ord_employee FOREIGN KEY (handled_by_emp_id) REFERENCES employees(emp_id)
);

CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY,
    order_id      INT NOT NULL,
    product_id    INT NOT NULL,
    quantity      INT NOT NULL CHECK (quantity > 0),
    unit_price    DECIMAL(10, 2) NOT NULL CHECK (unit_price > 0),
    CONSTRAINT fk_oi_order   FOREIGN KEY (order_id)   REFERENCES orders(order_id),
    CONSTRAINT fk_oi_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Seed Categories
INSERT INTO categories (category_id, category_name) VALUES
    (1, 'Electronics'),
    (2, 'Furniture'),
    (3, 'Peripherals'),
    (4, 'Accessories'),
    (5, 'Software');

-- Seed Suppliers
INSERT INTO suppliers (supplier_id, supplier_name, city, contact_email) VALUES
    (1, 'Apex Tech Distributors', 'Bengaluru', 'orders@apextech.in'),
    (2, 'ErgoLiving Furnishings', 'Mumbai',    'sales@ergoliving.in'),
    (3, 'NovaPeripherals India',  'Hyderabad', 'b2b@novaperipherals.in'),
    (4, 'CloudSoft Licensing',    'Pune',      'licensing@cloudsoft.in');

-- Seed Products (10 SKUs; Product 110 intentionally never ordered)
INSERT INTO products (product_id, product_name, category_id, supplier_id, unit_price, stock_qty) VALUES
    (101, 'ProBook 16 Laptop',         1, 1, 82000.00, 18),
    (102, 'UltraView 27 4K Monitor',   1, 1, 34000.00, 25),
    (103, 'ErgoMesh Executive Chair',  2, 2, 24000.00, 14),
    (104, 'Motorized Standing Desk',   2, 2, 38000.00, 9),
    (105, 'MechKey RGB Keyboard',      3, 3,  6500.00, 45),
    (106, 'Precision Wireless Mouse',  3, 3,  3200.00, 60),
    (107, 'USB-C Thunderbolt Dock',    4, 1,  9500.00, 30),
    (108, 'Aluminum Laptop Stand',     4, 3,  2800.00, 50),
    (109, 'DevSuite Pro License',      5, 4, 12000.00, 100),
    (110, 'Smart Conference Webcam',   3, 3,  8500.00, 22);

-- Seed Customers (8 customers; 207 & 208 intentionally have zero orders)
INSERT INTO customers (customer_id, full_name, email, city, signup_date) VALUES
    (201, 'Aarav Sharma',  'aarav@client.in',  'Bengaluru', '2025-09-10'),
    (202, 'Bhavya Nair',   'bhavya@client.in', 'Mumbai',    '2025-10-02'),
    (203, 'Chirag Patel',  'chirag@client.in', 'Hyderabad', '2025-11-15'),
    (204, 'Divya Iyer',    'divya@client.in',  'Bengaluru', '2025-12-01'),
    (205, 'Eshan Verma',   'eshan@client.in',  'Pune',      '2026-01-08'),
    (206, 'Farah Khan',    'farah@client.in',  'Mumbai',    '2026-01-20'),
    (207, 'Gautam Rao',    'gautam@client.in', 'Chennai',   '2026-02-05'),
    (208, 'Harini Menon',  'harini@client.in', 'Bengaluru', '2026-02-14');

-- Seed Employees (self-referencing hierarchy)
INSERT INTO employees (emp_id, full_name, role, manager_id) VALUES
    (301, 'Vikram Sen',      'VP Operations',            NULL),
    (302, 'Ananya Rao',      'Order Operations Lead',    301),
    (303, 'Karthik Menon',   'Fulfillment Specialist',   302),
    (304, 'Neha Kulkarni',   'Customer Success Specialist',302),
    (305, 'Rohan Das',       'Enterprise Account Exec',  301),
    (306, 'Meera Krishnan',  'Account Coordinator',      305);

-- Seed Orders
INSERT INTO orders (order_id, customer_id, handled_by_emp_id, order_date, status) VALUES
    (1001, 201, 303, '2026-02-01', 'COMPLETED'),
    (1002, 202, 304, '2026-02-03', 'COMPLETED'),
    (1003, 203, 303, '2026-02-05', 'SHIPPED'),
    (1004, 201, 305, '2026-02-07', 'COMPLETED'),
    (1005, 204, 306, '2026-02-09', 'COMPLETED'),
    (1006, 205, 304, '2026-02-11', 'CANCELLED'),
    (1007, 206, 303, '2026-02-12', 'COMPLETED'),
    (1008, 202, 305, '2026-02-14', 'SHIPPED'),
    (1009, 204, 306, '2026-02-16', 'COMPLETED');

-- Seed Order Items
INSERT INTO order_items (order_item_id, order_id, product_id, quantity, unit_price) VALUES
    (1,  1001, 101, 1, 82000.00),
    (2,  1001, 105, 1,  6500.00),
    (3,  1002, 103, 2, 24000.00),
    (4,  1003, 102, 1, 34000.00),
    (5,  1003, 107, 1,  9500.00),
    (6,  1004, 104, 1, 38000.00),
    (7,  1005, 109, 2, 12000.00),
    (8,  1005, 108, 2,  2800.00),
    (9,  1006, 106, 3,  3200.00),
    (10, 1007, 102, 2, 34000.00),
    (11, 1008, 101, 1, 82000.00),
    (12, 1008, 106, 2,  3200.00),
    (13, 1009, 103, 1, 24000.00),
    (14, 1009, 107, 1,  9500.00);
