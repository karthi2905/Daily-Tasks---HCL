package com.technova.banklab;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 22 — Bank Transfer Lab (COMMIT, ROLLBACK & Two-Session SELECT FOR UPDATE)")
class BankTransferTest {

    private static final String TEST_URL =
            "jdbc:h2:mem:bank_day22_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";

    @BeforeEach
    void resetDatabase() throws Exception {
        try (Connection conn = DriverManager.getConnection(TEST_URL, "sa", "")) {
            BankTransferApp.executeSqlFile(conn, Path.of("sql", "01_schema_and_seed.sql"));
        }
    }

    @Test
    @DisplayName("1. Atomic transfer with COMMIT updates both accounts and writes audit row")
    void testSuccessfulTransferCommit() throws Exception {
        try (Connection conn = DriverManager.getConnection(TEST_URL, "sa", "")) {
            BankTransferApp.transferWithCommit(
                    conn, 101, 102, new BigDecimal("2500.00"), "Committed transfer"
            );

            BigDecimal bal101 = BankTransferApp.queryBalance(conn, "SELECT balance FROM accounts WHERE account_id = ?", 101);
            BigDecimal bal102 = BankTransferApp.queryBalance(conn, "SELECT balance FROM accounts WHERE account_id = ?", 102);

            assertEquals(0, bal101.compareTo(new BigDecimal("7500.00")));
            assertEquals(0, bal102.compareTo(new BigDecimal("7500.00")));

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM transfer_audit WHERE status = 'COMMITTED'")) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt(1));
            }
        }
    }

    @Test
    @DisplayName("2. Forced mid-transaction failure executes ROLLBACK and preserves balances & audit log")
    void testForcedFailureRollback() throws Exception {
        try (Connection conn = DriverManager.getConnection(TEST_URL, "sa", "")) {
            assertThrows(IllegalStateException.class, () ->
                    BankTransferApp.transferWithForcedFailure(conn, 101, 102, new BigDecimal("1500.00")));

            BigDecimal bal101 = BankTransferApp.queryBalance(conn, "SELECT balance FROM accounts WHERE account_id = ?", 101);
            BigDecimal bal102 = BankTransferApp.queryBalance(conn, "SELECT balance FROM accounts WHERE account_id = ?", 102);

            assertEquals(0, bal101.compareTo(new BigDecimal("10000.00")));
            assertEquals(0, bal102.compareTo(new BigDecimal("5000.00")));

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM transfer_audit")) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt(1));
            }
        }
    }

    @Test
    @DisplayName("3. Overdraft transfer rolls back without modifying destination account")
    void testInsufficientBalanceRollback() throws Exception {
        try (Connection conn = DriverManager.getConnection(TEST_URL, "sa", "")) {
            assertThrows(IllegalStateException.class, () ->
                    BankTransferApp.transferWithCommit(conn, 102, 101, new BigDecimal("9000.00"), "Overdraft"));

            BigDecimal bal101 = BankTransferApp.queryBalance(conn, "SELECT balance FROM accounts WHERE account_id = ?", 101);
            BigDecimal bal102 = BankTransferApp.queryBalance(conn, "SELECT balance FROM accounts WHERE account_id = ?", 102);

            assertEquals(0, bal101.compareTo(new BigDecimal("10000.00")));
            assertEquals(0, bal102.compareTo(new BigDecimal("5000.00")));
        }
    }

    @Test
    @DisplayName("4. Two concurrent sessions without FOR UPDATE reproduce Lost Update (8000.00 instead of 7000.00)")
    void testTwoSessionsLostUpdateReproduced() throws Exception {
        BankTransferApp.ConcurrentSessionResult res = BankTransferApp.runTwoSessionWithdrawals(
                TEST_URL, "sa", "", 103,
                new BigDecimal("1000.00"), new BigDecimal("2000.00"), false
        );

        assertEquals(0, res.sessionARead().compareTo(new BigDecimal("10000.00")));
        assertEquals(0, res.sessionBRead().compareTo(new BigDecimal("10000.00")));
        // Session B overwrote Session A's 1000.00 debit -> 8000.00 instead of 7000.00
        assertEquals(0, res.finalBalance().compareTo(new BigDecimal("8000.00")));
    }

    @Test
    @DisplayName("5. Two concurrent sessions with SELECT ... FOR UPDATE serialize cleanly (exact 7000.00)")
    void testTwoSessionsFixedWithSelectForUpdate() throws Exception {
        BankTransferApp.ConcurrentSessionResult res = BankTransferApp.runTwoSessionWithdrawals(
                TEST_URL, "sa", "", 104,
                new BigDecimal("1000.00"), new BigDecimal("2000.00"), true
        );

        assertEquals(0, res.sessionARead().compareTo(new BigDecimal("10000.00")));
        assertEquals(0, res.sessionBRead().compareTo(new BigDecimal("9000.00")));
        assertTrue(res.sessionBWaitMillis() >= 150,
                "Expected Session B to wait for Session A's FOR UPDATE row lock, waited: " + res.sessionBWaitMillis() + " ms");
        assertEquals(0, res.finalBalance().compareTo(new BigDecimal("7000.00")));
    }
}
