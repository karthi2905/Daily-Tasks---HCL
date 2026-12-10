-- ============================================================================
-- Day 21: E-Commerce Schema with Explicit Constraints & ON DELETE CASCADE
-- ============================================================================

CREATE TABLE categories (
    category_id   INT PRIMARY KEY,
    category_name VARCHAR(60) NOT NULL,
    CONSTRAINT uq_category_name UNIQUE (category_name)
);

CREATE TABLE suppliers (
    supplier_id   INT PRIMARY KEY,
    supplier_name VARCHAR(100) NOT NULL,
    city          VARCHAR(60)  NOT NULL,
    contact_email VARCHAR(120) NOT NULL,
    CONSTRAINT uq_supplier_name  UNIQUE (supplier_name),
    CONSTRAINT chk_supplier_mail CHECK (contact_email LIKE '%@%.%')
);

CREATE TABLE products (
    product_id    INT PRIMARY KEY,
    sku           VARCHAR(30)    NOT NULL,
    product_name  VARCHAR(100)   NOT NULL,
    category_id   INT            NOT NULL,
    supplier_id   INT            NOT NULL,
    unit_price    DECIMAL(10, 2) NOT NULL,
    stock_qty     INT            NOT NULL,
    CONSTRAINT uq_product_sku    UNIQUE (sku),
    CONSTRAINT chk_product_price CHECK (unit_price > 0),
    CONSTRAINT chk_product_stock CHECK (stock_qty >= 0),
    CONSTRAINT fk_prod_category  FOREIGN KEY (category_id) REFERENCES categories(category_id),
    CONSTRAINT fk_prod_supplier  FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL,
    city        VARCHAR(60)  NOT NULL,
    signup_date DATE         NOT NULL,
    CONSTRAINT uq_customer_email  UNIQUE (email),
    CONSTRAINT chk_customer_email CHECK (email LIKE '%@%.%')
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
    customer_id       INT         NOT NULL,
    handled_by_emp_id INT         NOT NULL,
    order_date        DATE        NOT NULL,
    status            VARCHAR(20) NOT NULL,
    CONSTRAINT chk_order_status CHECK (status IN ('PENDING', 'COMPLETED', 'SHIPPED', 'CANCELLED')),
    CONSTRAINT fk_ord_customer  FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE,
    CONSTRAINT fk_ord_employee  FOREIGN KEY (handled_by_emp_id) REFERENCES employees(emp_id)
);

CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY,
    order_id      INT            NOT NULL,
    product_id    INT            NOT NULL,
    quantity      INT            NOT NULL,
    unit_price    DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_oi_qty    CHECK (quantity > 0),
    CONSTRAINT chk_oi_price  CHECK (unit_price > 0),
    CONSTRAINT fk_oi_order   FOREIGN KEY (order_id)   REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_oi_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);
