package com.technova.mysqllab;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Executes the MySQL schema/seed script, all 12 filtering/sorting queries,
 * and the safe transaction practice script against H2 in MySQL compatibility mode.
 */
public class EmployeeSqlLabApp {

    private static final List<String> QUERY_TITLES = List.of(
            "Q1:  Salary BETWEEN 65,000 AND 95,000 (sorted DESC)",
            "Q2:  Names LIKE 'A%' (sorted alphabetically)",
            "Q3:  Departments IN ('Engineering', 'Product', 'Finance')",
            "Q4:  Active employees NOT IN ('Sales', 'Human Resources') with salary >= 70,000",
            "Q5:  Hired BETWEEN '2023-01-01' AND '2024-12-31'",
            "Q6:  Job title LIKE '%Engineer%' (sorted by salary DESC)",
            "Q7:  Top-level heads (manager_id IS NULL)",
            "Q8:  Engineering > 100k OR Bengaluru Sales >= 60k",
            "Q9:  Top 5 highest-paid active employees (ORDER BY + LIMIT 5)",
            "Q10: Distinct (city, department) locations",
            "Q11: Active employees NOT LIKE 'T%' (most recent 8 hires)",
            "Q12: Department summary (GROUP BY + HAVING COUNT >= 5)"
    );

    private static final List<String> TX_TITLES = List.of(
            "TX-1: Preview target rows BEFORE updates",
            "TX-2: Preview inflated salaries inside transaction (before ROLLBACK)",
            "TX-3: Verified salaries restored after ROLLBACK",
            "TX-4: Final committed state (emp 104 & 106 +8%, emp 107 reverted via SAVEPOINT)"
    );

    public static void main(String[] args) throws Exception {
        String url = "jdbc:h2:mem:company_hr;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
            System.out.println("=======================================================================================");
            System.out.println("  DAY 19: MYSQL EMPLOYEES & DEPARTMENTS LAB (30 Rows, 12 Queries & Safe Transactions)");
            System.out.println("=======================================================================================");

            runSqlFile(conn, Path.of("sql", "01_schema_and_seed.sql"), List.of(), false);
            System.out.println("\n=== 12 Filtering & Sorting Queries ===");
            runSqlFile(conn, Path.of("sql", "02_filtering_sorting_queries.sql"), QUERY_TITLES, true);

            System.out.println("\n=== Safe Transaction Updates Practice (ROLLBACK, SAVEPOINT & COMMIT) ===");
            runSqlFile(conn, Path.of("sql", "03_safe_transactions.sql"), TX_TITLES, true);
        }
    }

    public static List<List<Map<String, String>>> runSqlFile(
            Connection conn,
            Path path,
            List<String> titles,
            boolean printResults
    ) throws IOException, SQLException {
        String content = Files.readString(path, StandardCharsets.UTF_8);
        String[] statements = content.split(";");
        List<List<Map<String, String>>> allResultSets = new ArrayList<>();
        Map<String, Savepoint> savepoints = new HashMap<>();

        int rsIndex = 0;
        try (Statement stmt = conn.createStatement()) {
            for (String raw : statements) {
                String sql = stripComments(raw).trim();
                if (sql.isEmpty()) {
                    continue;
                }

                String upper = sql.toUpperCase();
                if (upper.equals("START TRANSACTION")) {
                    conn.setAutoCommit(false);
                    savepoints.clear();
                    continue;
                }
                if (upper.startsWith("SAVEPOINT ")) {
                    String spName = sql.substring("SAVEPOINT ".length()).trim();
                    savepoints.put(spName.toUpperCase(), conn.setSavepoint(spName));
                    continue;
                }
                if (upper.startsWith("ROLLBACK TO SAVEPOINT ")) {
                    String spName = sql.substring("ROLLBACK TO SAVEPOINT ".length()).trim().toUpperCase();
                    Savepoint sp = savepoints.get(spName);
                    if (sp == null) {
                        throw new IllegalStateException("Unknown savepoint: " + spName);
                    }
                    conn.rollback(sp);
                    continue;
                }
                if (upper.equals("ROLLBACK")) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                    savepoints.clear();
                    continue;
                }
                if (upper.equals("COMMIT")) {
                    conn.commit();
                    conn.setAutoCommit(true);
                    savepoints.clear();
                    continue;
                }

                boolean hasResultSet = stmt.execute(sql);
                if (hasResultSet) {
                    String title = rsIndex < titles.size() ? titles.get(rsIndex) : "Result #" + (rsIndex + 1);
                    rsIndex++;
                    try (ResultSet rs = stmt.getResultSet()) {
                        List<Map<String, String>> captured = captureAndOptionallyPrint(rs, title, printResults);
                        allResultSets.add(captured);
                    }
                }
            }
        }
        return allResultSets;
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

    private static List<Map<String, String>> captureAndOptionallyPrint(
            ResultSet rs,
            String title,
            boolean printResults
    ) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int colCount = meta.getColumnCount();
        String[] headers = new String[colCount];
        int[] widths = new int[colCount];
        for (int c = 0; c < colCount; c++) {
            headers[c] = meta.getColumnLabel(c + 1);
            widths[c] = headers[c].length();
        }

        List<String[]> rows = new ArrayList<>();
        List<Map<String, String>> mapped = new ArrayList<>();
        while (rs.next()) {
            String[] row = new String[colCount];
            Map<String, String> rowMap = new HashMap<>();
            for (int c = 0; c < colCount; c++) {
                String val = rs.getString(c + 1);
                String text = val == null ? "NULL" : val;
                row[c] = text;
                rowMap.put(headers[c].toLowerCase(), val);
                widths[c] = Math.max(widths[c], text.length());
            }
            rows.add(row);
            mapped.add(rowMap);
        }

        if (printResults) {
            System.out.println("\n--- " + title + " ---");
            printRow(headers, widths);
            printSeparator(widths);
            for (String[] row : rows) {
                printRow(row, widths);
            }
            System.out.println("(" + rows.size() + " row(s))");
        }
        return mapped;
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
