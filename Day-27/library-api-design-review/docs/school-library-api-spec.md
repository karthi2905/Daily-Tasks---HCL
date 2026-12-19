# School Library REST API Design Specification

## 1. Core Resources
1. **Books** (`/api/v1/books`) — physical/digital catalog titles, ISBNs, copy counts
2. **Authors** (`/api/v1/authors`) — author directory and nested books (`/api/v1/authors/{authorId}/books`)
3. **Students** (`/api/v1/students`) — enrolled student borrowers and grade/section profiles
4. **Loans** (`/api/v1/loans`) — checkout, renewal, return, and active-loan history
5. **Fines** (`/api/v1/fines`) — overdue late fees and settlement records

---

## 2. Resource Endpoints, Methods & Status Codes

| Resource | Operation | Method & URL | Success Status | Error Statuses |
|---|---|---|---|---|
| **Books** | List / search books | `GET /api/v1/books?title=&authorId=&genre=&available=&page=0&size=20` | `200 OK` | `400 Bad Request` |
| **Books** | Get single book | `GET /api/v1/books/{id}` | `200 OK` | `404 Not Found` |
| **Books** | Add new book | `POST /api/v1/books` | `201 Created` + `Location` | `400`, `409 Conflict` (dup ISBN) |
| **Books** | Full replacement | `PUT /api/v1/books/{id}` | `200 OK` | `400`, `404` |
| **Books** | Partial update | `PATCH /api/v1/books/{id}` | `200 OK` | `400`, `404` |
| **Books** | Remove book | `DELETE /api/v1/books/{id}` | `204 No Content` | `404`, `409` (active loans) |
| **Authors** | List / create author | `GET /api/v1/authors`, `POST /api/v1/authors` | `200 OK`, `201 Created` + `Location` | `400` |
| **Authors** | Nested books by author | `GET /api/v1/authors/{id}/books`, `POST /api/v1/authors/{id}/books` | `200 OK`, `201 Created` + `Location` | `400`, `404` |
| **Students** | List / get / register | `GET /api/v1/students`, `GET /api/v1/students/{id}`, `POST /api/v1/students` | `200 OK`, `201 Created` + `Location` | `400`, `404`, `409` |
| **Students** | Student loan history | `GET /api/v1/students/{id}/loans?status=ACTIVE` | `200 OK` | `404` |
| **Loans** | Borrow a book | `POST /api/v1/loans` (`{studentId, bookId, dueDate}`) | `201 Created` + `Location` | `400`, `404`, `409` (no copies / limit reached) |
| **Loans** | Extend or return loan | `PATCH /api/v1/loans/{id}` (`{status: "RETURNED"}` or `{dueDate}`) | `200 OK` | `400`, `404`, `409` (already returned) |
| **Fines** | List student/all fines | `GET /api/v1/fines?studentId=&status=UNPAID` | `200 OK` | `400` |
| **Fines** | Pay/settle fine | `POST /api/v1/fines/{id}/payments` | `201 Created` + `Location` | `400`, `404`, `409` (already paid) |

---

## 3. Standard REST Design Rules Enforced
- **Plural Nouns Only**: Never place RPC verbs (`get`, `create`, `delete`, `update`, `list`) in URL paths.
- **Safe & Idempotent Semantics**: `GET`/`HEAD` are strictly read-only and safe; `PUT`/`DELETE` are idempotent; `POST` creates new resources/sub-resources.
- **Location Header on `201`**: Every `POST` creating a resource returns `201 Created` with `Location: /api/v1/<resource>/{id}`.
- **`204 No Content` on `DELETE`**: Deletions return `204` with an empty body.
- **RFC 9457 `ProblemDetail`**: Validation errors return `400 Bad Request`; missing resources return `404 Not Found`; business-rule collisions (duplicate ISBN, zero available copies) return `409 Conflict`.
