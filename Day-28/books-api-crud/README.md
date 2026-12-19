# Day 28 — Books REST API (In-Memory CRUD, Search, `201 + Location` & `204`)

## 1. Objective
Build an in-memory Books REST API backed by `ConcurrentHashMap` + `AtomicLong` supporting full CRUD operations, multi-criteria query parameter search (`title`, `author`, `genre`, `available`), `201 Created` with `Location` header on `POST`, `204 No Content` on `DELETE`, and a Postman collection (`postman/Day-28-Books-API.postman_collection.json`).

---

## 2. Endpoints
- `GET /api/books?title=&author=&genre=&available=` $\to$ `200 OK`
- `GET /api/books/{id}` $\to$ `200 OK` / `404 Not Found`
- `POST /api/books` $\to$ `201 Created` + `Location: .../api/books/{id}`
- `PUT /api/books/{id}` $\to$ `200 OK` / `404 Not Found`
- `DELETE /api/books/{id}` $\to$ `204 No Content` / `404 Not Found`

---

## 3. Running & Testing

```powershell
mvn test
mvn -q compile exec:java
```

Import [`postman/Day-28-Books-API.postman_collection.json`](./postman/Day-28-Books-API.postman_collection.json) into Postman and run `mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8080"` to test interactively.
