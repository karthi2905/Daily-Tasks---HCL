package com.technova.salesanalytics.model;

/**
 * Lifecycle status of a customer order.
 */
public enum OrderStatus {
    COMPLETED,
    PENDING,
    CANCELLED;

    public boolean isCompleted() {
        return this == COMPLETED;
    }
}
