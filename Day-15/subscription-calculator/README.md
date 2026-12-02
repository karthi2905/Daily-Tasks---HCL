# Day 15 — Subscription Calculator (`java.time` & `Optional` Lookup Refactoring)

## 1. Objective
Build a **Subscription Calculator** using `java.time` (`ZonedDateTime`, `ZoneId`, `ZoneOffset`, `ChronoUnit`, `Duration`) and refactor a null-returning lookup service to use `Optional` and `orElseThrow` with a custom domain exception:
- **Expiry Date Calculation**: Computes calendar-accurate expiry timestamps (`plusMonths`) including month-end clamping (e.g., `2026-01-31` + 1 month $\to$ `2026-02-28`).
- **Days Remaining & Grace Periods**: Evaluates `ChronoUnit.DAYS.between(...)`, exact `Duration`, remaining grace-window days, and lifecycle status (`ACTIVE`, `EXPIRING_SOON`, `IN_GRACE_PERIOD`, `EXPIRED`).
- **IST $\leftrightarrow$ UTC Conversions**: Converts timestamps cleanly between `Asia/Kolkata` (`IST`, `+05:30`) and `ZoneOffset.UTC` (`Z`) via `withZoneSameInstant`, preserving the exact `Instant` across midnight date rollovers.
- **Null-Safe `Optional` Refactoring**: Contrasts `LegacyNullLookupService` (returning raw `null`) with `SubscriptionLookupService` returning `Optional<Subscription>` / `Optional<SubscriptionSummary>` and failing fast via `.orElseThrow(...)` with `SubscriptionNotFoundException`.

---

## 2. Directory Structure

```text
Day-15/subscription-calculator/
├── pom.xml                                              # Maven POM (Java 17 target, JUnit 5)
├── run.bat                                              # Direct javac + app / Maven test runner
├── README.md                                            # Day 15 documentation & observed output
├── .gitignore                                           # Ignores target/ and out/
├── src/
│   └── com/
│       └── technova/
│           └── subscription/
│               ├── exception/
│               │   └── SubscriptionNotFoundException.java # Custom RuntimeException with lookupKey
│               ├── model/
│               │   ├── Subscription.java                # Immutable IST-anchored subscription entity
│               │   ├── SubscriptionPlan.java            # MONTHLY, QUARTERLY, ANNUAL tiers & grace days
│               │   ├── SubscriptionStatus.java          # ACTIVE, EXPIRING_SOON, IN_GRACE_PERIOD, EXPIRED
│               │   └── SubscriptionSummary.java         # Record holding IST/UTC dates & status metrics
│               ├── service/
│               │   ├── SubscriptionCalculator.java      # java.time expiry, grace, days & IST/UTC engine
│               │   ├── LegacyNullLookupService.java     # Deprecated null-returning baseline service
│               │   └── SubscriptionLookupService.java   # Optional-returning service + orElseThrow
│               └── app/
│                   └── SubscriptionCalculatorApplication.java # Formatted console demo
└── test/
    └── com/
        └── technova/
            └── subscription/
                └── SubscriptionCalculatorTest.java      # 8 JUnit 5 tests covering dates, zones & Optional
```

---

## 3. Running & Testing

```powershell
# Run all 8 JUnit 5 tests
mvn test

# Run the console subscription calculator & lookup refactoring demo
mvn exec:java
```

Or via batch script:
```cmd
run.bat
run.bat --test
```

---

## 4. Observed Output

Reference Time: `2026-03-15 10:30 IST` (`2026-03-15 05:00 Z`)

- `SUB-101` (`Aarav Sharma`, `ANNUAL`): Expiry `2026-06-01 09:00 IST` (`03:30 Z`) — `78` days remaining, `14` grace days, `ACTIVE`
- `SUB-102` (`Bhavya Nair`, `MONTHLY`): Expiry `2026-03-20 02:15 IST` (`2026-03-19 20:45 Z`) — `5` days remaining, `5` grace days, `EXPIRING_SOON`
- `SUB-103` (`Chirag Patel`, `QUARTERLY`): Expiry `2026-03-12 14:00 IST` (`08:30 Z`) — `-3` days remaining, `4` grace days left, `IN_GRACE_PERIOD`
- `SUB-104` (`Divya Iyer`, `MONTHLY`): Expiry `2026-02-28 18:45 IST` (`13:15 Z`) — `-15` days remaining, `0` grace days left, `EXPIRED`
- `SUB-105` (`Eshan Verma`, `MONTHLY`): Expiry `2026-02-10 11:00 IST` (`05:30 Z`) — `-33` days remaining, `0` grace days left, `EXPIRED`
- **IST $\leftrightarrow$ UTC Midnight Rollover**: `2026-02-20 02:15 IST` $\to$ `2026-02-19 20:45 Z` $\to$ `2026-02-20 02:15 IST`
- **Lookup Refactoring**: `LegacyNullLookupService.findById("SUB-999")` returns `null`, whereas `SubscriptionLookupService.getByIdOrThrow("SUB-999")` throws `SubscriptionNotFoundException` (`key=SUB-999`).
- **Test Results (`mvn test`)**: 8 tests run, 0 failures, 0 errors, 0 skipped.
