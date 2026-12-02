package com.technova.subscription.model;

/**
 * Subscription billing tiers with their billing cycle duration and default grace period.
 */
public enum SubscriptionPlan {
    MONTHLY("Monthly Basic", 1, 5),
    QUARTERLY("Quarterly Pro", 3, 7),
    ANNUAL("Annual Enterprise", 12, 14);

    private final String displayName;
    private final int durationMonths;
    private final int defaultGraceDays;

    SubscriptionPlan(String displayName, int durationMonths, int defaultGraceDays) {
        this.displayName = displayName;
        this.durationMonths = durationMonths;
        this.defaultGraceDays = defaultGraceDays;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public int getDefaultGraceDays() {
        return defaultGraceDays;
    }
}
