# Day 19 — MySQL Employees & Departments Lab

## 1. Objective
Design a MySQL **`employees` / `departments`** relational database, populate **30 employee rows** across **5 departments**, solve **12 filtering and sorting SQL queries**, and practice **safe updates inside transactions** (`START TRANSACTION`, `SAVEPOINT`, `ROLLBACK`, and `COMMIT`), verified via H2 in `MODE=MySQL`.

---

## 2. Directory Structure

```text
Day-19/mysql-employees-lab/
├── pom.xml                                                 # Maven POM (Java 17, H2 2.3.232 MySQL mode, JUnit 5)
├── run.bat                                                 # Console runner / Maven test runner
├── README.md                                               # Day 19 documentation
├── sample-output.png                                       # Terminal screenshot of all 12 queries & transactions
├── .gitignore                                              # Ignores target/ and out/
├── sql/
│   ├── 01_schema_and_seed.sql                              # MySQL DDL + 5 departments + 30 employee rows
│   ├── 02_filtering_sorting_queries.sql                    # 12 filtering & sorting SQL questions
│   └── 03_safe_transactions.sql                            # Safe updates with ROLLBACK, SAVEPOINT & COMMIT
├── src/
│   └── com/technova/mysqllab/
│       └── EmployeeSqlLabApp.java                          # Executes SQL scripts against H2 MODE=MySQL
└── test/
    └── com/technova/mysqllab/
        └── EmployeeSqlLabTest.java                         # 3 JUnit 5 tests verifying row counts, queries & TX
```

---

## 3. 12 Filtering & Sorting Questions Covered

1. **Q1 (`BETWEEN`)**: Employees with salary `BETWEEN 65000 AND 95000`, sorted by `salary DESC`.
2. **Q2 (`LIKE 'A%'`)**: Employees whose `full_name` starts with `'A'`.
3. **Q3 (`IN`)**: Employees in `Engineering`, `Product`, or `Finance`.
4. **Q4 (`NOT IN` + Compound `AND`)**: Active employees outside `Sales` and `Human Resources` earning `>= 70000`.
5. **Q5 (`BETWEEN` Dates)**: Employees hired in `2023-01-01` to `2024-12-31`.
6. **Q6 (`LIKE '%Engineer%'`)**: Employees with `'Engineer'` in their job title.
7. **Q7 (`IS NULL`)**: Top-level department heads (`manager_id IS NULL`).
8. **Q8 (`AND` / `OR`)**: `Engineering` earning `> 100000` OR Bengaluru `Sales` earning `>= 60000`.
9. **Q9 (`ORDER BY` + `LIMIT`)**: Top 5 highest-paid active employees.
10. **Q10 (`DISTINCT` + Multi-Column Sort)**: Distinct `(city, dept_name)` work locations.
11. **Q11 (`NOT LIKE` + `LIMIT`)**: 8 most recently hired active employees whose names do not start with `'T'`.
12. **Q12 (`GROUP BY` + `HAVING`)**: Department salary stats (`MIN`, `MAX`, `AVG`, `COUNT`) for departments with `>= 5` active employees.

---

## 4. Safe Transaction Workflow (`03_safe_transactions.sql`)

1. Preview target rows with `SELECT ... WHERE emp_id IN (104, 106, 107)` before modifying data.
2. Wrap an unintended broad 50% raise inside `START TRANSACTION` and verify `ROLLBACK` restores original salaries (`112000.00`, `88000.00`, `94000.00`).
3. Apply targeted primary-key updates (`+8%` for `104`, `106`), mark `SAVEPOINT after_salary_hike`, revert an erroneous status change on `107` via `ROLLBACK TO SAVEPOINT`, and persist only the verified changes with `COMMIT`.

---

## 5. Running & Testing

```powershell
# Run JUnit 5 verification tests
mvn test

# Run all 12 SQL queries and safe transaction demo
mvn -q compile exec:java
```

Or via batch script:
```cmd
run.bat
run.bat --test
```

- **Test Results (`mvn test`)**: 3 tests run, 0 failures, 0 errors, 0 skipped (`BUILD SUCCESS`).
