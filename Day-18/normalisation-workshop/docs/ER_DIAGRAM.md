# Entity-Relationship (ER) Diagram — 3NF College Registrations

## 1. Mermaid ER Diagram

```mermaid
erDiagram
    DEPARTMENTS {
        VARCHAR(10) dept_code PK
        VARCHAR(100) dept_name UK
    }

    STUDENTS {
        VARCHAR(16) student_id PK
        VARCHAR(100) student_name
        VARCHAR(120) student_email UK
        VARCHAR(10) dept_code FK
    }

    FACULTY {
        VARCHAR(16) faculty_id PK
        VARCHAR(100) faculty_name
        VARCHAR(60) faculty_office
        VARCHAR(10) dept_code FK
    }

    COURSES {
        VARCHAR(16) course_code PK
        VARCHAR(120) course_title
        INT credits
        DECIMAL course_fee
        VARCHAR(16) faculty_id FK
        VARCHAR(10) dept_code FK
    }

    REGISTRATIONS {
        VARCHAR(20) registration_id PK
        VARCHAR(16) student_id FK
        VARCHAR(20) semester
        DATE registered_on
    }

    REGISTRATION_COURSES {
        VARCHAR(20) registration_id PK,FK
        VARCHAR(16) course_code PK,FK
        DECIMAL enrolled_fee
    }

    FEE_PAYMENTS {
        VARCHAR(20) payment_id PK
        VARCHAR(20) registration_id FK
        DECIMAL amount_paid
        VARCHAR(16) fee_status
        DATE payment_date
    }

    DEPARTMENTS ||--o{ STUDENTS : "enrolls"
    DEPARTMENTS ||--o{ FACULTY : "employs"
    DEPARTMENTS ||--o{ COURSES : "offers"
    FACULTY ||--o{ COURSES : "teaches"
    STUDENTS ||--o{ REGISTRATIONS : "submits"
    REGISTRATIONS ||--|{ REGISTRATION_COURSES : "includes"
    COURSES ||--o{ REGISTRATION_COURSES : "listed_in"
    REGISTRATIONS ||--o{ FEE_PAYMENTS : "settled_by"
```

---

## 2. ASCII ER Diagram (Quick Terminal / Text Reference)

```text
+-----------------------+
|      DEPARTMENTS      |
| PK dept_code          |
| UK dept_name          |
+--+--------+--------+--+
   | 1      | 1      | 1
   |        |        +----------------------------------+
   |        |                                           |
   | N      | N                                         | N
+--v--------+-----------+     +--------------------+    +--v--------------------+
|       STUDENTS        |     |      FACULTY       |    |        COURSES        |
| PK student_id         |     | PK faculty_id      | 1  | PK course_code        |
|    student_name       |     |    faculty_name    +----+    course_title       |
| UK student_email      |     |    faculty_office  |  N |    credits            |
| FK dept_code          |     | FK dept_code       |    |    course_fee         |
+----------+------------+     +--------------------+    | FK faculty_id         |
           | 1                                          | FK dept_code          |
           |                                            +-----------+-----------+
           | N                                                      | 1
+----------v------------+                                           |
|     REGISTRATIONS     | 1   +---------------------------+       N |
| PK registration_id    +-----+   REGISTRATION_COURSES    +---------+
| FK student_id         |   N | PK,FK registration_id     |
|    semester           |     | PK,FK course_code         |
|    registered_on      |     |       enrolled_fee        |
+----------+------------+     +---------------------------+
           | 1
           |
           | N
+----------v------------+
|     FEE_PAYMENTS      |
| PK payment_id         |
| FK registration_id    |
|    amount_paid        |
|    fee_status         |
|    payment_date       |
+-----------------------+
```

## 3. Relationship Summary
- `DEPARTMENTS` 1 : N `STUDENTS`, `FACULTY`, and `COURSES`
- `FACULTY` 1 : N `COURSES` (each course is taught by one primary instructor; an instructor may teach multiple courses)
- `STUDENTS` 1 : N `REGISTRATIONS` (one registration per `(student_id, semester)`)
- `REGISTRATIONS` M : N `COURSES` resolved via junction table `REGISTRATION_COURSES`
- `REGISTRATIONS` 1 : N `FEE_PAYMENTS` (supports `PAID`, `PARTIAL`, and `PENDING` payment records)
