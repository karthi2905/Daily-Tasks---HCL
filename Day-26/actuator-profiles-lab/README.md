# Day 26 — Spring Boot Web, Actuator, `@ConfigurationProperties` & Profiles (`--debug`)

## 1. Objective
Build a Spring Boot application combining `spring-boot-starter-web` and `spring-boot-starter-actuator` that externalises **3 settings** (`appName`, `maxBooksPerLoan`, `auditEnabled`) via `@ConfigurationProperties(prefix = "library.platform")`, switches values cleanly between `dev` and `prod` profiles, and inspects the auto-configuration `ConditionEvaluationReport` (`--debug` / `/actuator/conditions`).

---

## 2. Externalised Settings (`LibraryPlatformProperties`)

| Property (`library.platform.*`) | `dev` Profile (`application-dev.yml`) | `prod` Profile (`application-prod.yml`) |
|---|---|---|
| `app-name` | `TechNova Library [DEV Sandbox]` | `TechNova Library [PROD Enterprise]` |
| `max-books-per-loan` | `10` | `5` |
| `audit-enabled` | `false` | `true` |

---

## 3. Running & Inspecting Auto-Configuration (`--debug`)

```powershell
# Run JUnit 5 verification tests (dev, prod, /actuator/health, /actuator/conditions)
mvn test

# Run console demo (boots dev + prod profiles & prints ConditionEvaluationReport)
mvn -q compile exec:java

# Or capture full Spring Boot --debug auto-configuration report directly:
mvn spring-boot:run "-Dspring-boot.run.arguments=--debug"
```
