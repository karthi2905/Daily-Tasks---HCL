package com.technova.copilotlab.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable order line record shared across the stream pipeline verification suite.
 */
public record OrderRecord(
        String orderId,
        String customerId,
        String customerName,
        CustomerTier tier,
        String category,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal discountPct,
        OrderStatus status,
        LocalDate orderDate
) {
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    public OrderRecord {
        Objects.requireNonNull(orderId, "orderId must not be null");
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(customerName, "customerName must not be null");
        Objects.requireNonNull(tier, "tier must not be null");
        Objects.requireNonNull(category, "category must not be null");
        Objects.requireNonNull(productName, "productName must not be null");
        Objects.requireNonNull(unitPrice, "unitPrice must not be null");
        Objects.requireNonNull(discountPct, "discountPct must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(orderDate, "orderDate must not be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive: " + quantity);
        }
    }

    /**
     * Exact net line revenue: quantity * unitPrice * (1 - discountPct / 100), rounded HALF_UP to 2 decimals.
     */
    public BigDecimal netAmount() {
        BigDecimal gross = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal multiplier = ONE_HUNDRED.subtract(discountPct)
                .divide(ONE_HUNDRED, 6, RoundingMode.HALF_UP);
        return gross.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}
