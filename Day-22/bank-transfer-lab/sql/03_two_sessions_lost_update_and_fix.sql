-- =============================================================================
-- Day 22: Part 2 — Two MySQL Sessions: Lost Update Demo & SELECT ... FOR UPDATE
-- Open TWO separate MySQL terminals (Session A & Session B) and interleave steps.
-- =============================================================================

-- =============================================================================
-- DEMO 1: LOST UPDATE (Without FOR UPDATE)
-- Target account: 103 (Charlie Verma, starting balance = 10000.00)
-- Session A wants to withdraw 1000.00; Session B wants to withdraw 2000.00.
-- Expected correct balance = 7000.00, but Lost Update leaves 8000.00!
-- =============================================================================

-- [Step 1 - Session A]
SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SELECT balance FROM accounts WHERE account_id = 103;
-- Session A reads: 10000.00

-- [Step 2 - Session B] (before Session A updates)
SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SELECT balance FROM accounts WHERE account_id = 103;
-- Session B ALSO reads: 10000.00 (stale read-modify-write!)

-- [Step 3 - Session A] computes 10000.00 - 1000.00 = 9000.00 and commits
UPDATE accounts SET balance = 9000.00 WHERE account_id = 103;
COMMIT;

-- [Step 4 - Session B] computes 10000.00 - 2000.00 = 8000.00 and overwrites!
UPDATE accounts SET balance = 8000.00 WHERE account_id = 103;
COMMIT;

-- [Step 5 - Verify Lost Update]
SELECT account_id, balance FROM accounts WHERE account_id = 103;
-- BUG: Balance is 8000.00 instead of 7000.00! Session A's 1000.00 withdrawal was LOST!

-- =============================================================================
-- DEMO 2: FIX WITH SELECT ... FOR UPDATE (Pessimistic Row-Level Lock)
-- Target account: 104 (Diana Menon, starting balance = 10000.00)
-- Session A withdraws 1000.00; Session B withdraws 2000.00.
-- =============================================================================

-- [Step 1 - Session A]
START TRANSACTION;
SELECT balance FROM accounts WHERE account_id = 104 FOR UPDATE;
-- Session A acquires exclusive row lock on account_id = 104 and reads 10000.00

-- [Step 2 - Session B] (while Session A has NOT committed yet)
START TRANSACTION;
SELECT balance FROM accounts WHERE account_id = 104 FOR UPDATE;
-- Session B BLOCKS here waiting for Session A's row lock to be released!

-- [Step 3 - Session A] writes 9000.00 and COMMITs (releasing the lock)
UPDATE accounts SET balance = 9000.00 WHERE account_id = 104;
COMMIT;

-- [Step 4 - Session B] UNBLOCKS immediately and reads fresh committed balance: 9000.00!
-- Session B computes 9000.00 - 2000.00 = 7000.00 and commits:
UPDATE accounts SET balance = 7000.00 WHERE account_id = 104;
COMMIT;

-- [Step 5 - Verify Fix]
SELECT account_id, balance FROM accounts WHERE account_id = 104;
-- FIXED: Balance is exactly 7000.00! Zero lost updates.
