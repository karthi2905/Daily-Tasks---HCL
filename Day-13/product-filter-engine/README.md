# Day 13 — Product Filter Engine: Functional Interfaces & Method References

## 1. Objective
Build a high-performance **Product Filter Engine** demonstrating modern Java Functional Programming:
- **`Predicate<Product>`**: Reusable, parameterized predicates composed via `.and()`, `.or()`, and `.negate()`.
- **`Function<T, R>`**: Multi-stage transformation pipelines composed using `.andThen()`.
- **`Consumer<Product>`**: Decoupled presentation and iteration consumers.
- **`Supplier<List<Product>>`**: On-demand dataset generation.
- **Method References**: Rigorous refactoring of eligible lambda expressions to idiomatic method references (`Class::instanceMethod`, `instance::method`, `Class::staticMethod`), accompanied by a syntax equivalence audit.

---

## 2. Directory Structure

```text
Day-13/product-filter-engine/
├── pom.xml                                   # Clean Maven POM (Java 17/21, JUnit 5)
├── run.bat                                   # Universal compilation, test, and console runner
├── README.md                                 # Day 13 documentation, method reference audit, test results
├── .gitignore                                # Build artifact ignores (out/, target/)
├── src/
│   └── com/
│       └── technova/
│           └── productfilter/
│               ├── model/
│               │   └── Product.java          # Immutable domain entity with BigDecimal price
│               ├── util/
│               │   └── ProductDefaults.java  # Supplier<List<Product>> generating 10 test products
│               ├── service/
│               │   └── ProductFilterService.java # Predicates, Function chains, and Consumers
│               └── app/
│                   └── ProductFilterApplication.java # 9-step demonstration application
└── test/
    └── com/
        └── technova/
            └── productfilter/
                └── ProductFilterTest.java    # 11 comprehensive JUnit 5 unit tests
```

---

## 3. Java Runtime & Compilation Commands

- **Java Version**: JDK 25 LTS / Java 17+ Target
- **Maven Version**: Apache Maven 3.9.11

### Maven Lifecycle
```powershell
# Run 11 automated unit tests
mvn test

# Run interactive application demonstration
mvn exec:java
```

### Direct Script Execution
```cmd
# Run console demonstration
run.bat

# Run automated test suite
run.bat --test
```

---

## 4. Functional Concepts Breakdown

### A. Composed Predicates (`Predicate<T>`)
A `Predicate<T>` represents a boolean-valued function of one argument. The engine provides factory methods yielding predicates:
- `minPrice(BigDecimal min)`: `p -> p.getPrice().compareTo(min) >= 0`
- `maxPrice(BigDecimal max)`: `p -> p.getPrice().compareTo(max) <= 0`
- `category(String cat)`: Case-insensitive category match
- `inStock()`: `Product::isInStock`

Predicates are composed mathematically:
- **`p1.and(p2)`**: Short-circuiting logical AND ($\land$). Both conditions must be met.
- **`p1.or(p2)`**: Short-circuiting logical OR ($\lor$). Satisfies either condition.
- **`p1.negate()`**: Logical NOT ($\neg$). Inverts the predicate condition (e.g., `inStock().negate()` matches out-of-stock items).

### B. Function Transformation Pipelines (`Function<T, R>`)
Functions represent transformations from input $T$ to result $R$. Multiple transformations are composed via `andThen(after)`:
$$\text{Product} \xrightarrow{\text{EXTRACT\_NORMALIZED\_NAME}} \text{String} \xrightarrow{\text{FORMAT\_DISPLAY\_BADGE}} \text{String} \xrightarrow{\text{APPEND\_CATALOG\_ID}} \text{Display Label}$$
Execution is strictly sequential from left to right.

### C. Consumer & Supplier Decoupling
- **`Supplier<List<Product>>`**: Generates a collection on-demand without accepting arguments (`() -> T`). Each invocation of `ProductDefaults.INSTANCE.get()` constructs a fresh, unmodifiable list, ensuring test isolation.
- **`Consumer<Product>`**: Accepts an argument and executes side effects (`T -> void`). Keeps presentation formatting completely separate from the filtering engine.

---

## 5. Method Reference Refactoring Audit

Every lambda expression in the codebase was inspected against JLS §15.13 rules.

### Eligible Method Reference Rewrites (4 Applied)

| # | Original Lambda Expression | Rewritten Method Reference | Reference Kind | Equivalence Rationale |
|:---:|---|---|---|---|
| **1** | `product -> product.isInStock()` | `Product::isInStock` | Reference to an instance method of an arbitrary object of a particular type | The functional interface `Predicate<Product>` matches `boolean Product.isInStock()`. The single argument becomes the target receiver. |
| **2** | `product -> product.getName()` | `Product::getName` | Reference to an instance method of an arbitrary object of a particular type | The functional interface `Function<Product, String>` matches `String Product.getName()`. |
| **3** | `product -> product.getCategory()` | `Product::getCategory` | Reference to an instance method of an arbitrary object of a particular type | Used in Stream mapping to extract category strings. |
| **4** | `product -> System.out.println(product)` | `System.out::println` | Reference to an instance method of an existing object | Target receiver `System.out` is an existing object; `PrintStream.println(Object)` accepts the product parameter directly. |

