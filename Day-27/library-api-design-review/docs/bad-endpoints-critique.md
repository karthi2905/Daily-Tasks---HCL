# API Design Review: Critique & Fixes for 10 Badly Designed Endpoints

| # | Bad Endpoint | Design Flaws | Fixed RESTful Endpoint & Status |
|---|---|---|---|
| **1** | `GET /deleteBook?id=5` | Uses safe/cacheable `GET` for a destructive state change (CSRF/crawler hazard), embeds verb `deleteBook` in path, and passes resource ID via query string instead of path variable. | `DELETE /api/v1/books/5` $\to$ `204 No Content` (`404` if missing) |
| **2** | `POST /getAllStudents` | Uses non-idempotent `POST` for a read operation, puts verb `getAll` in URI, and lacks pagination support. | `GET /api/v1/students?page=0&size=20` $\to$ `200 OK` |
| **3** | `POST /books/createNewBook` | Redundant verb `createNewBook` in URI; `POST` on the plural collection `/books` already expresses creation. | `POST /api/v1/books` $\to$ `201 Created` + `Location: /api/v1/books/{id}` |
| **4** | `GET /updateLoanStatus?loanId=9&status=RETURNED` | Mutates loan state via `GET`, uses RPC verb `updateLoanStatus`, and passes mutation payload in query params instead of JSON body. | `PATCH /api/v1/loans/9` (`{"status":"RETURNED"}`) $\to$ `200 OK` |
| **5** | `GET /api/v1/Book_List` | Mixed PascalCase/snake_case (`Book_List`), singular/collective noun inconsistency, and verb-like suffix `_List`. | `GET /api/v1/books` $\to$ `200 OK` |
| **6** | `POST /students/12/returnBook?bookId=3` | RPC verb `returnBook` in URL and mixes student path with `bookId` query param instead of addressing the loan resource directly. | `PATCH /api/v1/loans/{loanId}` (`{"status":"RETURNED"}`) $\to$ `200 OK` |
| **7** | `DELETE /books/all/confirm` | Dangerous bulk-wipe endpoint exposed without scoping, non-REST `/all/confirm` action path, and ambiguous semantics. | `DELETE /api/v1/books/{id}` $\to$ `204 No Content` (single resource) |
| **8** | `PUT /loans/45/extend?days=7` *(returns `200` even if overdue/closed)* | Uses query param instead of body, verb `/extend` in path, `PUT` instead of partial `PATCH`, and masks state conflicts behind `200 OK`. | `PATCH /api/v1/loans/45` (`{"extendDays":7}`) $\to$ `200 OK` or `409 Conflict` |
| **9** | `POST /books/search` *(returns `200 {"error":"not found"}`)* | Uses `POST` for a cacheable read/filter query, `/search` verb path, and wraps an error inside HTTP `200 OK`. | `GET /api/v1/books?title=...&author=...` $\to$ `200 OK` (`[]`) or `404` on `/{id}` |
| **10** | `PATCH /fines/pay?fineId=8&amount=50` *(returns `200` empty body)* | Verb `/pay` in path, query params instead of request body, and creates a payment event via `PATCH` without returning the created payment resource/location. | `POST /api/v1/fines/8/payments` (`{"amount":50}`) $\to$ `201 Created` + `Location` |
