package com.technova.salesanalytics;

import com.technova.salesanalytics.model.Order;
import com.technova.salesanalytics.model.OrderStatus;
import com.technova.salesanalytics.service.SalesAnalyticsService;
import com.technova.salesanalytics.service.SalesAnalyticsService.BenchmarkResult;
import com.technova.salesanalytics.service.SalesAnalyticsService.CustomerSpend;
import com.technova.salesanalytics.util.OrderDatasetGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 14 — Sales Analytics Unit Tests")
class SalesAnalyticsTest {

    private SalesAnalyticsService service;
    private List<Order> sampleOrders;
    private List<Order> thousandOrders;

    @BeforeEach
    void setUp() {
        service = new SalesAnalyticsService();
        LocalDate d = LocalDate.of(2026, 6, 1);

        sampleOrders = List.of(
                new Order(1, "C1", "Alice", "Laptop Pro", "Electronics", 2, 1000.0, OrderStatus.COMPLETED, d),
                new Order(2, "C2", "Bob", "Desk Chair", "Furniture", 1, 500.0, OrderStatus.COMPLETED, d),
                new Order(3, "C1", "Alice", "USB Hub", "Electronics", 3, 50.0, OrderStatus.PENDING, d),
                new Order(4, "C3", "Carol", "Standing Desk", "Furniture", 1, 800.0, OrderStatus.COMPLETED, d),
                new Order(5, "C4", "Dave", "Paper Box", "Office Supplies", 4, 25.0, OrderStatus.CANCELLED, d),
                new Order(6, "C2", "Bob", "Laptop Pro", "Electronics", 1, 1000.0, OrderStatus.COMPLETED, d)
        );

        thousandOrders = OrderDatasetGenerator.INSTANCE.get();
    }

    @Test
    @DisplayName("Order Validation: Enforces positive ID, positive quantity, finite price, and non-null fields")
    void testOrderValidation() {
        LocalDate d = LocalDate.of(2026, 1, 1);
        assertThrows(IllegalArgumentException.class, () ->
                new Order(0, "C1", "Alice", "Item", "Cat", 1, 10.0, OrderStatus.COMPLETED, d));
        assertThrows(IllegalArgumentException.class, () ->
                new Order(1, " ", "Alice", "Item", "Cat", 1, 10.0, OrderStatus.COMPLETED, d));
        assertThrows(IllegalArgumentException.class, () ->
                new Order(1, "C1", "Alice", "Item", "Cat", 0, 10.0, OrderStatus.COMPLETED, d));
        assertThrows(IllegalArgumentException.class, () ->
                new Order(1, "C1", "Alice", "Item", "Cat", 1, -1.0, OrderStatus.COMPLETED, d));
        assertThrows(IllegalArgumentException.class, () ->
                new Order(1, "C1", "Alice", "Item", "Cat", 1, Double.NaN, OrderStatus.COMPLETED, d));
        assertThrows(NullPointerException.class, () ->
                new Order(1, "C1", "Alice", "Item", "Cat", 1, 10.0, null, d));
    }

    @Test
    @DisplayName("Dataset Generator: Produces exactly 1,000 valid deterministic orders")
    void testDatasetGeneratorProducesThousandOrders() {
        assertEquals(1_000, thousandOrders.size());
        assertEquals(thousandOrders, OrderDatasetGenerator.INSTANCE.get());
        assertTrue(thousandOrders.stream().allMatch(o -> o.getTotalAmount() > 0.0));
    }

    @Test
    @DisplayName("Revenue by Category: Computes exact sums via groupingBy + summingDouble")
    void testRevenueByCategory() {
        Map<String, Double> revenue = service.computeRevenueByCategory(sampleOrders);

        assertEquals(3, revenue.size());
        // Electronics: (2*1000) + (3*50) + (1*1000) = 3150.0
        assertEquals(3150.0, revenue.get("Electronics"), 0.001);
        // Furniture: 500 + 800 = 1300.0
        assertEquals(1300.0, revenue.get("Furniture"), 0.001);
        // Office Supplies: 4 * 25 = 100.0
        assertEquals(100.0, revenue.get("Office Supplies"), 0.001);

        // Verify descending order of keys
        assertEquals(List.of("Electronics", "Furniture", "Office Supplies"), List.copyOf(revenue.keySet()));
    }

