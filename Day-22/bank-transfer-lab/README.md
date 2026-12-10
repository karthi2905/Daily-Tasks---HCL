# Day 22 — Bank Transfer Lab (`COMMIT`, `ROLLBACK` & Two-Session `SELECT ... FOR UPDATE`)

## 1. Objective
Demonstrate **ACID transaction control** (`COMMIT` and forced-failure `ROLLBACK`) for bank account transfers, reproduce a **Lost Update** concurrency anomaly across two simultaneous database sessions, and fix it using **pessimistic row-level locking (`SELECT ... FOR UPDATE`)** in MySQL / H2 `MODE=MySQL`.

---

## 2. Scenarios & Observed Results

### 1. Atomic Bank Transfer (`COMMIT`)
- Transfers **`2500.00`** from Account `101` (Alice Sharma, `10000.00`) to Account `102` (Bob Nair, `5000.00`) inside a single transaction (`setAutoCommit(false)` $\to$ debit `101` $\to$ credit `102` $\to$ insert `transfer_audit` $\to$ `COMMIT`).
- **Result**: `101 = 7500.00`, `102 = 7500.00`; total bank liquidity (`35000.00`) is conserved.

### 2. Forced Mid-Transaction Failure (`ROLLBACK`)
- Attempts a `1500.00` transfer from `101` to `102`: debits `101` and logs an `IN_PROGRESS` audit row, then throws an `IllegalStateException` before crediting `102`.
- **`conn.rollback()`** reverts both the debit and the temporary audit row.
- **Result**: `101` remains `7500.00`, `102` remains `7500.00`, zero partial debits or orphan audit rows.

### 3. Two Sessions Demo — Lost Update (Without `FOR UPDATE`)
- **Account `103`** starts at `10000.00`. Two concurrent JDBC sessions (`MySQL-Session-A` and `MySQL-Session-B`) run under `READ COMMITTED`:
  - Session A reads `10000.00`, computes `10000.00 - 1000.00 = 9000.00`, commits.
  - Session B also reads stale `10000.00`, computes `10000.00 - 2000.00 = 8000.00`, overwrites and commits.
- **Result**: Final balance is **`8000.00`** instead of `7000.00` (Session A's `1000.00` withdrawal was lost).

### 4. Two Sessions Fix — `SELECT ... FOR UPDATE`
- **Account `104`** starts at `10000.00`. Both sessions run `SELECT balance FROM accounts WHERE account_id = 104 FOR UPDATE`:
  - Session A acquires the exclusive row lock, reads `10000.00`, updates to `9000.00`, and commits.
  - Session B blocks (`257 ms`) until Session A commits, then reads the fresh committed **`9000.00`**, subtracts `2000.00`, and commits.
- **Result**: Final balance is **`7000.00`** — zero lost updates.

---

## 3. Directory Structure

```text
Day-22/bank-transfer-lab/
├── pom.xml                                            # Maven POM (Java 17, H2 2.3.232 MySQL mode, JUnit 5)
├── run.bat                                            # Console runner / Maven test runner
├── README.md                                          # Day 22 documentation & observed results
├── .gitignore                                         # Ignores target/ and out/
├── sql/
│   ├── 01_schema_and_seed.sql                         # accounts & transfer_audit DDL + 4 seeded accounts
│   ├── 02_commit_and_rollback.sql                     # Standalone MySQL COMMIT and ROLLBACK scripts
│   └── 03_two_sessions_lost_update_and_fix.sql        # Two-terminal MySQL Session A/B walkthrough
├── src/
│   └── com/technova/banklab/
│       └── BankTransferApp.java                       # Runs COMMIT, ROLLBACK & 2-session concurrency lab
└── test/
    └── com/technova/banklab/
        └── BankTransferTest.java                      # 5 JUnit 5 tests verifying ACID & locking invariants
```

---

## 4. Running & Testing

```powershell
# Run JUnit 5 verification tests
mvn test

# Run COMMIT, ROLLBACK, Lost Update & SELECT ... FOR UPDATE demo
mvn -q compile exec:java
```

- **Test Results (`mvn test`)**: 5 tests run, 0 failures, 0 errors, 0 skipped (`BUILD SUCCESS`).
