package com.technova.subscription.model;

/**
 * Lifecycle state of a subscription evaluated at a given reference date-time.
 */
public enum SubscriptionStatus {
    ACTIVE,
    EXPIRING_SOON,
    IN_GRACE_PERIOD,
    EXPIRED
}