    @Test
    @DisplayName("Top 3 Customers: Ranks customers descending by cumulative spend and caps at 3")
    void testTop3Customers() {
        List<CustomerSpend> top3 = service.findTop3Customers(sampleOrders);

        assertEquals(3, top3.size());
        assertEquals("C1", top3.get(0).customerId());
        assertEquals(2150.0, top3.get(0).totalRevenue(), 0.001);
        assertEquals("C2", top3.get(1).customerId());
        assertEquals(1500.0, top3.get(1).totalRevenue(), 0.001);
        assertEquals("C3", top3.get(2).customerId());
        assertEquals(800.0, top3.get(2).totalRevenue(), 0.001);

        // Across 1,000 orders, verify descending monotonic order
        List<CustomerSpend> top3Thousand = service.findTop3Customers(thousandOrders);
        assertEquals(3, top3Thousand.size());
        assertTrue(top3Thousand.get(0).totalRevenue() >= top3Thousand.get(1).totalRevenue());
        assertTrue(top3Thousand.get(1).totalRevenue() >= top3Thousand.get(2).totalRevenue());
    }

    @Test
    @DisplayName("Partition by Status: Partitions completed vs non-completed and arbitrary target status")
    void testPartitionByStatus() {
        Map<Boolean, List<Order>> completedPartition = service.partitionCompletedVsOtherOrders(sampleOrders);
        assertEquals(4, completedPartition.get(true).size());
        assertEquals(2, completedPartition.get(false).size());

        Map<Boolean, List<Order>> cancelledPartition = service.partitionOrdersByStatus(sampleOrders, OrderStatus.CANCELLED);
        assertEquals(1, cancelledPartition.get(true).size());
        assertEquals(5, cancelledPartition.get(false).size());

        Map<Boolean, List<Order>> thousandPartition = service.partitionCompletedVsOtherOrders(thousandOrders);
        assertEquals(1_000, thousandPartition.get(true).size() + thousandPartition.get(false).size());
    }

    @Test
    @DisplayName("Average Basket Size: Computes accurate monetary and unit averages including empty edge case")
    void testAverageBasketSize() {
        // Total revenue = 3150 + 1300 + 100 = 4550 across 6 orders -> 758.333...
        assertEquals(4550.0 / 6.0, service.computeAverageBasketValue(sampleOrders), 0.001);
        // Total units = 2 + 1 + 3 + 1 + 4 + 1 = 12 across 6 orders -> 2.0
        assertEquals(2.0, service.computeAverageBasketItems(sampleOrders), 0.001);

        assertEquals(0.0, service.computeAverageBasketValue(Collections.emptyList()), 0.001);
        assertEquals(0.0, service.computeAverageBasketItems(Collections.emptyList()), 0.001);
    }

    @Test
    @DisplayName("Comma-Joined Product List: Deduplicates, sorts alphabetically, and joins with ', '")
    void testCommaJoinedProductList() {
        String joined = service.buildCommaJoinedProductList(sampleOrders);
        assertEquals("Desk Chair, Laptop Pro, Paper Box, Standing Desk, USB Hub", joined);
        assertEquals("", service.buildCommaJoinedProductList(Collections.emptyList()));

        String thousandJoined = service.buildCommaJoinedProductList(thousandOrders);
        assertFalse(thousandJoined.isEmpty());
        assertTrue(thousandJoined.contains(", "));
        assertEquals(15, thousandJoined.split(", ").length);
    }

    @Test
    @DisplayName("Sequential vs Parallel Benchmark: Produces matching checksums and valid positive timings")
    void testSequentialVsParallelConsistency() {
        BenchmarkResult result = service.benchmarkSequentialVsParallel(thousandOrders, 500, 1, 2);

        assertEquals(1_000, result.orderCount());
        assertTrue(result.sequentialAvgMs() > 0.0);
        assertTrue(result.parallelAvgMs() > 0.0);
        assertEquals(result.sequentialChecksum(), result.parallelChecksum(), 1e-6);
    }
}
