-- ============================================================================
-- Day 19: 12 Filtering & Sorting SQL Questions
-- ============================================================================

-- Q1: Employees with salary BETWEEN 65,000 and 95,000, sorted highest salary first
SELECT emp_id, full_name, job_title, salary
FROM employees
WHERE salary BETWEEN 65000.00 AND 95000.00
ORDER BY salary DESC, full_name ASC;

-- Q2: Employees whose full name starts with 'A' (LIKE 'A%'), sorted alphabetically
SELECT emp_id, full_name, job_title, city
FROM employees
WHERE full_name LIKE 'A%'
ORDER BY full_name ASC;

-- Q3: Employees in Engineering, Product, or Finance (dept_name IN (...))
SELECT e.emp_id, e.full_name, d.dept_name, e.salary
FROM employees e
JOIN departments d ON e.dept_id = d.dept_id
WHERE d.dept_name IN ('Engineering', 'Product', 'Finance')
ORDER BY d.dept_name ASC, e.salary DESC;

-- Q4: Active employees NOT in Sales or Human Resources earning at least 70,000
SELECT e.emp_id, e.full_name, d.dept_name, e.salary
FROM employees e
JOIN departments d ON e.dept_id = d.dept_id
WHERE e.status = 'ACTIVE'
  AND d.dept_name NOT IN ('Sales', 'Human Resources')
  AND e.salary >= 70000.00
ORDER BY e.salary DESC;

-- Q5: Employees hired BETWEEN 2023-01-01 and 2024-12-31, ordered chronologically
SELECT emp_id, full_name, hire_date, job_title
FROM employees
WHERE hire_date BETWEEN '2023-01-01' AND '2024-12-31'
ORDER BY hire_date ASC, emp_id ASC;

-- Q6: Employees whose job title contains 'Engineer' (LIKE '%Engineer%')
SELECT emp_id, full_name, job_title, salary
FROM employees
WHERE job_title LIKE '%Engineer%'
ORDER BY salary DESC;

-- Q7: Department heads / top-level employees with no manager (manager_id IS NULL)
SELECT e.emp_id, e.full_name, e.job_title, d.dept_name, e.salary
FROM employees e
JOIN departments d ON e.dept_id = d.dept_id
WHERE e.manager_id IS NULL
ORDER BY e.emp_id ASC;

-- Q8: Multi-condition OR filter: Engineering > 100k OR Bengaluru Sales >= 60k
SELECT e.emp_id, e.full_name, d.dept_name, e.city, e.salary
FROM employees e
JOIN departments d ON e.dept_id = d.dept_id
WHERE (d.dept_name = 'Engineering' AND e.salary > 100000.00)
   OR (d.dept_name = 'Sales' AND e.city = 'Bengaluru' AND e.salary >= 60000.00)
ORDER BY e.salary DESC, e.full_name ASC;

-- Q9: Top 5 highest-paid active employees (ORDER BY + LIMIT)
SELECT e.emp_id, e.full_name, d.dept_name, e.city, e.salary
FROM employees e
JOIN departments d ON e.dept_id = d.dept_id
WHERE e.status = 'ACTIVE'
ORDER BY e.salary DESC
LIMIT 5;

-- Q10: Distinct employee city and department pairings sorted by city then department
SELECT DISTINCT e.city, d.dept_name
FROM employees e
JOIN departments d ON e.dept_id = d.dept_id
ORDER BY e.city ASC, d.dept_name ASC;

-- Q11: Active employees whose name does NOT start with 'T' and hired most recently (LIMIT 8)
SELECT emp_id, full_name, hire_date, status, salary
FROM employees
WHERE status = 'ACTIVE'
  AND full_name NOT LIKE 'T%'
ORDER BY hire_date DESC
LIMIT 8;

-- Q12: Department summary for departments with at least 5 active employees (GROUP BY + HAVING)
SELECT d.dept_name,
       COUNT(e.emp_id)         AS active_headcount,
       MIN(e.salary)           AS min_salary,
       MAX(e.salary)           AS max_salary,
       ROUND(AVG(e.salary), 2) AS avg_salary
FROM departments d
JOIN employees e ON d.dept_id = e.dept_id
WHERE e.status = 'ACTIVE'
GROUP BY d.dept_id, d.dept_name
HAVING COUNT(e.emp_id) >= 5
ORDER BY avg_salary DESC;
