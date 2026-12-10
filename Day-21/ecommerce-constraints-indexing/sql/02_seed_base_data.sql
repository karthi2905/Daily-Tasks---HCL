-- ============================================================================
-- Day 21: Base E-Commerce Seed Data
-- ============================================================================

INSERT INTO categories (category_id, category_name) VALUES
    (1, 'Electronics'),
    (2, 'Furniture'),
    (3, 'Peripherals'),
    (4, 'Accessories'),
    (5, 'Software');

INSERT INTO suppliers (supplier_id, supplier_name, city, contact_email) VALUES
    (1, 'Apex Tech Distributors', 'Bengaluru', 'orders@apextech.in'),
    (2, 'ErgoLiving Furnishings', 'Mumbai',    'sales@ergoliving.in'),
    (3, 'NovaPeripherals India',  'Hyderabad', 'b2b@novaperipherals.in'),
    (4, 'CloudSoft Licensing',    'Pune',      'licensing@cloudsoft.in');

INSERT INTO products (product_id, sku, product_name, category_id, supplier_id, unit_price, stock_qty) VALUES
    (101, 'SKU-ELEC-101', 'ProBook 16 Laptop',         1, 1, 82000.00, 18),
    (102, 'SKU-ELEC-102', 'UltraView 27 4K Monitor',   1, 1, 34000.00, 25),
    (103, 'SKU-FURN-103', 'ErgoMesh Executive Chair',  2, 2, 24000.00, 14),
    (104, 'SKU-FURN-104', 'Motorized Standing Desk',   2, 2, 38000.00, 9),
    (105, 'SKU-PERI-105', 'MechKey RGB Keyboard',      3, 3,  6500.00, 45),
    (106, 'SKU-PERI-106', 'Precision Wireless Mouse',  3, 3,  3200.00, 60),
    (107, 'SKU-ACCS-107', 'USB-C Thunderbolt Dock',    4, 1,  9500.00, 30),
    (108, 'SKU-ACCS-108', 'Aluminum Laptop Stand',     4, 3,  2800.00, 50),
    (109, 'SKU-SOFT-109', 'DevSuite Pro License',      5, 4, 12000.00, 100);

INSERT INTO customers (customer_id, full_name, email, city, signup_date) VALUES
    (201, 'Aarav Sharma',  'aarav@client.in',  'Bengaluru', '2025-09-10'),
    (202, 'Bhavya Nair',   'bhavya@client.in', 'Mumbai',    '2025-10-02'),
    (203, 'Chirag Patel',  'chirag@client.in', 'Hyderabad', '2025-11-15'),
    (204, 'Divya Iyer',    'divya@client.in',  'Bengaluru', '2025-12-01'),
    (205, 'Eshan Verma',   'eshan@client.in',  'Pune',      '2026-01-08'),
    (206, 'Farah Khan',    'farah@client.in',  'Mumbai',    '2026-01-20');

INSERT INTO employees (emp_id, full_name, role, manager_id) VALUES
    (301, 'Vikram Sen',    'VP Operations',             NULL),
    (302, 'Ananya Rao',    'Order Operations Lead',     301),
    (303, 'Karthik Menon', 'Fulfillment Specialist',    302),
    (304, 'Neha Kulkarni', 'Customer Success Specialist',302);

INSERT INTO orders (order_id, customer_id, handled_by_emp_id, order_date, status) VALUES
    (1001, 201, 303, '2026-02-01', 'COMPLETED'),
    (1002, 202, 304, '2026-02-03', 'COMPLETED'),
    (1003, 203, 303, '2026-02-05', 'SHIPPED'),
    (1004, 201, 303, '2026-02-07', 'COMPLETED'),
    (1005, 204, 304, '2026-02-09', 'COMPLETED'),
    (1006, 205, 304, '2026-02-11', 'CANCELLED'),
    (1007, 206, 303, '2026-02-12', 'COMPLETED');

INSERT INTO order_items (order_item_id, order_id, product_id, quantity, unit_price) VALUES
    (1,  1001, 101, 1, 82000.00),
    (2,  1001, 105, 1,  6500.00),
    (3,  1002, 103, 2, 24000.00),
    (4,  1002, 107, 1,  9500.00),
    (5,  1003, 102, 1, 34000.00),
    (6,  1004, 104, 1, 38000.00),
    (7,  1005, 109, 2, 12000.00),
    (8,  1005, 108, 2,  2800.00),
    (9,  1006, 106, 3,  3200.00),
    (10, 1007, 102, 2, 34000.00);
