package com.technova.ecommerce;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Executes the e-commerce schema/seed SQL and all 10 reporting questions
 * against H2 in MySQL compatibility mode.
 */
public class EcommerceReportApp {

    private static final List<String> QUESTION_TITLES = List.of(
            "Q1:  Customers with NO orders (LEFT JOIN + IS NULL)",
            "Q2:  Revenue per category (COMPLETED & SHIPPED)",
            "Q3:  Categories with avg order line value > 25,000.00 (HAVING)",
            "Q4:  Employee-Manager pairs (SELF JOIN)",
            "Q5:  Full list of Products and Suppliers (UNION)",
            "Q6:  Customer lifetime orders & total spend (LEFT JOIN + COALESCE)",
            "Q7:  Products never ordered (LEFT JOIN + IS NULL)",
            "Q8:  Top 3 best-selling products by revenue",
            "Q9:  Supplier performance (SKU count & revenue)",
            "Q10: Orders breakdown by customer city & status"
    );

    public static void main(String[] args) throws Exception {
        String url = "jdbc:h2:mem:ecommerce_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
            System.out.println("=======================================================================================");
            System.out.println("  DAY 20: E-COMMERCE REPORTING LAB (10 SQL Questions)");
            System.out.println("=======================================================================================");

            runSqlFile(conn, Path.of("sql", "01_schema_and_seed.sql"), List.of(), false);
            runSqlFile(conn, Path.of("sql", "02_reporting_queries.sql"), QUESTION_TITLES, true);
        }
    }

    public static List<List<Map<String, String>>> runSqlFile(
            Connection conn,
            Path path,
            List<String> titles,
            boolean printResults
    ) throws IOException, SQLException {
        String content = stripComments(Files.readString(path, StandardCharsets.UTF_8));
        String[] statements = content.split(";");
        List<List<Map<String, String>>> allResultSets = new ArrayList<>();

        int rsIndex = 0;
        try (Statement stmt = conn.createStatement()) {
            for (String raw : statements) {
                String sql = raw.trim();
                if (sql.isEmpty()) {
                    continue;
                }
                boolean hasResultSet = stmt.execute(sql);
                if (hasResultSet) {
                    String title = rsIndex < titles.size() ? titles.get(rsIndex) : "Query #" + (rsIndex + 1);
                    rsIndex++;
                    try (ResultSet rs = stmt.getResultSet()) {
                        allResultSets.add(captureAndOptionallyPrint(rs, title, printResults));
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
