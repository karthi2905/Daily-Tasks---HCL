package com.technova.subscription.service;

import com.technova.subscription.model.Subscription;
import com.technova.subscription.model.SubscriptionStatus;
import com.technova.subscription.model.SubscriptionSummary;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Pure java.time calculation service for subscription expiry, remaining days,
 * grace periods, lifecycle status, and IST/UTC timezone conversions.
 */
public class SubscriptionCalculator {

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    public static final ZoneId UTC_ZONE = ZoneOffset.UTC;
    public static final long EXPIRING_SOON_THRESHOLD_DAYS = 7L;

    public ZonedDateTime computeExpiryDate(Subscription subscription) {
        Objects.requireNonNull(subscription, "Subscription must not be null");
        return subscription.getStartDateTimeIst()
                .plusMonths(subscription.getPlan().getDurationMonths());
    }

    public ZonedDateTime computeGraceEndDate(Subscription subscription) {
        return computeExpiryDate(subscription)
                .plusDays(subscription.getGracePeriodDays());
    }

    public long computeDaysRemaining(Subscription subscription, ZonedDateTime asOf) {
        Objects.requireNonNull(asOf, "Reference timestamp must not be null");
        ZonedDateTime asOfIst = toIst(asOf);
        ZonedDateTime expiryIst = computeExpiryDate(subscription);
        return ChronoUnit.DAYS.between(asOfIst.toLocalDate(), expiryIst.toLocalDate());
    }

    public Duration computeExactDurationRemaining(Subscription subscription, ZonedDateTime asOf) {
        Objects.requireNonNull(asOf, "Reference timestamp must not be null");
        return Duration.between(toIst(asOf), computeExpiryDate(subscription));
    }

    public long computeGraceDaysRemaining(Subscription subscription, ZonedDateTime asOf) {
        Objects.requireNonNull(asOf, "Reference timestamp must not be null");
        ZonedDateTime asOfIst = toIst(asOf);
        ZonedDateTime expiryIst = computeExpiryDate(subscription);
        ZonedDateTime graceEndIst = computeGraceEndDate(subscription);

        if (!asOfIst.isAfter(expiryIst)) {
            return subscription.getGracePeriodDays();
        }
        if (asOfIst.isAfter(graceEndIst)) {
            return 0L;
        }
        return Math.max(0L, ChronoUnit.DAYS.between(asOfIst.toLocalDate(), graceEndIst.toLocalDate()));
    }

    public SubscriptionStatus resolveStatus(Subscription subscription, ZonedDateTime asOf) {
        Objects.requireNonNull(asOf, "Reference timestamp must not be null");
        ZonedDateTime asOfIst = toIst(asOf);
        ZonedDateTime expiryIst = computeExpiryDate(subscription);
        ZonedDateTime graceEndIst = computeGraceEndDate(subscription);

        if (asOfIst.isAfter(graceEndIst)) {
            return SubscriptionStatus.EXPIRED;
        }
        if (asOfIst.isAfter(expiryIst)) {
            return SubscriptionStatus.IN_GRACE_PERIOD;
        }
        long daysRemaining = computeDaysRemaining(subscription, asOfIst);
        if (daysRemaining <= EXPIRING_SOON_THRESHOLD_DAYS) {
            return SubscriptionStatus.EXPIRING_SOON;
        }
        return SubscriptionStatus.ACTIVE;
    }

    public ZonedDateTime toUtc(ZonedDateTime dateTime) {
        Objects.requireNonNull(dateTime, "Timestamp must not be null");
        return dateTime.withZoneSameInstant(UTC_ZONE);
    }

    public ZonedDateTime toIst(ZonedDateTime dateTime) {
        Objects.requireNonNull(dateTime, "Timestamp must not be null");
        return dateTime.withZoneSameInstant(IST_ZONE);
    }

    public SubscriptionSummary summarize(Subscription subscription, ZonedDateTime asOf) {
        Objects.requireNonNull(subscription, "Subscription must not be null");
        Objects.requireNonNull(asOf, "Reference timestamp must not be null");

        ZonedDateTime startIst = subscription.getStartDateTimeIst();
        ZonedDateTime expiryIst = computeExpiryDate(subscription);
        ZonedDateTime graceEndIst = computeGraceEndDate(subscription);

        return new SubscriptionSummary(
                subscription.getSubscriptionId(),
                subscription.getCustomerName(),
                subscription.getPlan(),
                startIst,
                toUtc(startIst),
                expiryIst,
                toUtc(expiryIst),
                graceEndIst,
                toUtc(graceEndIst),
                computeDaysRemaining(subscription, asOf),
                computeGraceDaysRemaining(subscription, asOf),
                resolveStatus(subscription, asOf)
        );
    }
}
