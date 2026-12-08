package com.technova.ecommerce;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EcommerceReportTest {

    private Connection conn;
    private List<List<Map<String, String>>> results;

    @BeforeEach
    void setUp() throws Exception {
        conn = DriverManager.getConnection(
                "jdbc:h2:mem:test_ecom_" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
        EcommerceReportApp.runSqlFile(conn, Path.of("sql", "01_schema_and_seed.sql"), List.of(), false);
        results = EcommerceReportApp.runSqlFile(conn, Path.of("sql", "02_reporting_queries.sql"), List.of(), false);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (conn != null) {
            conn.close();
        }
    }

    @Test
    void executesAllTenReportingQuestions() {
        assertEquals(10, results.size());
    }

    @Test
    void q1FindsCustomersWithNoOrders() {
        List<Map<String, String>> q1 = results.get(0);
        assertEquals(2, q1.size());
        assertEquals("Gautam Rao", q1.get(0).get("full_name"));
        assertEquals("Harini Menon", q1.get(1).get("full_name"));
    }

    @Test
    void q2AndQ3CalculateCategoryRevenueAndHavingFilter() {
        List<Map<String, String>> q2 = results.get(1);
        assertEquals(5, q2.size());
        assertEquals("Electronics", q2.get(0).get("category_name"));
        assertEquals("266000.00", q2.get(0).get("total_revenue"));

        List<Map<String, String>> q3 = results.get(2);
        assertEquals(2, q3.size());
        assertEquals("Electronics", q3.get(0).get("category_name"));
        assertEquals("Furniture", q3.get(1).get("category_name"));
    }

    @Test
    void q4SelfJoinMapsEmployeesToManagers() {
        List<Map<String, String>> q4 = results.get(3);
        assertEquals(6, q4.size());
        assertEquals("TOP-LEVEL", q4.get(0).get("manager_name"));
        assertEquals("Vikram Sen", q4.get(1).get("manager_name"));
        assertEquals("Ananya Rao", q4.get(2).get("manager_name"));
    }

    @Test
    void q5UnionCombinesAllProductsAndSuppliers() {
        List<Map<String, String>> q5 = results.get(4);
        // 10 products + 4 suppliers = 14 rows
        assertEquals(14, q5.size());
        assertTrue(q5.stream().anyMatch(r -> "PRODUCT".equals(r.get("record_type"))));
        assertTrue(q5.stream().anyMatch(r -> "SUPPLIER".equals(r.get("record_type"))));
    }

    @Test
    void q7IdentifiesNeverOrderedProduct() {
        List<Map<String, String>> q7 = results.get(6);
        assertEquals(1, q7.size());
        assertEquals("Smart Conference Webcam", q7.get(0).get("product_name"));
    }
}
