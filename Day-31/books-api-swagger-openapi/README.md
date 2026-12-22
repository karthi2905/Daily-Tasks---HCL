# Day 31 — Books API Swagger UI, OpenAPI 3 Export & CLI Validation

## 1. Objective
Document the Books REST API with **SpringDoc OpenAPI / Swagger UI** (`springdoc-openapi-starter-webmvc-ui`), including endpoint summaries & descriptions, field-level `@Schema` descriptions & examples, and documented `200`/`201 + Location`/`204`/`400`/`404`/`409` responses, export **`openapi.json`**, and validate it with a CLI OpenAPI validator (`@apidevtools/swagger-cli` + `OpenAPIV3Parser`).

---

## 2. Key Components
- [`OpenApiConfig.java`](./src/com/technova/booksswagger/config/OpenApiConfig.java) — OpenAPI 3.0 metadata, contact, license, server, and tag config
- [`BookController.java`](./src/com/technova/booksswagger/controller/BookController.java) — `@Tag`, `@Operation`, `@Parameter`, `@ApiResponses` with `@ExampleObject` payloads
- [`BookCreateRequest.java`](./src/com/technova/booksswagger/dto/BookCreateRequest.java), [`BookPatchRequest.java`](./src/com/technova/booksswagger/dto/BookPatchRequest.java), [`Book.java`](./src/com/technova/booksswagger/model/Book.java), [`ApiErrorProblem.java`](./src/com/technova/booksswagger/dto/ApiErrorProblem.java) — `@Schema` descriptions and examples
- [`openapi.json`](./openapi.json) — Exported OpenAPI 3.0.1 specification validated via CLI (`swagger-cli validate openapi.json`) and JUnit (`OpenAPIV3Parser`)

---

## 3. Running & Validating `openapi.json`

```powershell
# Run JUnit 5 + OpenAPIV3Parser tests
mvn test

# Start app, verify Swagger UI & export openapi.json
mvn -q compile exec:java

# Validate exported openapi.json via CLI validator
npx --yes @apidevtools/swagger-cli validate openapi.json
```
