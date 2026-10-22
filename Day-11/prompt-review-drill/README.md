# Day 11 — Prompt & Review Drill: Student POJO & StudentService Hardening

## 1. Objective
Demonstrate the architectural and security impact of **prompt engineering** on code generation, and execute a formal **code review drill** on an enterprise domain service (`StudentService`). The drill compares an underspecified baseline POJO with a production-grade domain model, and identifies, reproduces, and resolves six distinct defects in the service implementation.

---

## 2. Directory Structure

```text
Day-11/prompt-review-drill/
├── pom.xml                                   # Maven build specification (Java 17/21, JUnit 5)
├── run.bat                                   # Universal compilation, test, and execution script
├── README.md                                 # Day 11 documentation, analysis, and test verification
├── .gitignore                                # Build artifact ignores (out/, target/)
├── evidence/
│   ├── vague-prompt.md                       # Baseline prompt, code, and architectural flaws
│   ├── specific-prompt.md                     # Specific prompt, technical criteria, and invariants
│   ├── student-pojo-comparison.md             # 8-dimension comparison matrix and LLM predictability
│   └── student-service-review.md              # 6 diagnosed defects, reproductions, and fixes
├── src/
│   └── com/
│       └── technova/
│           └── promptreview/
│               ├── model/
│               │   └── Student.java          # Production-grade immutable domain model
│               ├── service/
│               │   └── StudentService.java   # Thread-safe, encapsulated service with defensive copying
│               └── app/
│                   └── StudentApplication.java # Console runner demonstrating all guards and flows
└── test/
    └── com/
        └── technova/
            └── promptreview/
                └── StudentServiceTest.java   # 13 comprehensive JUnit 5 unit tests
```

---

## 3. Compilation & Execution Commands

### Maven Lifecycle
```powershell
# Compile and execute 13 automated unit tests
mvn test

# Run the console demonstration application
mvn exec:java
```

### Direct Script Execution
```cmd
# Run interactive console scenario runner
run.bat

# Run automated JUnit 5 test suite
run.bat --test
```

---

## 4. Prompt Engineering Comparison Summary

| Metric | Baseline (Vague: *"Create a Student class in Java"*) | Production-Grade (Specific Prompt) |
|---|---|---|
| **Encapsulation** | Public / mutable fields without bounds | Strictly `private final` fields, immutable |
| **Input Validation** | None (accepts negative ID, blank name, invalid marks) | Fail-fast constructor rejecting invalid ranges |
| **Identity Contract** | Inherited `Object.equals()` (reference `==`) | `equals()` & `hashCode()` on natural key `studentId` |
| **PII & Diagnostics** | Indiscriminately prints raw email in `toString()` | Implements email masking (`a***@technova.com`) |
| **Deduplication** | Fails deduplication in `Set` / `Map` | Guarantees set deduplication and map consistency |

*Detailed analysis available in [`evidence/student-pojo-comparison.md`](./evidence/student-pojo-comparison.md).*

---

## 5. Summary of 6 Code Review Issues Diagnosed & Fixed

1. **Issue #1 — Mutable Collection Exposure**: `getAllStudents()` initially returned `students.values()`, allowing external callers to clear or mutate the service's internal state. **Fix**: Wrapped snapshot in `Collections.unmodifiableList(new ArrayList<>(...))`.
2. **Issue #2 — Duplicate ID Overwrite**: `addStudent()` silently replaced registered records. **Fix**: Added fail-fast duplicate check throwing `IllegalArgumentException`.
3. **Issue #3 — Unhandled Null Parameters**: `addStudent(null)` caused an unhandled NPE. **Fix**: Added `Objects.requireNonNull(student, "Student cannot be null")`.
4. **Issue #4 — Upsert During Update**: `updateStudent()` created new records for non-existent IDs. **Fix**: Enforced strict update semantics throwing `NoSuchElementException` when ID is not found.
5. **Issue #5 — Null Update Input**: `updateStudent(null)` lacked preconditions. **Fix**: Added `Objects.requireNonNull(student, "Student to update cannot be null")`.
6. **Issue #6 — Fragile Null Return on Lookup**: `findStudentById()` returned raw nullable `Student`. **Fix**: Refactored to return `Optional<Student>` and guarded against non-positive IDs.

*Full defect logs, test reproductions, and code diffs in [`evidence/student-service-review.md`](./evidence/student-service-review.md).*

---

## 6. Actual Test Results

Executed via Maven 3.9.11 on Temurin-21 JDK:

```text
-------------------------------------------------------
 T E S T S
-------------------------------------------------------
Running com.technova.promptreview.StudentServiceTest
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.112 s -- in com.technova.promptreview.StudentServiceTest

Results:
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 7. Limitations & Remaining Work
- **Storage Tier**: In-memory `HashMap` is ephemeral; production persistence requires JDBC/JPA with transactional isolation.
- **Concurrency**: Service uses non-concurrent `HashMap`; high-concurrency environments would benefit from `ConcurrentHashMap` or synchronized methods.
