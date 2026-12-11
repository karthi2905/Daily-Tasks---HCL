package com.technova.copilotlab;

import com.technova.copilotlab.data.KnownTestDataset;
import com.technova.copilotlab.model.OrderRecord;
import com.technova.copilotlab.model.VipAverageResult;
import com.technova.copilotlab.sql.SqlReportRunner;
import com.technova.copilotlab.sql.SqlReportRunner.SqlExecutionResult;
import com.technova.copilotlab.streams.CopilotInitialStreams;
import com.technova.copilotlab.streams.VerifiedStreamPipelines;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies all 3 Java Stream pipelines and 3 SQL reports against the deterministic
 * ground-truth dataset, proving both that Copilot's initial versions fail/mismatch
 * and that the corrected versions match every known answer exactly.
 */
class CopilotVerificationTest {

    private final List<OrderRecord> orders = KnownTestDataset.orders();

    @Test
    @DisplayName("SP-1: Copilot initial revenue-by-category fails; corrected matches known totals & descending order")
    void verifyStreamPipeline1_revenueByCategory() {
        Map<String, BigDecimal> buggy = CopilotInitialStreams.revenueByCategoryInitial(orders);
        Map<String, BigDecimal> known = KnownTestDataset.expectedRevenueByCategory();
        assertNotEquals(known, buggy, "Copilot initial SP-1 should diverge from known answer");

        Map<String, BigDecimal> fixed = VerifiedStreamPipelines.revenueByCategory(orders);
        assertEquals(known, fixed);
        assertEquals(List.of("Electronics", "Furniture", "Peripherals"), List.copyOf(fixed.keySet()));
    }

    @Test
    @DisplayName("SP-2: Copilot 2-arg toMap throws IllegalStateException; corrected returns latest completed order per customer")
    void verifyStreamPipeline2_latestCompletedOrderPerCustomer() {
        assertThrows(IllegalStateException.class,
                () -> CopilotInitialStreams.latestCompletedOrderByCustomerCopilot2Arg(orders),
                "Copilot 2-arg toMap must fail on duplicate customer CUST-101");

        Map<String, OrderRecord> fixed = VerifiedStreamPipelines.latestCompletedOrderByCustomer(orders);
        Map<String, String> actualIds = new LinkedHashMap<>();
        fixed.forEach((k, v) -> actualIds.put(k, v.orderId()));

        assertEquals(KnownTestDataset.expectedLatestCompletedOrderIdByCustomer(), actualIds);
        assertEquals(List.of("CUST-101", "CUST-102", "CUST-103"), List.copyOf(fixed.keySet()));
    }

    @Test
    @DisplayName("SP-3: Copilot per-order quantity filter & ascending sort fail; corrected matches top-2 VIP averages")
    void verifyStreamPipeline3_topVipCustomers() {
        List<VipAverageResult> buggy = CopilotInitialStreams.topVipCustomersInitial(orders, 2);
        List<VipAverageResult> known = KnownTestDataset.expectedTopVipAverages();
        assertNotEquals(known, buggy, "Copilot initial SP-3 should produce wrong order and wrong CUST-101 avg");

        List<VipAverageResult> fixed = VerifiedStreamPipelines.topVipCustomers(orders, 2);
        assertEquals(known, fixed);
    }

    @Test
    @DisplayName("SQL-1: Copilot inner join inflates shipping & drops zero-order customer; corrected matches exact spend")
    void verifySqlReport1_customerLifetimeSpend() throws Exception {
        SqlReportRunner runner = new SqlReportRunner();
        List<String> buggySqls = runner.loadStatements("sql/02_copilot_initial_sql.sql");
        List<String> fixedSqls = runner.loadStatements("sql/03_corrected_sql_reports.sql");

        try (Connection conn = runner.openSeededConnection()) {
            SqlExecutionResult buggy = runner.executeSingleQuery(conn, buggySqls.get(0));
            assertTrue(buggy.succeeded());
            assertEquals(3, buggy.rows().size(), "Buggy INNER JOIN drops customer 104");
            assertEquals(new BigDecimal("125.00"), buggy.rows().get(0).get("shipping_total"),
                    "Buggy fan-out double-counts order 1001 shipping (50 -> 100 + 25 = 125)");

            SqlExecutionResult fixed = runner.executeSingleQuery(conn, fixedSqls.get(0));
            assertTrue(fixed.succeeded(), () -> "Corrected SQL-1 failed: " + fixed.errorMessage());
            assertEquals(4, fixed.rows().size());

            // Row 0: 101 Aarav Mehta -> 2 completed orders, 1400.00 items, 75.00 shipping, 1475.00 total
            assertEquals(101, ((Number) fixed.rows().get(0).get("customer_id")).intValue());
            assertEquals(2L, ((Number) fixed.rows().get(0).get("completed_orders")).longValue());
            assertEquals(new BigDecimal("1400.00"), fixed.rows().get(0).get("items_spend"));
            assertEquals(new BigDecimal("75.00"), fixed.rows().get(0).get("shipping_total"));
            assertEquals(new BigDecimal("1475.00"), fixed.rows().get(0).get("grand_total"));

            // Row 1: 103 Rohan Verma -> 1 order, 600.00 items, 40.00 shipping, 640.00 total
            assertEquals(103, ((Number) fixed.rows().get(1).get("customer_id")).intValue());
            assertEquals(new BigDecimal("640.00"), fixed.rows().get(1).get("grand_total"));

            // Row 2: 102 Diya Nair -> 1 order, 360.00 items, 30.00 shipping, 390.00 total
            assertEquals(102, ((Number) fixed.rows().get(2).get("customer_id")).intValue());
            assertEquals(new BigDecimal("390.00"), fixed.rows().get(2).get("grand_total"));

            // Row 3: 104 Sneha Iyer -> 0 orders, 0.00 items, 0.00 shipping, 0.00 total
            assertEquals(104, ((Number) fixed.rows().get(3).get("customer_id")).intValue());
            assertEquals(0L, ((Number) fixed.rows().get(3).get("completed_orders")).longValue());
            assertEquals(new BigDecimal("0.00"), fixed.rows().get(3).get("grand_total"));
        }
    }

