package com.technova.mysqllab;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmployeeSqlLabTest {

    private Connection conn;

    @BeforeEach
    void setUp() throws Exception {
        conn = DriverManager.getConnection(
                "jdbc:h2:mem:test_company_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
        EmployeeSqlLabApp.runSqlFile(conn, Path.of("sql", "01_schema_and_seed.sql"), List.of(), false);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (conn != null) {
            conn.close();
        }
    }

    @Test
    void seedsFiveDepartmentsAndThirtyEmployees() throws Exception {
        try (Statement st = conn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM departments")) {
                rs.next();
                assertEquals(5, rs.getInt(1));
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM employees")) {
                rs.next();
                assertEquals(30, rs.getInt(1));
            }
        }
    }

    @Test
    void executesAllTwelveFilteringAndSortingQueries() throws Exception {
        List<List<Map<String, String>>> results = EmployeeSqlLabApp.runSqlFile(
                conn, Path.of("sql", "02_filtering_sorting_queries.sql"), List.of(), false);

        assertEquals(12, results.size());

        // Q2: Names starting with 'A' -> Aarav Sharma, Aditi Deshpande, Ananya Rao, Arjun Menon
        List<Map<String, String>> q2 = results.get(1);
        assertEquals(4, q2.size());
        assertTrue(q2.stream().allMatch(r -> r.get("full_name").startsWith("A")));

        // Q7: Top-level heads (manager_id IS NULL) -> 5 department heads
        assertEquals(5, results.get(6).size());

        // Q9: Top 5 highest-paid active employees -> first is Aarav Sharma (165000.00)
        List<Map<String, String>> q9 = results.get(8);
        assertEquals(5, q9.size());
        assertEquals("Aarav Sharma", q9.get(0).get("full_name"));

        // Q12: Departments with >= 5 active employees -> Engineering (11), Product (5), Sales (5)
        assertEquals(3, results.get(11).size());
    }

    @Test
    void safeTransactionsVerifyRollbackSavepointAndCommit() throws Exception {
        List<List<Map<String, String>>> txResults = EmployeeSqlLabApp.runSqlFile(
                conn, Path.of("sql", "03_safe_transactions.sql"), List.of(), false);

        assertEquals(4, txResults.size());

        // TX-3: Restored salary for emp 104 after ROLLBACK is 112000.00
        assertEquals("112000.00", txResults.get(2).get(0).get("restored_salary"));

        // TX-4: Committed +8% hike on 104 (120960.00) & 106 (95040.00); 107 remains ACTIVE at 94000.00
        List<Map<String, String>> finalRows = txResults.get(3);
        assertEquals("120960.00", finalRows.get(0).get("salary"));
        assertEquals("95040.00", finalRows.get(1).get("salary"));
        assertEquals("ACTIVE", finalRows.get(2).get("status"));
        assertEquals("94000.00", finalRows.get(2).get("salary"));
    }
}
