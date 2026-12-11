package com.technova.copilotlab.model;

import java.math.BigDecimal;

/**
 * Result row for Stream Pipeline 3 (Top-N VIP customers by average completed order value).
 */
public record VipAverageResult(
        String customerId,
        String customerName,
        int completedOrders,
        int totalUnits,
        BigDecimal averageOrderValue
) {
}