    @Test
    @DisplayName("SQL-2: Copilot nested SUM(SUM(...)) errors; corrected CTE + window function matches category shares")
    void verifySqlReport2_categoryRevenueShare() throws Exception {
        SqlReportRunner runner = new SqlReportRunner();
        List<String> buggySqls = runner.loadStatements("sql/02_copilot_initial_sql.sql");
        List<String> fixedSqls = runner.loadStatements("sql/03_corrected_sql_reports.sql");

        try (Connection conn = runner.openSeededConnection()) {
            SqlExecutionResult buggy = runner.executeSingleQuery(conn, buggySqls.get(1));
            assertFalse(buggy.succeeded(), "Copilot nested aggregate SUM(SUM(...)) must fail");

            SqlExecutionResult fixed = runner.executeSingleQuery(conn, fixedSqls.get(1));
            assertTrue(fixed.succeeded(), () -> "Corrected SQL-2 failed: " + fixed.errorMessage());
            assertEquals(3, fixed.rows().size());

            assertEquals("Electronics", fixed.rows().get(0).get("category"));
            assertEquals(2L, ((Number) fixed.rows().get(0).get("units_sold")).longValue());
            assertEquals(new BigDecimal("1260.00"), fixed.rows().get(0).get("net_revenue"));
            assertEquals(new BigDecimal("53.39"), fixed.rows().get(0).get("revenue_share_pct"));

            assertEquals("Furniture", fixed.rows().get(1).get("category"));
            assertEquals(3L, ((Number) fixed.rows().get(1).get("units_sold")).longValue());
            assertEquals(new BigDecimal("900.00"), fixed.rows().get(1).get("net_revenue"));
            assertEquals(new BigDecimal("38.14"), fixed.rows().get(1).get("revenue_share_pct"));

            assertEquals("Peripherals", fixed.rows().get(2).get("category"));
            assertEquals(2L, ((Number) fixed.rows().get(2).get("units_sold")).longValue());
            assertEquals(new BigDecimal("200.00"), fixed.rows().get(2).get("net_revenue"));
            assertEquals(new BigDecimal("8.47"), fixed.rows().get(2).get("revenue_share_pct"));
        }
    }

    @Test
    @DisplayName("SQL-3: Copilot aggregate in WHERE errors; corrected CTE matches products above 590.00 avg")
    void verifySqlReport3_aboveAverageProducts() throws Exception {
        SqlReportRunner runner = new SqlReportRunner();
        List<String> buggySqls = runner.loadStatements("sql/02_copilot_initial_sql.sql");
        List<String> fixedSqls = runner.loadStatements("sql/03_corrected_sql_reports.sql");

        try (Connection conn = runner.openSeededConnection()) {
            SqlExecutionResult buggy = runner.executeSingleQuery(conn, buggySqls.get(2));
            assertFalse(buggy.succeeded(), "Copilot WHERE SUM(...) must fail");

            SqlExecutionResult fixed = runner.executeSingleQuery(conn, fixedSqls.get(2));
            assertTrue(fixed.succeeded(), () -> "Corrected SQL-3 failed: " + fixed.errorMessage());
            assertEquals(2, fixed.rows().size());

            assertEquals(1, ((Number) fixed.rows().get(0).get("product_id")).intValue());
            assertEquals("Laptop Pro 15", fixed.rows().get(0).get("product_name"));
            assertEquals(new BigDecimal("900.00"), fixed.rows().get(0).get("product_revenue"));

            assertEquals(5, ((Number) fixed.rows().get(1).get("product_id")).intValue());
            assertEquals("Ergo Chair", fixed.rows().get(1).get("product_name"));
            assertEquals(3L, ((Number) fixed.rows().get(1).get("total_units")).longValue());
            assertEquals(new BigDecimal("900.00"), fixed.rows().get(1).get("product_revenue"));
        }
    }
}
