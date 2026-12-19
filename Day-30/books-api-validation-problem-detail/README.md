# Day 30 — Books API (Bean Validation, Custom `@ValidIsbn` & `ProblemDetail`)

## 1. Objective
Add Bean Validation (`spring-boot-starter-validation`) to Books API DTOs, implement a custom **`@ValidIsbn`** constraint validating **ISBN-10** (mod-11, including `X`) and **ISBN-13** (mod-10) check digits, and wire a `@RestControllerAdvice` global exception handler returning RFC 9457 **`ProblemDetail`** (`application/problem+json`) with an `errors` list of field errors.

---

## 2. Key Components
- [`ValidIsbn.java`](./src/com/technova/booksvalidation/validation/ValidIsbn.java) & [`IsbnValidator.java`](./src/com/technova/booksvalidation/validation/IsbnValidator.java)
- [`BookCreateRequest.java`](./src/com/technova/booksvalidation/dto/BookCreateRequest.java) & [`BookPatchRequest.java`](./src/com/technova/booksvalidation/dto/BookPatchRequest.java)
- [`GlobalExceptionHandler.java`](./src/com/technova/booksvalidation/exception/GlobalExceptionHandler.java)

---

## 3. Running & Testing

```powershell
mvn test
mvn -q compile exec:java
```
