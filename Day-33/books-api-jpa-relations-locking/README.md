# Day 33 — Books API: Author–Book Relations, Pagination, N+1 Fetch Join, Transactional Borrow & `@Version`

## 1. Objective
Extend the Flyway/JPA Books API with relational modeling, query optimization, transaction management, and optimistic locking:
1. **Author $\leftrightarrow$ Book Bidirectional Mapping (`@OneToMany` / `@ManyToOne`)**: `Author` (`1:N`) and `Book` (`N:1`, lazy `FetchType.LAZY` FK `author_id`) with helper methods (`addBook` / `removeBook`).
2. **Paginated & Sorted Listing (`Pageable`)**: `GET /api/books?page=0&size=3&sort=publishedYear,desc` backed by `findAllPagedWithAuthor(Pageable)` (`JOIN FETCH b.author` + explicit `countQuery`).
3. **Fixing N+1 Queries with `JOIN FETCH`**: Compares Hibernate SQL `Statistics.getPrepareStatementCount()` between naive lazy loading (`N+1` queries) and `JOIN FETCH b.author` (`1` single SQL query).
4. **Transactional `borrow()` with Rollback on Failure (`@Transactional`)**: Atomically decrements `available_copies` and inserts a `borrow_records` audit row; rolls back both tables if `BorrowProcessingException` is thrown after the writes.
5. **`@Version` Optimistic Locking Conflict Demo**: Concurrent readers loading the same `@Version` row collide when the second writer commits with a stale version (`ObjectOptimisticLockingFailureException` $\to$ HTTP `409 Conflict` `ProblemDetail`).

---

## 2. Key Files
- [`V1__create_library_schema.sql`](./resources/db/migration/V1__create_library_schema.sql) & [`V2__seed_authors_and_books.sql`](./resources/db/migration/V2__seed_authors_and_books.sql) — `authors`, `books` (`version`, `available_copies`, `author_id` FK), and `borrow_records`
- [`Author.java`](./src/com/technova/booksrel/entity/Author.java), [`Book.java`](./src/com/technova/booksrel/entity/Book.java), [`BorrowRecord.java`](./src/com/technova/booksrel/entity/BorrowRecord.java) — JPA entities
- [`BookRepository.java`](./src/com/technova/booksrel/repository/BookRepository.java) & [`AuthorRepository.java`](./src/com/technova/booksrel/repository/AuthorRepository.java) — `JOIN FETCH`, `Pageable`, and baseline queries
- [`LibraryService.java`](./src/com/technova/booksrel/service/LibraryService.java) & [`LibraryController.java`](./src/com/technova/booksrel/controller/LibraryController.java) — Pagination, N+1 diagnostics, `@Transactional` borrow, and `@Version` updates
- [`BooksDay33Test.java`](./test/com/technova/booksrel/BooksDay33Test.java) — 5 JUnit 5 + `MockMvc` tests proving every behavior

---

## 3. Running & Testing

```powershell
# Run JUnit 5 integration suite (Author <-> Book, Pageable, N+1 fix, Borrow rollback, @Version conflict)
mvn test

# Run demo runner (prints Flyway + JPA N+1 vs JOIN FETCH, Borrow rollback & @Version conflict)
mvn -q compile exec:java
```
