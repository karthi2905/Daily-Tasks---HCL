-- =============================================================================
-- Day 22: Part 1 — Atomic Transfer with COMMIT & Forced Failure with ROLLBACK
-- Run in MySQL after executing 01_schema_and_seed.sql
-- =============================================================================

-- Initial check
SELECT account_id, holder_name, balance FROM accounts WHERE account_id IN (101, 102);

-- -----------------------------------------------------------------------------
-- CASE A: Successful Bank Transfer (2500.00 from Alice 101 -> Bob 102) + COMMIT
-- -----------------------------------------------------------------------------
START TRANSACTION;

UPDATE accounts
SET balance = balance - 2500.00, updated_at = CURRENT_TIMESTAMP
WHERE account_id = 101 AND balance >= 2500.00;

UPDATE accounts
SET balance = balance + 2500.00, updated_at = CURRENT_TIMESTAMP
WHERE account_id = 102;

INSERT INTO transfer_audit (from_account_id, to_account_id, amount, status, remarks)
VALUES (101, 102, 2500.00, 'COMMITTED', 'Salary reimbursement transfer');

COMMIT;

-- Expected: 101 = 7500.00, 102 = 7500.00 (Total = 15000.00 conserved)
SELECT account_id, holder_name, balance FROM accounts WHERE account_id IN (101, 102);

-- -----------------------------------------------------------------------------
-- CASE B: Forced Failure Mid-Transaction + ROLLBACK
-- Debit succeeds, then downstream validation/credit fails -> ROLLBACK restores!
-- -----------------------------------------------------------------------------
START TRANSACTION;

UPDATE accounts
SET balance = balance - 1500.00, updated_at = CURRENT_TIMESTAMP
WHERE account_id = 101;

-- Simulated forced failure (e.g. destination account 999 does not exist / crash)
-- In MySQL / JDBC, the error triggers ROLLBACK:
ROLLBACK;

-- Expected: 101 still = 7500.00, 102 still = 7500.00 (Zero partial debit)
SELECT account_id, holder_name, balance FROM accounts WHERE account_id IN (101, 102);
