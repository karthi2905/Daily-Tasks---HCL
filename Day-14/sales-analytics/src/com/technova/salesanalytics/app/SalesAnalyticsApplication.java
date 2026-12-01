package com.technova.salesanalytics.app;

import com.technova.salesanalytics.model.Order;
import com.technova.salesanalytics.model.OrderStatus;
import com.technova.salesanalytics.service.SalesAnalyticsService;
import com.technova.salesanalytics.service.SalesAnalyticsService.BenchmarkResult;
import com.technova.salesanalytics.service.SalesAnalyticsService.CustomerSpend;
import com.technova.salesanalytics.util.OrderDatasetGenerator;

import java.util.List;
import java.util.Map;

/**
 * Console application demonstrating Day 14 Sales Analytics across 1,000 orders.
 */
public class SalesAnalyticsApplication {

    public static void main(String[] args) {
        SalesAnalyticsService analytics = new SalesAnalyticsService();
        List<Order> orders = OrderDatasetGenerator.INSTANCE.get();

        System.out.println("==========================================================================");
        System.out.println("         DAY 14 — SALES ANALYTICS (JAVA STREAMS & PARALLEL BENCHMARK)");
        System.out.println("==========================================================================");
        System.out.printf("Loaded %,d deterministic sales orders.%n%n", orders.size());

        // 1. Revenue by Category (Collectors.groupingBy + Collectors.summingDouble)
        System.out.println("[1] REVENUE BY CATEGORY (groupingBy + summingDouble)");
        System.out.println("--------------------------------------------------------------------------");
        Map<String, Double> revenueByCategory = analytics.computeRevenueByCategory(orders);
        double grandTotal = revenueByCategory.values().stream().mapToDouble(Double::doubleValue).sum();
        revenueByCategory.forEach((category, revenue) ->
                System.out.printf("  %-18s : $%,12.2f  (%.1f%%)%n", category, revenue, (revenue * 100.0) / grandTotal)
        );
        System.out.printf("  %-18s : $%,12.2f%n%n", "TOTAL REVENUE", grandTotal);

        // 2. Top 3 Customers
        System.out.println("[2] TOP 3 CUSTOMERS BY TOTAL SPEND");
        System.out.println("--------------------------------------------------------------------------");
        List<CustomerSpend> top3 = analytics.findTop3Customers(orders);
        for (int i = 0; i < top3.size(); i++) {
            CustomerSpend cs = top3.get(i);
            System.out.printf("  #%d %-24s (%s) : $%,11.2f across %d orders%n",
                    i + 1, cs.customerName(), cs.customerId(), cs.totalRevenue(), cs.orderCount());
        }
        System.out.println();

        // 3. Orders Partitioned by Status (Collectors.partitioningBy)
        System.out.println("[3] ORDERS PARTITIONED BY STATUS (Collectors.partitioningBy)");
        System.out.println("--------------------------------------------------------------------------");
        Map<Boolean, List<Order>> completedPartition = analytics.partitionCompletedVsOtherOrders(orders);
        Map<OrderStatus, Long> statusCounts = analytics.countOrdersByStatus(orders);
        System.out.printf("  Completed (true)     : %,d orders%n", completedPartition.get(true).size());
        System.out.printf("  Non-Completed (false): %,d orders (Pending: %,d, Cancelled: %,d)%n%n",
                completedPartition.get(false).size(),
                statusCounts.getOrDefault(OrderStatus.PENDING, 0L),
                statusCounts.getOrDefault(OrderStatus.CANCELLED, 0L));

        // 4. Average Basket Size
        System.out.println("[4] AVERAGE BASKET SIZE");
        System.out.println("--------------------------------------------------------------------------");
        double avgBasketValue = analytics.computeAverageBasketValue(orders);
        double avgBasketItems = analytics.computeAverageBasketItems(orders);
        System.out.printf("  Average Basket Value : $%,.2f per order%n", avgBasketValue);
        System.out.printf("  Average Basket Items : %.2f units per order%n%n", avgBasketItems);

        // 5. Comma-Joined Distinct Product List
        System.out.println("[5] COMMA-JOINED DISTINCT PRODUCT LIST (Collectors.joining)");
        System.out.println("--------------------------------------------------------------------------");
        String joinedProducts = analytics.buildCommaJoinedProductList(orders);
        System.out.println("  " + joinedProducts);
        System.out.println();

        // 6. Sequential vs Parallel Benchmark for a CPU-Heavy Map
        System.out.println("[6] SEQUENTIAL VS PARALLEL BENCHMARK (CPU-HEAVY MAP)");
        System.out.println("--------------------------------------------------------------------------");
        BenchmarkResult benchmark = analytics.benchmarkSequentialVsParallel(
                orders,
                SalesAnalyticsService.DEFAULT_CPU_WORK_ITERATIONS,
                2,
                5
        );
        System.out.printf("  Orders Processed     : %,d (%d math iterations/order)%n",
                benchmark.orderCount(), benchmark.iterationsPerOrder());
        System.out.printf("  Available CPU Cores  : %d%n", benchmark.availableProcessors());
        System.out.printf("  Sequential Avg Time  : %.2f ms  (checksum: %.4f)%n",
                benchmark.sequentialAvgMs(), benchmark.sequentialChecksum());
        System.out.printf("  Parallel Avg Time    : %.2f ms  (checksum: %.4f)%n",
                benchmark.parallelAvgMs(), benchmark.parallelChecksum());
        System.out.printf("  Measured Speedup     : %.2fx%n", benchmark.speedupFactor());
        System.out.println("==========================================================================");
    }
}
