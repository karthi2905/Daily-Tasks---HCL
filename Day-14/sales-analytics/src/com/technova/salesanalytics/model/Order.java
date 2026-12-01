package com.technova.salesanalytics.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable domain entity representing a single sales order.
 */
public final class Order {

    private final long orderId;
    private final String customerId;
    private final String customerName;
    private final String productName;
    private final String category;
    private final int quantity;
    private final double unitPrice;
    private final OrderStatus status;
    private final LocalDate orderDate;

    public Order(
            long orderId,
            String customerId,
            String customerName,
            String productName,
            String category,
            int quantity,
            double unitPrice,
            OrderStatus status,
            LocalDate orderDate
    ) {
        if (orderId <= 0) {
            throw new IllegalArgumentException("Order ID must be positive");
        }
        this.customerId = requireNonBlank(customerId, "Customer ID");
        this.customerName = requireNonBlank(customerName, "Customer name");
        this.productName = requireNonBlank(productName, "Product name");
        this.category = requireNonBlank(category, "Category");

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (Double.isNaN(unitPrice) || Double.isInfinite(unitPrice) || unitPrice < 0.0) {
            throw new IllegalArgumentException("Unit price must be a finite non-negative number");
        }

        this.orderId = orderId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = Objects.requireNonNull(status, "Order status cannot be null");
        this.orderDate = Objects.requireNonNull(orderDate, "Order date cannot be null");
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " cannot be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return trimmed;
    }

    public long getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public double getTotalAmount() {
        return unitPrice * quantity;
    }

    public boolean isCompleted() {
        return status.isCompleted();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Order other)) return false;
        return orderId == other.orderId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }

    @Override
    public String toString() {
        return String.format(
                "Order{id=%d, customer='%s (%s)', product='%s', category='%s', qty=%d, total=%.2f, status=%s, date=%s}",
                orderId, customerName, customerId, productName, category, quantity, getTotalAmount(), status, orderDate
        );
    }
}
