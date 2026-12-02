package com.technova.subscription.service;

import com.technova.subscription.model.Subscription;

import java.util.List;

/**
 * Legacy null-returning lookup service kept as a before-refactoring baseline.
 * Callers must manually guard every return value against {@code null} or risk
 * {@link NullPointerException}.
 *
 * @deprecated Replaced by {@link SubscriptionLookupService} which returns {@link java.util.Optional}.
 */
@Deprecated
public class LegacyNullLookupService {

    private final List<Subscription> subscriptions;

    public LegacyNullLookupService(List<Subscription> subscriptions) {
        this.subscriptions = List.copyOf(subscriptions);
    }

    public Subscription findById(String subscriptionId) {
        if (subscriptionId == null || subscriptionId.isBlank()) {
            return null;
        }
        for (Subscription subscription : subscriptions) {
            if (subscription.getSubscriptionId().equalsIgnoreCase(subscriptionId.trim())) {
                return subscription;
            }
        }
        return null;
    }

    public Subscription findByCustomerEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        for (Subscription subscription : subscriptions) {
            if (subscription.getCustomerEmail().equalsIgnoreCase(email.trim())) {
                return subscription;
            }
        }
        return null;
    }
}
