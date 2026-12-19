# Day 27 — School Library REST API Design Review

## 1. Objective
Design a clean REST API for a **School Library** domain on paper (resources, URLs, HTTP methods, and status codes) and critique **10 poorly designed anti-pattern endpoints** (starting with `GET /deleteBook?id=5`), providing compliant RESTful replacements.

---

## 2. Documentation & Verification
- **School Library REST Specification**: [`docs/school-library-api-spec.md`](./docs/school-library-api-spec.md)
- **10 Bad Endpoints Critique & Fixes**: [`docs/bad-endpoints-critique.md`](./docs/bad-endpoints-critique.md)
- **Automated REST Lint Runner**: [`ApiDesignReviewApp.java`](./src/com/technova/apireview/ApiDesignReviewApp.java) & [`ApiDesignReviewTest.java`](./test/com/technova/apireview/ApiDesignReviewTest.java)

```powershell
mvn test
mvn -q compile exec:java
```
