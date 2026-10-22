# Day 11 — Specific Prompt Specification

## 1. Exact Prompt Used

```text
Act as a senior Java developer. Write a production-grade Student domain model class in Java 17/21 adhering strictly to clean code, OOP encapsulation, and domain validation standards without third-party frameworks.

Technical Acceptance Criteria:
1. Package: com.technova.promptreview.model
2. Fields:
   - private final int studentId: Unique identifier. Must be strictly positive (> 0).
   - private final String name: Full student name. Must not be null or blank (trim length > 0).
   - private final String email: Student email. Must not be null, must contain '@' with domain format matching ^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$.
   - private final double marks: Academic performance marks. Must be between 0.0 and 100.0 inclusive.
3. Immutability & Constructors:
   - Provide an all-arguments canonical constructor that enforces fail-fast validation and throws IllegalArgumentException or NullPointerException with descriptive messages.
   - All fields must be final with read-only getters. No mutable setters.
4. Object Identity Contract:
   - Implement equals() and hashCode() based exclusively on the natural business key: studentId.
   - Ensure the contract conforms to JLS §3.13 (reflexive, symmetric, transitive, consistent).
5. Diagnostic Representation:
   - Override toString() to display studentId, name, and marks, while masking the email address (e.g., j***@domain.com) to prevent sensitive PII leakage in application logs.
6. Clean Java Standards:
   - Zero external library dependencies (JDK standard library only).
   - Descriptive exceptions, clean Javadoc, and beginner-friendly readability.
```

---

## 2. Generated Improved Code (`Student.java`)

See the production implementation at [`Student.java`](file:///d:/projects/Daily-Tasks---HCL/Day-11/prompt-review-drill/src/com/technova/promptreview/model/Student.java).

Key design features:
- **Immutable Domain Model**: `final` fields prevent race conditions and unintended mutations when stored in collections.
- **Fail-Fast Validation**: Constructor aggressively rejects invalid IDs ($\le 0$), blank or whitespace-only names, malformed email regex, and out-of-range marks ($< 0.0$ or $> 100.0$).
- **Deterministic Identity**: Identity established solely on `studentId`, guaranteeing correct set containment and map deduplication.
- **Privacy-Aware `toString()`**: Email masking prevents plain-text personal identifiable information (PII) from being printed to production log aggregators.
