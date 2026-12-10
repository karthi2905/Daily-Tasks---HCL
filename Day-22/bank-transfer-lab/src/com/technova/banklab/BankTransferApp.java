package com.technova.banklab;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Day 22 Lab: Bank Transfer Transactions, Forced Rollback & Row-Level Locking.
 *
 * Demonstrates:
 *  1. Atomic bank transfer with COMMIT
 *  2. Forced mid-transaction failure with ROLLBACK (preserving balances)
 *  3. Two concurrent database sessions reproducing a Lost Update (READ COMMITTED)
 *  4. Two concurrent database sessions fixing the Lost Update with SELECT ... FOR UPDATE
 */
public class BankTransferApp {

    public static final String DEFAULT_JDBC_URL =
            "jdbc:h2:mem:bank_day22;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";

    public record ConcurrentSessionResult(
            BigDecimal sessionARead,
            BigDecimal sessionBRead,
            BigDecimal finalBalance,
            long sessionBWaitMillis
    ) {}

    public static void main(String[] args) throws Exception {
        String url = System.getProperty("banklab.url", DEFAULT_JDBC_URL);
        String user = System.getProperty("banklab.user", "sa");
        String password = System.getProperty("banklab.password", "");

        try (Connection setupConn = DriverManager.getConnection(url, user, password)) {
            executeSqlFile(setupConn, Path.of("sql", "01_schema_and_seed.sql"));

            System.out.println("=======================================================================================");
            System.out.println("  DAY 22: BANK TRANSFER LAB — COMMIT, ROLLBACK & TWO-SESSION SELECT ... FOR UPDATE");
            System.out.println("=======================================================================================");

            printBalances(setupConn, "INITIAL SEEDED BALANCES");

            // 1. Atomic transfer with COMMIT
            System.out.println("\n--- [1] BANK TRANSFER WITH COMMIT (Alice 101 -> Bob 102 : 2500.00) ---");
            transferWithCommit(setupConn, 101, 102, new BigDecimal("2500.00"), "Salary reimbursement");
            printBalances(setupConn, "AFTER COMMITTED TRANSFER");

            // 2. Forced failure with ROLLBACK
            System.out.println("\n--- [2] FORCED FAILURE MID-TRANSACTION WITH ROLLBACK (101 -> 102 : 1500.00) ---");
            try {
                transferWithForcedFailure(setupConn, 101, 102, new BigDecimal("1500.00"));
            } catch (IllegalStateException ex) {
                System.out.println("  [CAUGHT FAILURE] " + ex.getMessage());
                System.out.println("  [ACTION]         conn.rollback() executed -> zero partial debit persisted.");
            }
            printBalances(setupConn, "AFTER FORCED FAILURE ROLLBACK");

            // 3. Two sessions: Lost Update without FOR UPDATE
            System.out.println("\n--- [3] TWO SESSIONS DEMO: LOST UPDATE WITHOUT FOR UPDATE (Account 103) ---");
            ConcurrentSessionResult lostUpdate = runTwoSessionWithdrawals(
                    url, user, password, 103,
                    new BigDecimal("1000.00"), new BigDecimal("2000.00"), false
            );
            System.out.printf("  Session A read=%s, withdrew 1000.00%n", lostUpdate.sessionARead());
            System.out.printf("  Session B read=%s (STALE!), withdrew 2000.00%n", lostUpdate.sessionBRead());
            System.out.printf("  Final Balance (Account 103): %s  [EXPECTED: 7000.00 -> LOST 1000.00!]%n",
                    lostUpdate.finalBalance());

            // 4. Two sessions: Fixed with SELECT ... FOR UPDATE
            System.out.println("\n--- [4] TWO SESSIONS FIX: SELECT ... FOR UPDATE LOCKING (Account 104) ---");
            ConcurrentSessionResult fixed = runTwoSessionWithdrawals(
                    url, user, password, 104,
                    new BigDecimal("1000.00"), new BigDecimal("2000.00"), true
            );
            System.out.printf("  Session A locked row & read=%s, withdrew 1000.00 -> committed 9000.00%n",
                    fixed.sessionARead());
            System.out.printf("  Session B waited %d ms for lock, then read=%s (FRESH!), withdrew 2000.00%n",
                    fixed.sessionBWaitMillis(), fixed.sessionBRead());
            System.out.printf("  Final Balance (Account 104): %s  [EXACT & CONSISTENT!]%n",
                    fixed.finalBalance());

            printAuditLog(setupConn);
        }
    }

