# Day 17 — Shape & Invoice Lab (Java 21 Sealed Types, Pattern Switch, Text Blocks & `List.of`)

## 1. Objective
Demonstrate Modern Java (11–21) language and collection features in a cohesive **Shape & Invoice Lab**:
- **Sealed Interface & Records**: `sealed interface Shape permits Circle, Rectangle, Triangle` implemented by validated immutable `record` classes.
- **Exhaustive Pattern-Matching `switch`**: `ShapeAreaCalculator` uses record deconstruction patterns (`case Circle(double r) -> ...`, `case Rectangle(double w, double h) -> ...`, `case Triangle(double b, double h) -> ...`) with compile-time exhaustiveness and no `default` branch.
- **Text-Block Invoice Email Template**: `InvoiceEmailFormatter` renders a formatted multi-line invoice email using a Java Text Block (`""" ... """`) and `.formatted(...)`.
- **Unmodifiable `List.of` Behavior**: Demonstrates `UnsupportedOperationException` when attempting `add()`, `remove()`, or `set()` on `List.of(...)`.
- **Unicode-Aware Input Cleaning**: `InputSanitizer` cleans user strings with `String.strip()` and validates/filters empty inputs with `String.isBlank()`.

---

## 2. Directory Structure

```text
Day-17/shape-invoice-lab/
├── pom.xml                                                 # Maven POM (Java 21 target, JUnit 5)
├── run.bat                                                 # Direct javac --release 21 + app / Maven test runner
├── README.md                                               # Day 17 documentation & observed output
├── .gitignore                                              # Ignores target/ and out/
├── src/
│   └── com/
│       └── technova/
│           └── shapeinvoice/
│               ├── model/
│               │   ├── Shape.java                          # sealed interface Shape
│               │   ├── Circle.java                         # record Circle(double radius)
│               │   ├── Rectangle.java                      # record Rectangle(double width, double height)
│               │   └── Triangle.java                       # record Triangle(double base, double height)
│               ├── service/
│               │   ├── ShapeAreaCalculator.java            # Exhaustive pattern-matching switch for area & description
│               │   ├── InputSanitizer.java                 # strip() & isBlank() user input sanitization
│               │   └── InvoiceEmailFormatter.java          # Text-block invoice email renderer
│               └── app/
│                   └── ShapeInvoiceApplication.java        # Console runner demonstrating all features
└── test/
    └── com/
        └── technova/
            └── shapeinvoice/
                └── ShapeInvoiceTest.java                   # 5 JUnit 5 tests covering switch, List.of, strip/isBlank & email
```

---

## 3. Running & Testing

```powershell
# Run all 5 JUnit 5 tests
mvn test

# Run the console Shape & Invoice Lab demo
mvn exec:java
```

Or via batch script:
```cmd
run.bat
run.bat --test
```

---

## 4. Observed Output

- **Areas (`ShapeAreaCalculator`)**:
  - `Circle (r=5.00)` $\to$ `78.54`
  - `Rectangle (4.00 x 6.00)` $\to$ `24.00`
  - `Triangle (b=6.00, h=4.00)` $\to$ `12.00`
  - Total Surface Area: `114.54 sq.u` (`\$1431.75` at `\$12.50` / sq.u)
- **Input Cleaning**: `"\u2003  Aarav Sharma \t\n"` $\to$ `"Aarav Sharma"`; blank Unicode note falls back to `"Standard dispatch"`.
- **Immutable `List.of`**: `add()` and `remove()` throw `UnsupportedOperationException`.
- **Test Results (`mvn test`)**: 5 tests run, 0 failures, 0 errors, 0 skipped.
