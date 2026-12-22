# Day 32 — Books API Connected to MySQL (JPA Entity, Repository, Derived Queries, `@Query` & Flyway)

## 1. Objective
Connect the Books REST API to a relational database (**MySQL 8** via `mysql-connector-j` & `MySQLDialect`, with an out-of-the-box runnable **H2 `MODE=MySQL`** default profile) using **Spring Data JPA** and **Flyway**:
- **Flyway Schema & Seed Migrations** (`V1__create_books_table.sql`, `V2__seed_books.sql`) validated by `spring.jpa.hibernate.ddl-auto=validate`
- **JPA Entity** (`Book`) mapped to the `books` table with `@PrePersist` defaults and unique `isbn` constraint
- **Spring Data JPA Repository** (`BookRepository`):
  - Derived queries: `findByAuthorContainingIgnoreCase`, `findByGenreIgnoreCaseAndAvailable`, `findByGenreIgnoreCase`, `findByIsbn`, `existsByIsbn`
  - Custom `@Query` methods: JPQL `findAvailablePublishedSince`, JPQL `searchByKeyword`, and native MySQL `countAvailableBooksNative`

---

## 2. Key Components
- [`V1__create_books_table.sql`](./resources/db/migration/V1__create_books_table.sql) — Flyway table DDL (`books`, `uk_books_isbn`, indexes)
- [`V2__seed_books.sql`](./resources/db/migration/V2__seed_books.sql) — Flyway seed data (`5` initial books)
- [`application-mysql.properties`](./resources/application-mysql.properties) — MySQL 8 connection & Flyway profile (`jdbc:mysql://localhost:3306/books_db`)
- [`Book.java`](./src/com/technova/booksmysql/entity/Book.java) — `@Entity` mapped to `books`
- [`BookRepository.java`](./src/com/technova/booksmysql/repository/BookRepository.java) — `JpaRepository` with `findByAuthorContainingIgnoreCase` and `@Query` methods
- [`BookService.java`](./src/com/technova/booksmysql/service/BookService.java) & [`BookController.java`](./src/com/technova/booksmysql/controller/BookController.java) — REST endpoints (`/api/books`, `/api/books/search/author`, `/api/books/search/recent-available`, `/api/books/search/keyword`)
- [`BooksMysqlFlywayTest.java`](./test/com/technova/booksmysql/BooksMysqlFlywayTest.java) — Integration tests verifying Flyway, schema validation, derived queries, `@Query`, and REST CRUD

---

## 3. Running & Testing

```powershell
# Run JUnit 5 + Flyway + Spring Data JPA integration tests
mvn test

# Run demo runner (H2 MySQL mode out of the box)
mvn -q compile exec:java

# Run directly against local MySQL 8 (requires MySQL running on localhost:3306)
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```
