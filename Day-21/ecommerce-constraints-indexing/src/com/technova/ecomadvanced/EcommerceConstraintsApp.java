package com.technova.ecomadvanced;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Day 21 lab runner:
 * 1. Applies PK, UNIQUE, NOT NULL, CHECK, and FK (ON DELETE CASCADE) constraints
 * 2. Proves each constraint rejects invalid data
 * 3. Compares EXPLAIN ANALYZE before and after creating composite index idx_orders_status_date
 * 4. Queries reporting view vw_category_sales_summary
 * 5. Tests multi-level ON DELETE CASCADE cleanup
 */
public class EcommerceConstraintsApp {

    private static final String TARGET_QUERY =
            "SELECT order_id, customer_id, order_date, status "
            + "FROM orders "
            + "WHERE status = 'COMPLETED' "
            + "AND order_date BETWEEN '2026-02-01' AND '2026-02-05'";

    public static void main(String[] args) throws Exception {
        String url = "jdbc:h2:mem:ecom_day21;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
            executeSqlFile(conn, Path.of("sql", "01_schema_with_constraints.sql"));
            executeSqlFile(conn, Path.of("sql", "02_seed_base_data.sql"));

            System.out.println("=======================================================================================");
            System.out.println("  DAY 21: CONSTRAINTS, COMPOSITE INDEX (EXPLAIN), REPORTING VIEW & CASCADING DELETES");
            System.out.println("=======================================================================================");

            demonstrateConstraintRejections(conn);
            seedBulkOrdersForExplain(conn, 2000);
            compareExplainBeforeAndAfterIndex(conn);
            queryReportingView(conn);
            demonstrateCascadingDelete(conn);
        }
    }

    public static void executeSqlFile(Connection conn, Path path) throws IOException, SQLException {
        String content = stripComments(Files.readString(path, StandardCharsets.UTF_8));
        try (Statement stmt = conn.createStatement()) {
            for (String raw : content.split(";")) {
                String sql = raw.trim();
                if (!sql.isEmpty()) {
                    stmt.execute(sql);
                }
            }
        }
    }

    public static void seedBulkOrdersForExplain(Connection conn, int count) throws SQLException {
        String[] statuses = {"PENDING", "SHIPPED", "COMPLETED", "CANCELLED"};
        LocalDate baseDate = LocalDate.of(2025, 10, 1);

        String sql = "INSERT INTO orders (order_id, customer_id, handled_by_emp_id, order_date, status) VALUES (?, ?, ?, ?, ?)";
        boolean oldAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < count; i++) {
                int orderId = 5000 + i;
                int customerId = 201 + (i % 6);
                int empId = 303 + (i % 2);
                LocalDate orderDate = baseDate.plusDays(i % 200);
                String status = statuses[i % statuses.length];

                ps.setInt(1, orderId);
                ps.setInt(2, customerId);
                ps.setInt(3, empId);
                ps.setDate(4, Date.valueOf(orderDate));
                ps.setString(5, status);
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
        } finally {
            conn.setAutoCommit(oldAutoCommit);
        }
    }

    public static String explainAnalyze(Connection conn, String selectSql) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("EXPLAIN ANALYZE " + selectSql)) {
            if (rs.next()) {
                return rs.getString(1);
            }
            return "";
        }
    }

    private static void demonstrateConstraintRejections(Connection conn) {
        System.out.println("\n=== 1. Constraint Rejection Proofs (7 Bad-Data Cases) ===");
        record BadInsert(String label, String sql) {}
        List<BadInsert> badCases = List.of(
                new BadInsert("PRIMARY KEY (duplicate customer_id=201)",
                        "INSERT INTO customers VALUES (201, 'Dup User', 'dup@client.in', 'Pune', '2026-02-20')"),
                new BadInsert("UNIQUE (duplicate email 'aarav@client.in')",
                        "INSERT INTO customers VALUES (299, 'Clone User', 'aarav@client.in', 'Pune', '2026-02-20')"),
                new BadInsert("NOT NULL (null product_name)",
                        "INSERT INTO products VALUES (199, 'SKU-BAD-199', NULL, 1, 1, 5000.00, 10)"),
                new BadInsert("CHECK price > 0 (negative unit_price=-50)",
                        "INSERT INTO products VALUES (198, 'SKU-BAD-198', 'Faulty Item', 1, 1, -50.00, 10)"),
                new BadInsert("CHECK status IN (...) (invalid status 'ARCHIVED')",
                        "INSERT INTO orders VALUES (9001, 201, 303, '2026-02-20', 'ARCHIVED')"),
                new BadInsert("CHECK email LIKE '%@%.%' (malformed email 'bad-email')",
                        "INSERT INTO customers VALUES (298, 'Bad Mail', 'bad-email', 'Delhi', '2026-02-20')"),
                new BadInsert("FOREIGN KEY (missing customer_id=999)",
                        "INSERT INTO orders VALUES (9002, 999, 303, '2026-02-20', 'COMPLETED')")
        );

        try (Statement st = conn.createStatement()) {
            for (BadInsert test : badCases) {
                try {
                    st.executeUpdate(test.sql());
                    System.out.println("  [UNEXPECTED PASS] " + test.label());
                } catch (SQLException ex) {
                    String firstLine = ex.getMessage().split("\\R")[0];
                    System.out.printf("  [REJECTED] %-48s -> SQLState=%s | %s%n",
                            test.label(), ex.getSQLState(), firstLine);
                }
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void compareExplainBeforeAndAfterIndex(Connection conn) throws Exception {
        System.out.println("\n=== 2. Composite Index EXPLAIN ANALYZE Comparison (2,007 total orders) ===");
        System.out.println("Target Query: " + TARGET_QUERY);

        String planBefore = explainAnalyze(conn, TARGET_QUERY);
        System.out.println("\n--- BEFORE Composite Index (Full Table Scan) ---");
        System.out.println(planBefore.trim());

        executeSqlFile(conn, Path.of("sql", "03_index_and_view.sql"));

        String planAfter = explainAnalyze(conn, TARGET_QUERY);
        System.out.println("\n--- AFTER Composite Index idx_orders_status_date(status, order_date) ---");
        System.out.println(planAfter.trim());
    }

    private static void queryReportingView(Connection conn) throws SQLException {
        System.out.println("\n=== 3. Reporting View Output: vw_category_sales_summary ===");
        String sql = "SELECT * FROM vw_category_sales_summary ORDER BY total_revenue DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            printResultSet(rs);
        }
    }

    private static void demonstrateCascadingDelete(Connection conn) throws SQLException {
        System.out.println("\n=== 4. Cascading Delete Test (ON DELETE CASCADE: Customer -> Orders -> OrderItems) ===");
        int targetCustomerId = 202; // Bhavya Nair (Order 1002 + 2 order_items)
        printCascadeCounts(conn, targetCustomerId, "BEFORE DELETE FROM customers WHERE customer_id = 202");

        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
            ps.setInt(1, targetCustomerId);
            int deleted = ps.executeUpdate();
            System.out.println("  Executed DELETE FROM customers WHERE customer_id = " + targetCustomerId
                    + " -> rows deleted from parent table: " + deleted);
        }

        printCascadeCounts(conn, targetCustomerId, "AFTER DELETE (cascaded to orders & order_items)");
    }

    private static void printCascadeCounts(Connection conn, int customerId, String label) throws SQLException {
        int custCount = countByQuery(conn, "SELECT COUNT(*) FROM customers WHERE customer_id = " + customerId);
        int ordCount = countByQuery(conn, "SELECT COUNT(*) FROM orders WHERE customer_id = " + customerId);
        int itemCount = countByQuery(conn,
                "SELECT COUNT(*) FROM order_items WHERE order_id = 1002");
        System.out.printf("  %-56s -> customers=%d, orders=%d, order_items(order 1002)=%d%n",
                label, custCount, ordCount, itemCount);
    }

    private static int countByQuery(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static String stripComments(String raw) {
        StringBuilder sb = new StringBuilder();
        for (String line : raw.split("\\R")) {
            if (!line.trim().startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private static void printResultSet(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int cols = meta.getColumnCount();
        String[] headers = new String[cols];
        int[] widths = new int[cols];
        for (int c = 0; c < cols; c++) {
            headers[c] = meta.getColumnLabel(c + 1);
            widths[c] = headers[c].length();
        }
        List<String[]> rows = new ArrayList<>();
        while (rs.next()) {
            String[] row = new String[cols];
            for (int c = 0; c < cols; c++) {
                String v = rs.getString(c + 1);
                row[c] = v == null ? "NULL" : v;
                widths[c] = Math.max(widths[c], row[c].length());
            }
            rows.add(row);
        }
        printRow(headers, widths);
        printSeparator(widths);
        for (String[] row : rows) {
            printRow(row, widths);
        }
    }

    private static void printRow(String[] cols, int[] widths) {
        StringBuilder sb = new StringBuilder("  ");
        for (int c = 0; c < cols.length; c++) {
            sb.append(String.format("%-" + widths[c] + "s", cols[c]));
            if (c < cols.length - 1) {
                sb.append(" | ");
            }
        }
        System.out.println(sb);
    }

    private static void printSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("  ");
        for (int c = 0; c < widths.length; c++) {
            sb.append("-".repeat(widths[c]));
            if (c < widths.length - 1) {
                sb.append("-+-");
            }
        }
        System.out.println(sb);
    }
}
