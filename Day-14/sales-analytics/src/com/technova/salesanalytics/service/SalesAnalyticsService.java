package com.technova.salesanalytics.service;

import com.technova.salesanalytics.model.Order;
import com.technova.salesanalytics.model.OrderStatus;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Core Java Streams & Collectors engine for Sales Analytics and Parallel Benchmarking.
 */
public class SalesAnalyticsService {

    /**
     * Aggregated revenue summary for a customer.
     */
    public record CustomerSpend(String customerId, String customerName, double totalRevenue, long orderCount) {}

    /**
     * Timing and verification summary comparing sequential vs parallel stream execution.
     */
    public record BenchmarkResult(
            int orderCount,
            int iterationsPerOrder,
            int availableProcessors,
            double sequentialAvgMs,
            double parallelAvgMs,
            double speedupFactor,
            double sequentialChecksum,
            double parallelChecksum
    ) {}

    public static final int DEFAULT_CPU_WORK_ITERATIONS = 4_000;

    /**
     * Computes total revenue per product category using {@code Collectors.groupingBy}
     * combined with {@code Collectors.summingDouble}, sorted descending by revenue.
     */
    public Map<String, Double> computeRevenueByCategory(List<Order> orders) {
        Objects.requireNonNull(orders, "Orders list cannot be null");

        Map<String, Double> rawByCategory = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getCategory,
                        Collectors.summingDouble(Order::getTotalAmount)
                ));

        return rawByCategory.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    /**
     * Identifies the top 3 customers by cumulative order spend.
     */
    public List<CustomerSpend> findTop3Customers(List<Order> orders) {
        return findTopCustomers(orders, 3);
    }

    /**
     * Identifies the top N customers by cumulative order spend.
     */
    public List<CustomerSpend> findTopCustomers(List<Order> orders, int limit) {
        Objects.requireNonNull(orders, "Orders list cannot be null");
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }

        return orders.stream()
                .collect(Collectors.groupingBy(Order::getCustomerId))
                .entrySet().stream()
                .map(entry -> {
                    List<Order> customerOrders = entry.getValue();
                    String customerName = customerOrders.get(0).getCustomerName();
                    double totalRevenue = customerOrders.stream()
                            .mapToDouble(Order::getTotalAmount)
                            .sum();
                    return new CustomerSpend(entry.getKey(), customerName, totalRevenue, customerOrders.size());
                })
                .sorted(Comparator.comparingDouble(CustomerSpend::totalRevenue).reversed()
                        .thenComparing(CustomerSpend::customerId))
                .limit(limit)
                .toList();
    }

    /**
     * Partitions orders into completed ({@code true}) vs non-completed ({@code false})
     * using {@code Collectors.partitioningBy}.
     */
    public Map<Boolean, List<Order>> partitionCompletedVsOtherOrders(List<Order> orders) {
        Objects.requireNonNull(orders, "Orders list cannot be null");

        return orders.stream()
                .collect(Collectors.partitioningBy(Order::isCompleted));
    }

    /**
     * Partitions orders into matching a target {@link OrderStatus} ({@code true})
     * vs all other statuses ({@code false}) using {@code Collectors.partitioningBy}.
     */
    public Map<Boolean, List<Order>> partitionOrdersByStatus(List<Order> orders, OrderStatus targetStatus) {
        Objects.requireNonNull(orders, "Orders list cannot be null");
        Objects.requireNonNull(targetStatus, "Target status cannot be null");

        return orders.stream()
                .collect(Collectors.partitioningBy(order -> order.getStatus() == targetStatus));
    }

    /**
     * Groups orders by every {@link OrderStatus} for full status counts.
     */
    public Map<OrderStatus, Long> countOrdersByStatus(List<Order> orders) {
        Objects.requireNonNull(orders, "Orders list cannot be null");

        return orders.stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
    }

    /**
     * Computes average basket monetary value across orders. Returns 0.0 for empty input.
     */
    public double computeAverageBasketValue(List<Order> orders) {
        Objects.requireNonNull(orders, "Orders list cannot be null");
        if (orders.isEmpty()) {
            return 0.0;
        }
        return orders.stream()
                .collect(Collectors.averagingDouble(Order::getTotalAmount));
    }

    /**
     * Computes average item quantity per order across orders. Returns 0.0 for empty input.
     */
    public double computeAverageBasketItems(List<Order> orders) {
        Objects.requireNonNull(orders, "Orders list cannot be null");
        if (orders.isEmpty()) {
            return 0.0;
        }
        return orders.stream()
                .collect(Collectors.averagingInt(Order::getQuantity));
    }

    /**
     * Returns a sorted, deduplicated, comma-joined string of all product names in the orders list.
     */
    public String buildCommaJoinedProductList(List<Order> orders) {
        Objects.requireNonNull(orders, "Orders list cannot be null");

        return orders.stream()
                .map(Order::getProductName)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
    }

    /**
     * Stateless, pure CPU-intensive transformation applied to each order inside {@code map(...)}.
     * Simulates non-trivial quantitative risk, elasticity, and discount modeling per order.
     */
    public static double computeCpuHeavyOrderScore(Order order, int iterations) {
        double base = order.getTotalAmount() * 0.01 + order.getQuantity() * 1.37 + (order.getOrderId() % 97);
        double acc = 0.0;
        for (int i = 1; i <= iterations; i++) {
            double angle = (base + i * 0.001) % 3.141592653589793;
            acc += Math.sin(angle) * Math.cos(angle * 0.5) + Math.sqrt(base + (i & 31));
        }
        return acc / iterations;
    }

    /**
     * Executes the CPU-heavy {@code mapToDouble} pipeline using a sequential stream.
     */
    public double runCpuHeavySequential(List<Order> orders, int iterations) {
        Objects.requireNonNull(orders, "Orders list cannot be null");
        return orders.stream()
                .mapToDouble(order -> computeCpuHeavyOrderScore(order, iterations))
                .sum();
    }

    /**
     * Executes the CPU-heavy {@code mapToDouble} pipeline using a parallel stream.
     */
    public double runCpuHeavyParallel(List<Order> orders, int iterations) {
        Objects.requireNonNull(orders, "Orders list cannot be null");
        return orders.parallelStream()
                .mapToDouble(order -> computeCpuHeavyOrderScore(order, iterations))
                .sum();
    }

    /**
     * Warms up the JIT compiler and benchmarks sequential vs parallel execution for the CPU-heavy map.
     */
    public BenchmarkResult benchmarkSequentialVsParallel(
            List<Order> orders,
            int iterationsPerOrder,
            int warmupRuns,
            int measuredRuns
    ) {
        Objects.requireNonNull(orders, "Orders list cannot be null");
        if (iterationsPerOrder <= 0 || warmupRuns < 0 || measuredRuns <= 0) {
            throw new IllegalArgumentException("Invalid benchmark parameters");
        }

        for (int w = 0; w < warmupRuns; w++) {
            runCpuHeavySequential(orders, iterationsPerOrder);
            runCpuHeavyParallel(orders, iterationsPerOrder);
        }

        double seqChecksum = 0.0;
        long seqTotalNs = 0L;
        for (int r = 0; r < measuredRuns; r++) {
            long start = System.nanoTime();
            seqChecksum = runCpuHeavySequential(orders, iterationsPerOrder);
            seqTotalNs += (System.nanoTime() - start);
        }

        double parChecksum = 0.0;
        long parTotalNs = 0L;
        for (int r = 0; r < measuredRuns; r++) {
            long start = System.nanoTime();
            parChecksum = runCpuHeavyParallel(orders, iterationsPerOrder);
            parTotalNs += (System.nanoTime() - start);
        }

        double seqAvgMs = (seqTotalNs / (double) measuredRuns) / 1_000_000.0;
        double parAvgMs = (parTotalNs / (double) measuredRuns) / 1_000_000.0;
        double speedup = parAvgMs > 0.0 ? seqAvgMs / parAvgMs : 0.0;

        return new BenchmarkResult(
                orders.size(),
                iterationsPerOrder,
                Runtime.getRuntime().availableProcessors(),
                seqAvgMs,
                parAvgMs,
                speedup,
                seqChecksum,
                parChecksum
        );
    }
}
