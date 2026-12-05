# Step-by-Step Normalisation: `college_registrations` (UNF $\to$ 1NF $\to$ 2NF $\to$ 3NF)

This walkthrough takes the flat [college_registrations_unf.csv](../data/college_registrations_unf.csv) spreadsheet and normalises it step-by-step to **Third Normal Form (3NF)**.

---

## Step 0: Unnormalised Form (UNF)

The raw spreadsheet stores student, courses, faculty, and fee details in a single flat row per registration, packing multiple courses/faculty/fees into comma-separated cells:

```text
college_registrations_unf(
  registration_id, student_id, student_name, student_email,
  student_dept_code, student_dept_name, semester,
  course_codes, course_titles, course_credits,
  faculty_ids, faculty_names, faculty_offices,
  tuition_fees, total_fee, fee_status, payment_date
)
```

### Anomalies in UNF
- **Insertion Anomaly:** Cannot add a new course (e.g., `CS410`) or faculty member until a student registers for it.
- **Update Anomaly:** Changing `Dr. Ananya Rao`'s office from `Block-A 204` to `Block-A 210` requires editing multiple comma-separated strings across `REG-2026-01`, `REG-2026-02`, and `REG-2026-04`.
- **Deletion Anomaly:** Deleting `REG-2026-04` destroys all record of `IT204` (`Web Engineering`) and `Prof. Suresh Menon`.
- **Non-Atomic Values:** Multi-valued cells prevent SQL joins, indexing, and foreign-key integrity.

---

## Step 1: First Normal Form (1NF) — Atomic Attributes & Primary Key

**Rule:** Eliminate repeating groups and comma-separated lists so every cell holds a single atomic value, and identify a composite primary key.

Each multi-valued `(course, faculty, fee)` entry is expanded into its own row under composite PK **`(registration_id, course_code)`**:

```text
college_registrations_1nf(
  [PK] registration_id, [PK] course_code,
  student_id, student_name, student_email, student_dept_code, student_dept_name, semester,
  course_title, credits, faculty_id, faculty_name, faculty_office,
  enrolled_fee, fee_status, payment_date
)
```

### Sample 1NF Rows (Expanded from `REG-2026-01` & `REG-2026-02`)

| registration_id | course_code | student_id | student_name | course_title | faculty_id | faculty_name | enrolled_fee | fee_status |
|---|---|---|---|---|---|---|---:|---|
| REG-2026-01 | CS301 | STU-101 | Aarav Sharma | Database Systems | FAC-11 | Dr. Ananya Rao | 15000.00 | PAID |
| REG-2026-01 | CS302 | STU-101 | Aarav Sharma | Operating Systems | FAC-12 | Prof. Vikram Sen | 15000.00 | PAID |
| REG-2026-02 | EC201 | STU-102 | Bhavya Nair | Digital Signal Processing | FAC-21 | Dr. Meera Krishnan | 14000.00 | PAID |
| REG-2026-02 | CS301 | STU-102 | Bhavya Nair | Database Systems | FAC-11 | Dr. Ananya Rao | 15000.00 | PAID |

### Functional Dependencies Remaining in 1NF (Partial Dependencies!)
1. `registration_id -> student_id, student_name, student_email, student_dept_code, student_dept_name, semester, fee_status, payment_date` *(depends only on `registration_id`, not `course_code`)*
2. `course_code -> course_title, credits, course_fee, faculty_id, faculty_name, faculty_office` *(depends only on `course_code`, not `registration_id`)*
3. `(registration_id, course_code) -> enrolled_fee` *(depends on the full composite key)*

---

## Step 2: Second Normal Form (2NF) — Remove Partial Dependencies

**Rule:** Satisfy 1NF and ensure every non-key attribute depends on the **entire** primary key (no partial dependencies on part of a composite key).

Decompose `college_registrations_1nf` into three 2NF relations:

1. **`registrations_2nf`**
   - `[PK] registration_id`, `student_id`, `student_name`, `student_email`, `student_dept_code`, `student_dept_name`, `semester`, `fee_status`, `payment_date`
2. **`courses_2nf`**
   - `[PK] course_code`, `course_title`, `credits`, `course_fee`, `faculty_id`, `faculty_name`, `faculty_office`, `dept_code`
3. **`registration_courses_2nf`**
   - `[PK, FK] registration_id`, `[PK, FK] course_code`, `enrolled_fee`

### Transitive Dependencies Remaining in 2NF!
- In `registrations_2nf`:
  - `registration_id -> student_id -> student_name, student_email, student_dept_code`
  - `student_dept_code -> student_dept_name` *(transitive chain!)*
  - Also, a registration may have `0..N` fee payments (`PARTIAL` then final payment), so `payment_id -> amount_paid, fee_status, payment_date` should be separated from the registration header.
- In `courses_2nf`:
  - `course_code -> faculty_id -> faculty_name, faculty_office` *(transitive dependency!)*

---

## Step 3: Third Normal Form (3NF) — Remove Transitive Dependencies

**Rule:** Satisfy 2NF and ensure **no non-key attribute depends transitively on the primary key** via another non-key attribute (*"the key, the whole key, and nothing but the key"*).

Decomposing all transitive dependencies yields **7 clean 3NF relations** (implemented in [sql/schema_3nf.sql](../sql/schema_3nf.sql)):

1. **`departments`** (`dept_code` PK, `dept_name` UNIQUE)
2. **`students`** (`student_id` PK, `student_name`, `student_email` UNIQUE, `dept_code` FK $\to$ `departments`)
3. **`faculty`** (`faculty_id` PK, `faculty_name`, `faculty_office`, `dept_code` FK $\to$ `departments`)
4. **`courses`** (`course_code` PK, `course_title`, `credits`, `course_fee`, `faculty_id` FK $\to$ `faculty`, `dept_code` FK $\to$ `departments`)
5. **`registrations`** (`registration_id` PK, `student_id` FK $\to$ `students`, `semester`, `registered_on`, UNIQUE `(student_id, semester)`)
6. **`registration_courses`** (`registration_id` PK/FK $\to$ `registrations`, `course_code` PK/FK $\to$ `courses`, `enrolled_fee`)
7. **`fee_payments`** (`payment_id` PK, `registration_id` FK $\to$ `registrations`, `amount_paid`, `fee_status`, `payment_date`)

### Why This Schema Is Verified 3NF
- **Single Source of Truth:** Updating `Dr. Ananya Rao`'s office touches exactly 1 row in `faculty`.
- **Calculated Totals (No Derived Column Redundancy):** `total_fee` is computed via `SUM(rc.enrolled_fee)` rather than stored redundantly alongside line items.
- **Lossless Join:** Joining the 7 tables on their PK/FK links reconstructs all 10 course-enrollment records and all 5 registration summaries from `college_registrations_unf.csv` with zero spurious tuples.
