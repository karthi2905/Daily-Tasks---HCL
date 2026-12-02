package com.technova.subscription.model;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Immutable subscription entity anchored in IST (Asia/Kolkata).
 */
public final class Subscription {

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    private final String subscriptionId;
    private final String customerName;
    private final String customerEmail;
    private final SubscriptionPlan plan;
    private final ZonedDateTime startDateTimeIst;
    private final int gracePeriodDays;
    private final boolean autoRenew;

    public Subscription(
            String subscriptionId,
            String customerName,
            String customerEmail,
            SubscriptionPlan plan,
            ZonedDateTime startDateTime,
            int gracePeriodDays,
            boolean autoRenew
    ) {
        if (subscriptionId == null || subscriptionId.isBlank()) {
            throw new IllegalArgumentException("Subscription ID must not be blank");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException("Customer email must not be blank");
        }
        if (gracePeriodDays < 0) {
            throw new IllegalArgumentException("Grace period days cannot be negative: " + gracePeriodDays);
        }

        this.subscriptionId = subscriptionId.trim();
        this.customerName = customerName.trim();
        this.customerEmail = customerEmail.trim();
        this.plan = Objects.requireNonNull(plan, "Subscription plan must not be null");
        this.startDateTimeIst = Objects.requireNonNull(startDateTime, "Start date-time must not be null")
                .withZoneSameInstant(IST_ZONE);
        this.gracePeriodDays = gracePeriodDays;
        this.autoRenew = autoRenew;
    }

    public Subscription(
            String subscriptionId,
            String customerName,
            String customerEmail,
            SubscriptionPlan plan,
            ZonedDateTime startDateTime,
            boolean autoRenew
    ) {
        this(
                subscriptionId,
                customerName,
                customerEmail,
                plan,
                startDateTime,
                Objects.requireNonNull(plan, "Subscription plan must not be null").getDefaultGraceDays(),
                autoRenew
        );
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public SubscriptionPlan getPlan() {
        return plan;
    }

    public ZonedDateTime getStartDateTimeIst() {
        return startDateTimeIst;
    }

    public int getGracePeriodDays() {
        return gracePeriodDays;
    }

    public boolean isAutoRenew() {
        return autoRenew;
    }

    @Override
    public String toString() {
        return "Subscription[id=%s, customer=%s, plan=%s, startIst=%s, graceDays=%d]"
                .formatted(subscriptionId, customerName, plan, startDateTimeIst, gracePeriodDays);
    }
}