### Lambdas Retained (Where Method References Are Not Applicable)

| Lambda Expression | Why Lambda Syntax Is Genuinely Required |
|---|---|
| `product -> product.getPrice().compareTo(min) >= 0` | Captures external parameter `min`, performs method call on nested property `getPrice()`, and evaluates binary comparison operator `>= 0`. Cannot be represented by a single method reference. |
| `product -> product.getCategory().equalsIgnoreCase(trimmed)` | Captures external parameter `trimmed` and evaluates a two-argument comparison across nested method calls. |
| `name -> "[TECHNOVA VERIFIED] " + name` | String concatenation with literal prefix; no preexisting standard method matches this logic. |
| `label -> label + " (SKU-" + Math.abs(label.hashCode() % 1000) + ")"` | Complex mathematical expression computing a hash-based SKU suffix. |

---

## 6. Actual Sample Console Output

```text
================================================================================
   Day 13 — Product Filter Engine: Functional Interfaces & Method References    
================================================================================

--- 1. Default Products Supplied by Supplier ---
Supplier generated 10 default products on demand.

--- 2. All Products in Catalog (Consumer-based tabular printing) ---
  +------+--------------------------------+--------------+-----------+------------+
  | ID   | Product Name                   | Category     | Price     | Status     |
  +------+--------------------------------+--------------+-----------+------------+
  | #1   | UltraVision 4K Monitor         | Electronics  | $  399.99 | IN STOCK   |
  | #2   | ErgoComfort Mesh Chair         | Furniture    | $  249.50 | IN STOCK   |
  | #3   | NoiseCancel Pro Headphones     | Audio        | $  179.00 | OUT OF STOCK |
  | #4   | ThunderBolt 4 Docking Station  | Electronics  | $  199.99 | IN STOCK   |
  | #5   | Solid Oak Executive Desk       | Furniture    | $  850.00 | OUT OF STOCK |
  | #6   | Mechanical Keyboard RGB        | Electronics  | $  129.99 | IN STOCK   |
  | #7   | Studio Monitor Speakers        | Audio        | $  349.00 | IN STOCK   |
  | #8   | Ergonomic Vertical Mouse       | Electronics  | $   49.99 | IN STOCK   |
  | #9   | Wireless Lavalier Mic          | Audio        | $   89.95 | IN STOCK   |
  | #10  | Steel Filing Cabinet           | Office       | $  149.00 | OUT OF STOCK |
  +------+--------------------------------+--------------+-----------+------------+

--- 3. Price Filtering: Products between $100.00 and $300.00 ---
  +------+--------------------------------+--------------+-----------+------------+
  | ID   | Product Name                   | Category     | Price     | Status     |
  +------+--------------------------------+--------------+-----------+------------+
  | #2   | ErgoComfort Mesh Chair         | Furniture    | $  249.50 | IN STOCK   |
  | #3   | NoiseCancel Pro Headphones     | Audio        | $  179.00 | OUT OF STOCK |
  | #4   | ThunderBolt 4 Docking Station  | Electronics  | $  199.99 | IN STOCK   |
  | #6   | Mechanical Keyboard RGB        | Electronics  | $  129.99 | IN STOCK   |
  | #10  | Steel Filing Cabinet           | Office       | $  149.00 | OUT OF STOCK |
  +------+--------------------------------+--------------+-----------+------------+

--- 6. Composed Predicate Filtering ---
6A. Composed AND: Electronics + In Stock + Price <= $200.00
  +------+--------------------------------+--------------+-----------+------------+
  | ID   | Product Name                   | Category     | Price     | Status     |
  +------+--------------------------------+--------------+-----------+------------+
  | #4   | ThunderBolt 4 Docking Station  | Electronics  | $  199.99 | IN STOCK   |
  | #6   | Mechanical Keyboard RGB        | Electronics  | $  129.99 | IN STOCK   |
  | #8   | Ergonomic Vertical Mouse       | Electronics  | $   49.99 | IN STOCK   |
  +------+--------------------------------+--------------+-----------+------------+
```

---

## 7. Actual Unit Test Results

```text
-------------------------------------------------------
 T E S T S
-------------------------------------------------------
Running com.technova.productfilter.ProductFilterTest
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.114 s -- in com.technova.productfilter.ProductFilterTest

Results:
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 8. Known Limitations
- Filtering operates sequentially in-memory; for extremely large catalogs (millions of records), `.parallelStream()` or database pushdown indexing would be appropriate.
- Currency display formatting defaults to standard USD (`$`) format; multi-currency localization via `java.util.Currency` can be added for international deployments.
