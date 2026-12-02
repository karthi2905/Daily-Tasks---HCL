package com.technova.subscription.model;

import java.time.ZonedDateTime;

/**
 * Computed schedule, remaining time, grace window, and IST/UTC timestamps for a subscription.
 */
public record SubscriptionSummary(
        String subscriptionId,
        String customerName,
        SubscriptionPlan plan,
        ZonedDateTime startIst,
        ZonedDateTime startUtc,
        ZonedDateTime expiryIst,
        ZonedDateTime expiryUtc,
        ZonedDateTime graceEndIst,
        ZonedDateTime graceEndUtc,
        long daysRemaining,
        long graceDaysRemaining,
        SubscriptionStatus status
) {
}
