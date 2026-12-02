package com.technova.subscription.service;

import com.technova.subscription.exception.SubscriptionNotFoundException;
import com.technova.subscription.model.Subscription;
import com.technova.subscription.model.SubscriptionStatus;
import com.technova.subscription.model.SubscriptionSummary;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Refactored null-safe lookup service returning {@link Optional} instead of {@code null}
 * and providing fail-fast {@code orElseThrow} accessors backed by {@link SubscriptionNotFoundException}.
 */
public class SubscriptionLookupService {

    private final List<Subscription> subscriptions;
    private final SubscriptionCalculator calculator;

    public SubscriptionLookupService(List<Subscription> subscriptions, SubscriptionCalculator calculator) {
        this.subscriptions = List.copyOf(Objects.requireNonNull(subscriptions, "Subscriptions list must not be null"));
        this.calculator = Objects.requireNonNull(calculator, "Calculator must not be null");
    }

    public Optional<Subscription> findById(String subscriptionId) {
        if (subscriptionId == null || subscriptionId.isBlank()) {
            return Optional.empty();
        }
        String normalizedId = subscriptionId.trim();
        return subscriptions.stream()
                .filter(sub -> sub.getSubscriptionId().equalsIgnoreCase(normalizedId))
                .findFirst();
    }

    public Optional<Subscription> findByCustomerEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String normalizedEmail = email.trim();
        return subscriptions.stream()
                .filter(sub -> sub.getCustomerEmail().equalsIgnoreCase(normalizedEmail))
                .findFirst();
    }

    public Optional<SubscriptionSummary> findUsableSummaryById(String subscriptionId, ZonedDateTime asOf) {
        return findById(subscriptionId)
                .map(sub -> calculator.summarize(sub, asOf))
                .filter(summary -> summary.status() != SubscriptionStatus.EXPIRED);
    }

    public Subscription getByIdOrThrow(String subscriptionId) {
        return findById(subscriptionId)
                .orElseThrow(() -> new SubscriptionNotFoundException(
                        "Subscription not found for ID: " + subscriptionId,
                        subscriptionId
                ));
    }

    public Subscription getByCustomerEmailOrThrow(String email) {
        return findByCustomerEmail(email)
                .orElseThrow(() -> new SubscriptionNotFoundException(
                        "Subscription not found for email: " + email,
                        email
                ));
    }
}
