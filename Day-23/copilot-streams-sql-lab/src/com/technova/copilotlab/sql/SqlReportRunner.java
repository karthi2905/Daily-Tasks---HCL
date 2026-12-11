package com.technova.copilotlab.sql;

import java.io.IOException;
import java.math.BigDecimal;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Executes SQL scripts and queries against an in-memory H2 database configured in MySQL mode,
 * capturing both Copilot initial query failures/wrong answers and corrected report outputs.
 */
public final class SqlReportRunner {

    private static final String JDBC_URL = "jdbc:h2:mem:day23_copilot;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";

    public record SqlExecutionResult(
            boolean succeeded,
            List<Map<String, Object>> rows,
            String errorMessage
    ) {
    }

    public Connection openSeededConnection() throws SQLException, IOException {
        Connection conn = DriverManager.getConnection(JDBC_URL, "sa", "");
        String seedSql = readSqlFile("sql/01_schema_and_seed.sql");
        executeScript(conn, seedSql);
        return conn;
    }

    public SqlExecutionResult executeSingleQuery(Connection conn, String sql) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= colCount; i++) {
                    String label = meta.getColumnLabel(i).toLowerCase();
                    Object val = rs.getObject(i);
                    if (val instanceof BigDecimal bd) {
                        val = bd.setScale(2, java.math.RoundingMode.HALF_UP);
                    }
                    row.put(label, val);
                }
                rows.add(row);
            }
            return new SqlExecutionResult(true, rows, null);
        } catch (SQLException ex) {
            return new SqlExecutionResult(false, List.of(), ex.getMessage().split("\\R")[0]);
        }
    }

    public List<String> loadStatements(String relativePath) throws IOException {
        String raw = readSqlFile(relativePath);
        return splitSqlStatements(raw);
    }

    private static void executeScript(Connection conn, String script) throws SQLException {
        for (String stmt : splitSqlStatements(script)) {
            try (Statement st = conn.createStatement()) {
                st.execute(stmt);
            }
        }
    }

    private static String readSqlFile(String relativePath) throws IOException {
        Path p = Path.of(relativePath);
        if (!Files.exists(p)) {
            p = Path.of("Day-23/copilot-streams-sql-lab").resolve(relativePath);
        }
        return Files.readString(p, StandardCharsets.UTF_8);
    }

    private static List<String> splitSqlStatements(String script) {
        StringBuilder cleaned = new StringBuilder();
        for (String line : script.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                cleaned.append(line).append('\n');
            }
        }
        List<String> statements = new ArrayList<>();
        for (String part : cleaned.toString().split(";")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                statements.add(trimmed);
            }
        }
        return statements;
    }
}
