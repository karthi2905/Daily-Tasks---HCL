# Day 11 — Vague Prompt Baseline

## 1. Exact Prompt Used

```text
Create a Student class in Java.
```

## 2. Provenance & Execution Note
*Locally created baseline inspired by typical output generated from an underspecified prompt (no external AI transcript fabricated).*

---

## 3. Generated Baseline Code

```java
package com.technova.promptreview.baseline;

public class Student {
    public int id;
    public String name;
    public String email;
    public double marks;

    public Student() {
    }

    public Student(int id, String name, String email, double marks) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.marks = marks;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", marks=" + marks +
                '}';
    }
}
```

---

## 4. Architectural Deficiencies in the Baseline

1. **Lack of Encapsulation**: Fields are declared `public`, or setters allow unrestricted post-construction mutations without invariants.
2. **Missing Input Validation**: Allows negative student IDs (`-5`), null or whitespace-only names (`""`), malformed email addresses (`"foo@"`), and out-of-range marks (`-50` or `999.0`).
3. **No Object Identity (`equals` / `hashCode`)**: Relies on default `java.lang.Object` reference identity. Two student instances representing the same matriculated ID will fail `set.contains()` or `map.containsKey()`.
4. **Information Disclosure in `toString()`**: Prints raw email address and internal attributes indiscriminately, violating masking best practices for enterprise audit logs.
5. **Absence of Thread Safety & Mutability**: Mutable state without synchronization makes sharing instances across concurrent collections dangerous.
