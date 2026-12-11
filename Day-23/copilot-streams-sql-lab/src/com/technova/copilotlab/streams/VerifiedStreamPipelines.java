package com.technova.copilotlab.streams;

import com.technova.copilotlab.model.CustomerTier;
import com.technova.copilotlab.model.OrderRecord;
import com.technova.copilotlab.model.OrderStatus;
import com.technova.copilotlab.model.VipAverageResult;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Corrected and verified Java Stream pipelines satisfying all written requirements
 * and matching the deterministic ground-truth test dataset.
 */
public final class VerifiedStreamPipelines {

    private VerifiedStreamPipelines() {
    }

    /**
     * [VERIFIED SP-1] Net completed revenue by category, rounded HALF_UP to 2 decimals,
     * sorted descending by revenue (ties broken alphabetically by category).
     */
    public static Map<String, BigDecimal> revenueByCategory(List<OrderRecord> orders) {
        Map<String, BigDecimal> totals = orders.stream()
                .filter(o -> o.status() == OrderStatus.COMPLETED)
                .collect(Collectors.groupingBy(
                        OrderRecord::category,
                        Collectors.reducing(BigDecimal.ZERO, OrderRecord::netAmount, BigDecimal::add)
                ));

        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().setScale(2, RoundingMode.HALF_UP),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    /**
     * [VERIFIED SP-2] Most recent COMPLETED order per customer, sorted ascending by customerId.
     */
    public static Map<String, OrderRecord> latestCompletedOrderByCustomer(List<OrderRecord> orders) {
        Comparator<OrderRecord> byLatestDate = Comparator
                .comparing(OrderRecord::orderDate)
                .thenComparing(OrderRecord::orderId);

        return orders.stream()
                .filter(o -> o.status() == OrderStatus.COMPLETED)
                .collect(Collectors.toMap(
                        OrderRecord::customerId,
                        Function.identity(),
                        BinaryOperator.maxBy(byLatestDate),
                        TreeMap::new
                ));
    }

    /**
     * [VERIFIED SP-3] Top-N VIP customers with >= 2 total completed units,
     * ordered descending by average completed order value (ties broken by customerId).
     */
    public static List<VipAverageResult> topVipCustomers(List<OrderRecord> orders, int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive: " + limit);
        }

        Map<String, List<OrderRecord>> vipOrdersByCustomer = orders.stream()
                .filter(o -> o.tier() == CustomerTier.VIP)
                .filter(o -> o.status() == OrderStatus.COMPLETED)
                .collect(Collectors.groupingBy(OrderRecord::customerId));

        return vipOrdersByCustomer.entrySet().stream()
                .map(entry -> {
                    List<OrderRecord> customerOrders = entry.getValue();
                    int totalUnits = customerOrders.stream().mapToInt(OrderRecord::quantity).sum();
                    BigDecimal totalNet = customerOrders.stream()
                            .map(OrderRecord::netAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal average = totalNet.divide(
                            BigDecimal.valueOf(customerOrders.size()),
                            2,
                            RoundingMode.HALF_UP
                    );
                    return new VipAverageResult(
                            entry.getKey(),
                            customerOrders.get(0).customerName(),
                            customerOrders.size(),
                            totalUnits,
                            average
                    );
                })
                .filter(result -> result.totalUnits() >= 2)
                .sorted(Comparator.comparing(VipAverageResult::averageOrderValue, Comparator.reverseOrder())
                        .thenComparing(VipAverageResult::customerId))
                .limit(limit)
                .toList();
    }
}
