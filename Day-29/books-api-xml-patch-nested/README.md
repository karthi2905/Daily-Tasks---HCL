# Day 29 — Books API (JSON/XML `Accept` Header, `PATCH` & Nested `/authors/{id}/books`)

## 1. Objective
Extend the Day 28 Books API with:
- **Content Negotiation (`Accept` Header)**: Supports both `application/json` and `application/xml` (`jackson-dataformat-xml` + `@JacksonXmlRootElement`).
- **Partial Updates (`PATCH /books/{id}`)**: Updates only provided non-null fields while preserving untouched attributes.
- **Nested Author Endpoints**: `GET /authors/{id}/books` and `POST /authors/{id}/books` (`201 Created` + `Location` header, `404` for unknown author).

---

## 2. Running & Testing

```powershell
mvn test
mvn -q compile exec:java
```
