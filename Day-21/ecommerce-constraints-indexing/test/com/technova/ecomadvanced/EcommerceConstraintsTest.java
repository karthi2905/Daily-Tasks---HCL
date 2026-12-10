package com.technova.ecomadvanced;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EcommerceConstraintsTest {

    private Connection conn;

    @BeforeEach
    void setUp() throws Exception {
        conn = DriverManager.getConnection(
                "jdbc:h2:mem:test_ecom21_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
        EcommerceConstraintsApp.executeSqlFile(conn, Path.of("sql", "01_schema_with_constraints.sql"));
        EcommerceConstraintsApp.executeSqlFile(conn, Path.of("sql", "02_seed_base_data.sql"));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (conn != null) {
            conn.close();
        }
    }

    @Test
    void rejectsAllBadDataViaPrimaryUniqueNotNullCheckAndForeignKeyConstraints() throws SQLException {
        try (Statement st = conn.createStatement()) {
            // Primary key duplicate
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO customers VALUES (201, 'Dup', 'dup@client.in', 'Pune', '2026-02-20')"));
            // Unique email duplicate
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO customers VALUES (299, 'Dup Email', 'aarav@client.in', 'Pune', '2026-02-20')"));
            // NOT NULL product name
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO products VALUES (199, 'SKU-BAD', NULL, 1, 1, 100.00, 5)"));
            // CHECK price > 0
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO products VALUES (198, 'SKU-NEG', 'Neg', 1, 1, -10.00, 5)"));
            // CHECK stock >= 0
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO products VALUES (197, 'SKU-STK', 'NegStock', 1, 1, 100.00, -1)"));
            // CHECK order status enum
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO orders VALUES (9001, 201, 303, '2026-02-20', 'ARCHIVED')"));
            // CHECK email format
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO customers VALUES (298, 'Bad Mail', 'not-an-email', 'Delhi', '2026-02-20')"));
            // FOREIGN KEY missing customer
            assertThrows(SQLException.class, () -> st.executeUpdate(
                    "INSERT INTO orders VALUES (9002, 999, 303, '2026-02-20', 'COMPLETED')"));
        }
    }

    @Test
    void compositeIndexSwitchesExplainFromTableScanToIndexScan() throws Exception {
        EcommerceConstraintsApp.seedBulkOrdersForExplain(conn, 2000);
        String query = "SELECT order_id, customer_id, order_date, status FROM orders "
                + "WHERE status = 'COMPLETED' AND order_date BETWEEN '2026-02-01' AND '2026-02-05'";

        String beforePlan = EcommerceConstraintsApp.explainAnalyze(conn, query);
        assertFalse(beforePlan.toUpperCase().contains("IDX_ORDERS_STATUS_DATE"));
        assertTrue(beforePlan.toLowerCase().contains("tablescan"));

        EcommerceConstraintsApp.executeSqlFile(conn, Path.of("sql", "03_index_and_view.sql"));

        String afterPlan = EcommerceConstraintsApp.explainAnalyze(conn, query);
        assertTrue(afterPlan.toUpperCase().contains("IDX_ORDERS_STATUS_DATE"));
    }

    @Test
    void reportingViewAggregatesFulfilledCategoryRevenue() throws Exception {
        EcommerceConstraintsApp.executeSqlFile(conn, Path.of("sql", "03_index_and_view.sql"));

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT category_name, total_revenue FROM vw_category_sales_summary ORDER BY total_revenue DESC")) {
            assertTrue(rs.next());
            assertEquals("Electronics", rs.getString("category_name"));
            assertEquals(184000.00, rs.getDouble("total_revenue"), 0.01);
        }
    }

    @Test
    void cascadingDeletesRemoveChildOrdersAndOrderItems() throws SQLException {
        try (Statement st = conn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM order_items WHERE order_id = 1002")) {
                rs.next();
                assertEquals(2, rs.getInt(1));
            }

            st.executeUpdate("DELETE FROM customers WHERE customer_id = 202");

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM orders WHERE customer_id = 202")) {
                rs.next();
                assertEquals(0, rs.getInt(1));
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM order_items WHERE order_id = 1002")) {
                rs.next();
                assertEquals(0, rs.getInt(1));
            }
        }
    }
}
