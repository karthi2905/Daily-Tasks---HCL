-- ============================================================================
-- Day 19: Employees & Departments Schema + 30 Employee Rows (MySQL 8.0+)
-- Optional for standalone MySQL server:
--   CREATE DATABASE IF NOT EXISTS company_hr;
--   USE company_hr;
-- ============================================================================

CREATE TABLE departments (
    dept_id    INT PRIMARY KEY,
    dept_name  VARCHAR(60)  NOT NULL UNIQUE,
    location   VARCHAR(60)  NOT NULL,
    budget     DECIMAL(12, 2) NOT NULL CHECK (budget >= 0)
);

CREATE TABLE employees (
    emp_id     INT PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(120) NOT NULL UNIQUE,
    job_title  VARCHAR(80)  NOT NULL,
    salary     DECIMAL(10, 2) NOT NULL CHECK (salary > 0),
    hire_date  DATE         NOT NULL,
    city       VARCHAR(60)  NOT NULL,
    status     VARCHAR(20)  NOT NULL CHECK (status IN ('ACTIVE', 'ON_LEAVE', 'INACTIVE')),
    dept_id    INT          NOT NULL,
    manager_id INT          NULL,
    CONSTRAINT fk_emp_dept    FOREIGN KEY (dept_id)    REFERENCES departments(dept_id),
    CONSTRAINT fk_emp_manager FOREIGN KEY (manager_id) REFERENCES employees(emp_id)
);

-- 5 Departments
INSERT INTO departments (dept_id, dept_name, location, budget) VALUES
    (10, 'Engineering',     'Bengaluru', 4500000.00),
    (20, 'Product',         'Bengaluru', 2200000.00),
    (30, 'Finance',         'Mumbai',    1800000.00),
    (40, 'Human Resources', 'Chennai',   1200000.00),
    (50, 'Sales',           'Hyderabad', 2600000.00);

