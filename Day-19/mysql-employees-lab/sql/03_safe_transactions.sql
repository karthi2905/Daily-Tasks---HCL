-- ============================================================================
-- Day 19: Safe Updates in a Transaction (Inspect -> Update -> Savepoint/Rollback -> Commit)
-- ============================================================================

-- Step A: Preview target rows BEFORE updating (Safety check)
SELECT emp_id, full_name, dept_id, salary
FROM employees
WHERE emp_id IN (104, 106, 107)
ORDER BY emp_id;

-- Step B: Accidental/broad update inside transaction, caught and rolled back
START TRANSACTION;
UPDATE employees
SET salary = salary * 1.50
WHERE dept_id = 10;

-- Inspect unintended inflated salaries before rollback
SELECT emp_id, full_name, salary AS inflated_preview_salary
FROM employees
WHERE emp_id IN (104, 106, 107)
ORDER BY emp_id;

ROLLBACK;

-- Confirm ROLLBACK restored original salaries
SELECT emp_id, full_name, salary AS restored_salary
FROM employees
WHERE emp_id IN (104, 106, 107)
ORDER BY emp_id;

-- Step C: Safe targeted update using primary-key WHERE + SAVEPOINT + COMMIT
START TRANSACTION;
UPDATE employees
SET salary = ROUND(salary * 1.08, 2)
WHERE emp_id IN (104, 106);

SAVEPOINT after_salary_hike;

UPDATE employees
SET status = 'INACTIVE'
WHERE emp_id = 107;

-- Revert only the unintended status change back to the savepoint
ROLLBACK TO SAVEPOINT after_salary_hike;

COMMIT;

-- Final verified state after COMMIT
SELECT emp_id, full_name, status, salary
FROM employees
WHERE emp_id IN (104, 106, 107)
ORDER BY emp_id;