    public static void executeSqlFile(Connection conn, Path path) throws IOException, SQLException {
        String raw = Files.readString(path, StandardCharsets.UTF_8);
        StringBuilder cleaned = new StringBuilder();
        for (String line : raw.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                cleaned.append(line).append('\n');
            }
        }
        try (Statement stmt = conn.createStatement()) {
            for (String statement : cleaned.toString().split(";")) {
                String sql = statement.trim();
                if (!sql.isEmpty()) {
                    stmt.execute(sql);
                }
            }
        }
    }

    public static void transferWithCommit(Connection conn, int fromId, int toId,
                                          BigDecimal amount, String remarks) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        boolean oldAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            int debited;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance - ?, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE account_id = ? AND balance >= ?")) {
                ps.setBigDecimal(1, amount);
                ps.setInt(2, fromId);
                ps.setBigDecimal(3, amount);
                debited = ps.executeUpdate();
            }
            if (debited == 0) {
                throw new IllegalStateException("Insufficient funds or missing source account: " + fromId);
            }

            int credited;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance + ?, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE account_id = ?")) {
                ps.setBigDecimal(1, amount);
                ps.setInt(2, toId);
                credited = ps.executeUpdate();
            }
            if (credited == 0) {
                throw new IllegalStateException("Missing destination account: " + toId);
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO transfer_audit (from_account_id, to_account_id, amount, status, remarks) " +
                    "VALUES (?, ?, ?, 'COMMITTED', ?)")) {
                ps.setInt(1, fromId);
                ps.setInt(2, toId);
                ps.setBigDecimal(3, amount);
                ps.setString(4, remarks);
                ps.executeUpdate();
            }

            conn.commit();
            System.out.printf("  [COMMIT] Transferred %s from %d -> %d.%n", amount, fromId, toId);
        } catch (Exception ex) {
            conn.rollback();
            if (ex instanceof SQLException sqlEx) {
                throw sqlEx;
            }
            if (ex instanceof RuntimeException runEx) {
                throw runEx;
            }
            throw new RuntimeException(ex);
        } finally {
            conn.setAutoCommit(oldAutoCommit);
        }
    }

    public static void transferWithForcedFailure(Connection conn, int fromId, int toId,
                                                 BigDecimal amount) throws SQLException {
        boolean oldAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance - ?, updated_at = CURRENT_TIMESTAMP WHERE account_id = ?")) {
                ps.setBigDecimal(1, amount);
                ps.setInt(2, fromId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO transfer_audit (from_account_id, to_account_id, amount, status, remarks) " +
                    "VALUES (?, ?, ?, 'IN_PROGRESS', 'Before simulated crash')")) {
                ps.setInt(1, fromId);
                ps.setInt(2, toId);
                ps.setBigDecimal(3, amount);
                ps.executeUpdate();
            }

            // Forced failure before crediting destination account!
            throw new IllegalStateException("Forced ledger failure after debiting account " + fromId);
        } catch (Exception ex) {
            conn.rollback();
            if (ex instanceof SQLException sqlEx) {
                throw sqlEx;
            }
            if (ex instanceof RuntimeException runEx) {
                throw runEx;
            }
            throw new RuntimeException(ex);
        } finally {
            conn.setAutoCommit(oldAutoCommit);
        }
    }

    /**
     * Opens two separate JDBC Connections (Session A & Session B) concurrently:
     *  - When {@code useForUpdate == false}: both sessions read the same initial balance,
     *    causing Session B to overwrite Session A's withdrawal (Lost Update).
     *  - When {@code useForUpdate == true}: Session A acquires a row lock via
     *    {@code SELECT ... FOR UPDATE}, forcing Session B to block until Session A commits.
     */
    public static ConcurrentSessionResult runTwoSessionWithdrawals(
            String url, String user, String password, int accountId,
            BigDecimal withdrawA, BigDecimal withdrawB, boolean useForUpdate) throws Exception {

        CountDownLatch sessionAReadDone = new CountDownLatch(1);
        CountDownLatch sessionBReadAttempted = new CountDownLatch(1);

        AtomicReference<BigDecimal> readA = new AtomicReference<>();
        AtomicReference<BigDecimal> readB = new AtomicReference<>();
        AtomicReference<Throwable> errorRef = new AtomicReference<>();
        AtomicReference<Long> waitMillis = new AtomicReference<>(0L);

        String selectSql = useForUpdate
                ? "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE"
                : "SELECT balance FROM accounts WHERE account_id = ?";

        Thread sessionA = new Thread(() -> {
            try (Connection connA = DriverManager.getConnection(url, user, password)) {
                connA.setAutoCommit(false);
                connA.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);

                BigDecimal balA = queryBalance(connA, selectSql, accountId);
                readA.set(balA);
                sessionAReadDone.countDown();

                if (useForUpdate) {
                    // Hold row lock briefly so Session B visibly blocks on SELECT ... FOR UPDATE
                    Thread.sleep(250);
                } else {
                    // Wait until Session B has also read the stale balance (classic lost update interleaving)
                    sessionBReadAttempted.await(5, TimeUnit.SECONDS);
                }

                updateBalance(connA, accountId, balA.subtract(withdrawA));
                connA.commit();
            } catch (Throwable t) {
                errorRef.compareAndSet(null, t);
                sessionAReadDone.countDown();
            }
        }, "MySQL-Session-A");

        Thread sessionB = new Thread(() -> {
            try (Connection connB = DriverManager.getConnection(url, user, password)) {
                sessionAReadDone.await(5, TimeUnit.SECONDS);
                connB.setAutoCommit(false);
                connB.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);

                long startMs = System.currentTimeMillis();
                if (!useForUpdate) {
                    BigDecimal balB = queryBalance(connB, selectSql, accountId);
                    readB.set(balB);
                    sessionBReadAttempted.countDown();
                    // Wait for Session A to commit first, then overwrite with stale computation
                    Thread.sleep(150);
                    updateBalance(connB, accountId, balB.subtract(withdrawB));
                } else {
                    // Blocks here until Session A commits and releases the FOR UPDATE lock!
                    BigDecimal balB = queryBalance(connB, selectSql, accountId);
                    waitMillis.set(System.currentTimeMillis() - startMs);
                    readB.set(balB);
                    updateBalance(connB, accountId, balB.subtract(withdrawB));
                }
                connB.commit();
            } catch (Throwable t) {
                errorRef.compareAndSet(null, t);
                sessionBReadAttempted.countDown();
            }
        }, "MySQL-Session-B");

        sessionA.start();
        sessionB.start();
        sessionA.join(10_000);
        sessionB.join(10_000);

        if (errorRef.get() != null) {
            throw new RuntimeException("Concurrent session failed", errorRef.get());
        }

        try (Connection verifyConn = DriverManager.getConnection(url, user, password)) {
            BigDecimal finalBal = queryBalance(verifyConn, "SELECT balance FROM accounts WHERE account_id = ?", accountId);
            return new ConcurrentSessionResult(readA.get(), readB.get(), finalBal, waitMillis.get());
        }
    }

    public static BigDecimal queryBalance(Connection conn, String sql, int accountId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("Account not found: " + accountId);
                }
                return rs.getBigDecimal("balance");
            }
        }
    }

    private static void updateBalance(Connection conn, int accountId, BigDecimal newBalance) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET balance = ?, updated_at = CURRENT_TIMESTAMP WHERE account_id = ?")) {
            ps.setBigDecimal(1, newBalance);
            ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }

    private static void printBalances(Connection conn, String title) throws SQLException {
        System.out.println("\n[" + title + "]");
        BigDecimal total = BigDecimal.ZERO;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT account_id, holder_name, account_type, balance FROM accounts ORDER BY account_id")) {
            while (rs.next()) {
                BigDecimal bal = rs.getBigDecimal("balance");
                total = total.add(bal);
                System.out.printf("  Account %d | %-15s | %-9s | Balance: %10s%n",
                        rs.getInt("account_id"),
                        rs.getString("holder_name"),
                        rs.getString("account_type"),
                        bal);
            }
        }
        System.out.printf("  TOTAL BANK LIQUIDITY: %s%n", total);
    }

    private static void printAuditLog(Connection conn) throws SQLException {
        System.out.println("\n[TRANSFER AUDIT LOG]");
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT audit_id, from_account_id, to_account_id, amount, status, remarks FROM transfer_audit ORDER BY audit_id")) {
            while (rs.next()) {
                System.out.printf("  #%d | %d -> %d | Amount: %8s | Status: %-9s | %s%n",
                        rs.getInt("audit_id"),
                        rs.getInt("from_account_id"),
                        rs.getInt("to_account_id"),
                        rs.getBigDecimal("amount"),
                        rs.getString("status"),
                        rs.getString("remarks"));
            }
        }
    }
}
