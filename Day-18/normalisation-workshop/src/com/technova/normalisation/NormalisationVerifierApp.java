package com.technova.normalisation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Loads the 3NF schema and seed SQL into an H2 in-memory database and executes
 * lossless-join verification queries reconstructing the original registration data.
 */
public class NormalisationVerifierApp {

    public static void main(String[] args) throws Exception {
        String url = "jdbc:h2:mem:college_reg;DB_CLOSE_DELAY=-1";
        try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
            executeSqlScript(conn, Path.of("sql", "schema_3nf.sql"));
            executeSqlScript(conn, Path.of("sql", "seed_3nf.sql"));

            System.out.println("========================================================================================================");
            System.out.println("  DAY 18: NORMALISATION WORKSHOP - 3NF LOSSLESS-JOIN RECONSTRUCTION");
            System.out.println("========================================================================================================");
            printReconstructedRegistrations(conn);

            System.out.println("\n=== Fee Balance Summary per Registration (Derived via SQL SUM, No Redundant Column) ===");
            printFeeBalances(conn);
        }
    }

    public static void executeSqlScript(Connection conn, Path scriptPath) throws IOException, SQLException {
        String content = Files.readString(scriptPath, StandardCharsets.UTF_8);
        String[] statements = content.split(";");
        try (Statement stmt = conn.createStatement()) {
            for (String raw : statements) {
                String sql = stripComments(raw).trim();
                if (!sql.isEmpty()) {
                    stmt.execute(sql);
                }
            }
        }
    }

    private static String stripComments(String sql) {
        StringBuilder cleaned = new StringBuilder();
        for (String line : sql.split("\\R")) {
            if (!line.trim().startsWith("--")) {
                cleaned.append(line).append('\n');
            }
        }
        return cleaned.toString();
    }

    private static void printReconstructedRegistrations(Connection conn) throws SQLException {
        String query = """
                SELECT r.registration_id,
                       s.student_id,
                       s.student_name,
                       d.dept_code,
                       c.course_code,
                       c.course_title,
                       f.faculty_name,
                       f.faculty_office,
                       rc.enrolled_fee,
                       fp.fee_status
                FROM registrations r
                JOIN students s ON r.student_id = s.student_id
                JOIN departments d ON s.dept_code = d.dept_code
                JOIN registration_courses rc ON r.registration_id = rc.registration_id
                JOIN courses c ON rc.course_code = c.course_code
                JOIN faculty f ON c.faculty_id = f.faculty_id
                LEFT JOIN fee_payments fp ON r.registration_id = fp.registration_id
                ORDER BY r.registration_id, c.course_code
                """;

        System.out.printf("%-12s %-8s %-13s %-4s %-6s %-25s %-19s %-11s %10s %-8s%n",
                "Reg ID", "StudID", "Student", "Dept", "Course", "Title", "Faculty", "Office", "Fee", "Status");
        System.out.println("--------------------------------------------------------------------------------------------------------");

        try (PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("%-12s %-8s %-13s %-4s %-6s %-25s %-19s %-11s %10.2f %-8s%n",
                        rs.getString("registration_id"),
                        rs.getString("student_id"),
                        rs.getString("student_name"),
                        rs.getString("dept_code"),
                        rs.getString("course_code"),
                        rs.getString("course_title"),
                        rs.getString("faculty_name"),
                        rs.getString("faculty_office"),
                        rs.getBigDecimal("enrolled_fee"),
                        rs.getString("fee_status"));
            }
        }
    }

    private static void printFeeBalances(Connection conn) throws SQLException {
        String query = """
                SELECT r.registration_id,
                       s.student_name,
                       SUM(rc.enrolled_fee) AS total_fee,
                       COALESCE(MAX(fp.amount_paid), 0.00) AS amount_paid,
                       SUM(rc.enrolled_fee) - COALESCE(MAX(fp.amount_paid), 0.00) AS balance_due,
                       MAX(fp.fee_status) AS fee_status
                FROM registrations r
                JOIN students s ON r.student_id = s.student_id
                JOIN registration_courses rc ON r.registration_id = rc.registration_id
                LEFT JOIN fee_payments fp ON r.registration_id = fp.registration_id
                GROUP BY r.registration_id, s.student_name
                ORDER BY r.registration_id
                """;

        try (PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("  %-12s | %-13s | Total: %8.2f | Paid: %8.2f | Balance: %8.2f | Status: %s%n",
                        rs.getString("registration_id"),
                        rs.getString("student_name"),
                        rs.getBigDecimal("total_fee"),
                        rs.getBigDecimal("amount_paid"),
                        rs.getBigDecimal("balance_due"),
                        rs.getString("fee_status"));
            }
        }
    }
}
