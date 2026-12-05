# Day 18 — Normalisation Workshop (`college_registrations` $\to$ 3NF & ER Diagram)

## 1. Objective
Take a flat, unnormalised **`college_registrations`** spreadsheet (containing student, courses, faculty, and fee details in a single row) and normalise it step-by-step through **1NF**, **2NF**, and **3NF**, draw its **Entity-Relationship (ER) diagram**, and verify lossless reconstruction and anomaly elimination in **H2 SQL**.

---

## 2. Normalisation Summary (0NF $\to$ 3NF)

1. **UNF ([college_registrations_unf.csv](data/college_registrations_unf.csv))**: Multi-valued comma-separated `course_codes`, `faculty_ids`, `faculty_offices`, and `tuition_fees` packed in one row, causing insertion, update, and deletion anomalies.
2. **1NF**: Expanded multi-valued attributes into atomic rows keyed by `(registration_id, course_code)`.
3. **2NF**: Eliminated partial dependencies by separating `registrations_2nf`, `courses_2nf`, and `registration_courses_2nf`.
4. **3NF ([sql/schema_3nf.sql](sql/schema_3nf.sql))**: Eliminated transitive dependencies (`student_id -> dept_code -> dept_name`, `course_code -> faculty_id -> faculty_name, faculty_office`) and derived total-fee redundancy, producing **7 tables**:
   - `departments`, `students`, `faculty`, `courses`, `registrations`, `registration_courses`, `fee_payments`.

Full details: [Normalisation Walkthrough](docs/NORMALISATION_WALKTHROUGH.md) | [ER Diagram (Mermaid + ASCII)](docs/ER_DIAGRAM.md).

---

## 3. Directory Structure

```text
Day-18/normalisation-workshop/
├── pom.xml                                                 # Maven POM (Java 17, H2 2.3.232, JUnit 5)
├── run.bat                                                 # Console lossless-join runner / Maven test runner
├── README.md                                               # Day 18 documentation
├── .gitignore                                              # Ignores target/ and out/
├── data/
│   └── college_registrations_unf.csv                       # Flat unnormalised spreadsheet
├── docs/
│   ├── NORMALISATION_WALKTHROUGH.md                        # Step-by-step UNF -> 1NF -> 2NF -> 3NF guide
│   └── ER_DIAGRAM.md                                       # Mermaid erDiagram & ASCII ER diagram
├── sql/
│   ├── schema_3nf.sql                                      # 3NF DDL with PK, FK, UNIQUE & CHECK constraints
│   └── seed_3nf.sql                                        # Normalized seed data matching the CSV
├── src/
│   └── com/technova/normalisation/
│       └── NormalisationVerifierApp.java                   # H2 in-memory SQL lossless-join & fee summary runner
└── test/
    └── com/technova/normalisation/
        └── NormalisationSchemaTest.java                    # 4 JUnit 5 tests verifying 3NF invariants
```

---

## 4. Running & Testing

```powershell
# Run all 4 JUnit 5 schema & anomaly tests
mvn test

# Run the H2 lossless-join & fee balance SQL verifier
mvn -q compile exec:java
```

Or via batch script:
```cmd
run.bat
run.bat --test
```

---

## 5. Verification Results

- **`mvn test`**: **4 tests run, 0 failures, 0 errors, 0 skipped** — confirms lossless-join reconstruction of all 10 course enrollments (`142,000.00` total fees), single-row faculty office updates (no update anomaly), course creation without student registration (no insertion anomaly), and FK/UNIQUE constraint enforcement.