-- 30 Employees (emp_id 101 to 130)
INSERT INTO employees (emp_id, full_name, email, job_title, salary, hire_date, city, status, dept_id, manager_id) VALUES
    (101, 'Aarav Sharma',      'aarav.sharma@technova.io',      'VP Engineering',          165000.00, '2020-03-15', 'Bengaluru', 'ACTIVE',   10, NULL),
    (102, 'Ananya Rao',        'ananya.rao@technova.io',        'Principal Engineer',      142000.00, '2021-01-10', 'Bengaluru', 'ACTIVE',   10, 101),
    (103, 'Arjun Menon',       'arjun.menon@technova.io',       'Director of Product',     150000.00, '2020-07-01', 'Bengaluru', 'ACTIVE',   20, NULL),
    (104, 'Bhavya Nair',       'bhavya.nair@technova.io',       'Senior Software Engineer',112000.00, '2022-04-18', 'Bengaluru', 'ACTIVE',   10, 102),
    (105, 'Chirag Patel',      'chirag.patel@technova.io',      'Finance Controller',      135000.00, '2020-11-20', 'Mumbai',    'ACTIVE',   30, NULL),
    (106, 'Divya Iyer',        'divya.iyer@technova.io',        'Software Engineer',        88000.00, '2023-06-12', 'Bengaluru', 'ACTIVE',   10, 102),
    (107, 'Eshan Verma',       'eshan.verma@technova.io',       'Backend Engineer',         94000.00, '2023-02-05', 'Bengaluru', 'ACTIVE',   10, 102),
    (108, 'Farah Khan',        'farah.khan@technova.io',        'Product Manager',         108000.00, '2022-08-22', 'Bengaluru', 'ACTIVE',   20, 103),
    (109, 'Gautam Deshmukh',   'gautam.deshmukh@technova.io',   'VP Sales',                148000.00, '2020-05-11', 'Hyderabad', 'ACTIVE',   50, NULL),
    (110, 'Harini Subramanian','harini.sub@technova.io',        'HR Director',             125000.00, '2021-03-08', 'Chennai',   'ACTIVE',   40, NULL),
    (111, 'Ishaan Gupta',      'ishaan.gupta@technova.io',      'DevOps Engineer',         102000.00, '2022-10-03', 'Bengaluru', 'ACTIVE',   10, 101),
    (112, 'Jhanvi Reddy',      'jhanvi.reddy@technova.io',      'Data Engineer',            96000.00, '2023-09-14', 'Hyderabad', 'ACTIVE',   10, 102),
    (113, 'Karthik Krishnan',  'karthik.k@technova.io',         'Senior Financial Analyst', 91000.00, '2022-01-19', 'Mumbai',    'ACTIVE',   30, 105),
    (114, 'Lavanya Joshi',     'lavanya.joshi@technova.io',     'UX Designer',              82000.00, '2023-11-06', 'Bengaluru', 'ACTIVE',   20, 103),
    (115, 'Manish Kulkarni',   'manish.k@technova.io',          'Account Executive',        76000.00, '2023-04-25', 'Hyderabad', 'ACTIVE',   50, 109),
    (116, 'Neha Kapoor',       'neha.kapoor@technova.io',       'Talent Acquisition Lead',  79000.00, '2022-09-15', 'Chennai',   'ACTIVE',   40, 110),
    (117, 'Omkar Bansal',      'omkar.bansal@technova.io',      'QA Engineer',              72000.00, '2024-01-22', 'Bengaluru', 'ACTIVE',   10, 104),
    (118, 'Pooja Hegde',       'pooja.hegde@technova.io',       'Associate Product Mgr',    84000.00, '2024-03-10', 'Mumbai',    'ACTIVE',   20, 108),
    (119, 'Qasim Ali',         'qasim.ali@technova.io',         'Regional Sales Manager',   98000.00, '2021-12-01', 'Bengaluru', 'ACTIVE',   50, 109),
    (120, 'Rhea Chatterjee',   'rhea.c@technova.io',            'Payroll Specialist',       64000.00, '2024-05-07', 'Mumbai',    'ACTIVE',   30, 105),
    (121, 'Siddharth Malhotra','siddharth.m@technova.io',       'Cloud Architect',         138000.00, '2021-08-19', 'Bengaluru', 'ACTIVE',   10, 101),
    (122, 'Tanvi Kulkarni',    'tanvi.k@technova.io',           'HR Generalist',            61000.00, '2024-07-15', 'Chennai',   'ON_LEAVE', 40, 110),
    (123, 'Uday Singh',        'uday.singh@technova.io',        'Sales Representative',     62000.00, '2024-08-01', 'Hyderabad', 'ACTIVE',   50, 119),
    (124, 'Varsha Menon',      'varsha.menon@technova.io',      'Product Analyst',          78000.00, '2023-07-17', 'Bengaluru', 'ACTIVE',   20, 108),
    (125, 'Vikram Sethi',      'vikram.sethi@technova.io',      'Tax & Compliance Lead',    95000.00, '2022-06-28', 'Mumbai',    'ACTIVE',   30, 105),
    (126, 'Yashwant Gowda',    'yashwant.g@technova.io',        'Site Reliability Eng',    105000.00, '2023-01-30', 'Bengaluru', 'ACTIVE',   10, 111),
    (127, 'Zoya Merchant',     'zoya.m@technova.io',            'Enterprise Sales Exec',    89000.00, '2023-05-14', 'Mumbai',    'ACTIVE',   50, 109),
    (128, 'Aditi Deshpande',   'aditi.d@technova.io',           'Junior Software Engineer', 68000.00, '2024-09-02', 'Bengaluru', 'ACTIVE',   10, 104),
    (129, 'Nikhil Bhat',       'nikhil.bhat@technova.io',       'Accounts Payable Assoc',   58000.00, '2024-02-11', 'Mumbai',    'INACTIVE', 30, 105),
    (130, 'Meera Krishnan',    'meera.k@technova.io',           'People Operations Partner',69000.00, '2023-10-09', 'Chennai',   'ACTIVE',   40, 110);
