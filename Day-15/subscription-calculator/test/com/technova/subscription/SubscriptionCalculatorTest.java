package com.technova.subscription;

import com.technova.subscription.exception.SubscriptionNotFoundException;
import com.technova.subscription.model.Subscription;
import com.technova.subscription.model.SubscriptionPlan;
import com.technova.subscription.model.SubscriptionStatus;
import com.technova.subscription.model.SubscriptionSummary;
import com.technova.subscription.service.LegacyNullLookupService;
import com.technova.subscription.service.SubscriptionCalculator;
import com.technova.subscription.service.SubscriptionLookupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubscriptionCalculatorTest {

    private SubscriptionCalculator calculator;
    private ZonedDateTime referenceIst;
    private List<Subscription> subscriptions;
    private SubscriptionLookupService lookupService;

    @BeforeEach
    void setUp() {
        calculator = new SubscriptionCalculator();
        referenceIst = ZonedDateTime.of(2026, 3, 15, 10, 30, 0, 0, SubscriptionCalculator.IST_ZONE);

        subscriptions = List.of(
                new Subscription("SUB-101", "Aarav Sharma", "aarav@technova.io",
                        SubscriptionPlan.ANNUAL,
                        ZonedDateTime.of(2025, 6, 1, 9, 0, 0, 0, SubscriptionCalculator.IST_ZONE), true),
                new Subscription("SUB-102", "Bhavya Nair", "bhavya@technova.io",
                        SubscriptionPlan.MONTHLY,
                        ZonedDateTime.of(2026, 2, 20, 2, 15, 0, 0, SubscriptionCalculator.IST_ZONE), true),
                new Subscription("SUB-103", "Chirag Patel", "chirag@technova.io",
                        SubscriptionPlan.QUARTERLY,
                        ZonedDateTime.of(2025, 12, 12, 14, 0, 0, 0, SubscriptionCalculator.IST_ZONE), false),
                new Subscription("SUB-104", "Divya Iyer", "divya@technova.io",
                        SubscriptionPlan.MONTHLY,
                        ZonedDateTime.of(2026, 1, 31, 18, 45, 0, 0, SubscriptionCalculator.IST_ZONE), false),
                new Subscription("SUB-105", "Eshan Verma", "eshan@technova.io",
                        SubscriptionPlan.MONTHLY,
                        ZonedDateTime.of(2026, 1, 10, 11, 0, 0, 0, SubscriptionCalculator.IST_ZONE), false)
        );
        lookupService = new SubscriptionLookupService(subscriptions, calculator);
    }

    @Test
    void computesExpiryWithMonthEndClamping() {
        Subscription jan31Monthly = subscriptions.get(3); // 2026-01-31 + 1 month
        ZonedDateTime expiryIst = calculator.computeExpiryDate(jan31Monthly);

        assertEquals(2026, expiryIst.getYear());
        assertEquals(2, expiryIst.getMonthValue());
        assertEquals(28, expiryIst.getDayOfMonth());
        assertEquals(SubscriptionCalculator.IST_ZONE, expiryIst.getZone());
    }

    @Test
    void computesDaysRemainingAndGracePeriodAcrossStatuses() {
        SubscriptionSummary active = calculator.summarize(subscriptions.get(0), referenceIst);
        assertEquals(SubscriptionStatus.ACTIVE, active.status());
        assertEquals(78L, active.daysRemaining());
        assertEquals(14L, active.graceDaysRemaining());

        SubscriptionSummary expiringSoon = calculator.summarize(subscriptions.get(1), referenceIst);
        assertEquals(SubscriptionStatus.EXPIRING_SOON, expiringSoon.status());
        assertEquals(5L, expiringSoon.daysRemaining());
        assertEquals(5L, expiringSoon.graceDaysRemaining());

        SubscriptionSummary inGrace = calculator.summarize(subscriptions.get(2), referenceIst);
        assertEquals(SubscriptionStatus.IN_GRACE_PERIOD, inGrace.status());
        assertEquals(-3L, inGrace.daysRemaining());
        assertEquals(4L, inGrace.graceDaysRemaining());

        SubscriptionSummary expired = calculator.summarize(subscriptions.get(4), referenceIst);
        assertEquals(SubscriptionStatus.EXPIRED, expired.status());
        assertTrue(expired.daysRemaining() < 0);
        assertEquals(0L, expired.graceDaysRemaining());
    }

    @Test
    void convertsIstAndUtcPreservingInstantAcrossMidnightRollover() {
        ZonedDateTime istEarlyMorning = ZonedDateTime.of(2026, 2, 20, 2, 15, 0, 0, SubscriptionCalculator.IST_ZONE);
        ZonedDateTime utc = calculator.toUtc(istEarlyMorning);

        // 02:15 IST is 20:45 UTC on the previous calendar day
        assertEquals(19, utc.getDayOfMonth());
        assertEquals(20, utc.getHour());
        assertEquals(45, utc.getMinute());
        assertEquals(SubscriptionCalculator.UTC_ZONE, utc.getZone());
        assertEquals(istEarlyMorning.toInstant(), utc.toInstant());
        assertEquals(istEarlyMorning, calculator.toIst(utc));
    }

    @Test
    void computesExactDurationRemaining() {
        Duration remaining = calculator.computeExactDurationRemaining(subscriptions.get(1), referenceIst);
        // From 2026-03-15 10:30 IST to 2026-03-20 02:15 IST = 4 days, 15 hours, 45 minutes
        assertEquals(Duration.ofDays(4).plusHours(15).plusMinutes(45), remaining);
    }

    @Test
    void refactoredLookupReturnsOptionalEmptyInsteadOfNull() {
        LegacyNullLookupService legacy = new LegacyNullLookupService(subscriptions);
        assertNull(legacy.findById("SUB-999"));

        assertEquals(Optional.empty(), lookupService.findById("SUB-999"));
        assertEquals(Optional.empty(), lookupService.findById("   "));
        assertEquals(Optional.empty(), lookupService.findById(null));
        assertEquals(Optional.empty(), lookupService.findByCustomerEmail("nobody@technova.io"));
    }

    @Test
    void refactoredLookupFindsByIdAndEmailCaseInsensitively() {
        Optional<Subscription> byId = lookupService.findById(" sub-102 ");
        Optional<Subscription> byEmail = lookupService.findByCustomerEmail("BHAVYA@TECHNOVA.IO");

        assertTrue(byId.isPresent());
        assertTrue(byEmail.isPresent());
        assertEquals("Bhavya Nair", byId.get().getCustomerName());
        assertEquals("SUB-102", byEmail.get().getSubscriptionId());
    }

    @Test
    void findUsableSummaryFiltersOutExpiredSubscriptions() {
        assertTrue(lookupService.findUsableSummaryById("SUB-102", referenceIst).isPresent());
        assertTrue(lookupService.findUsableSummaryById("SUB-103", referenceIst).isPresent());
        assertEquals(Optional.empty(), lookupService.findUsableSummaryById("SUB-105", referenceIst));
    }

    @Test
    void getByIdAndEmailOrThrowRaiseCustomSubscriptionNotFoundException() {
        SubscriptionNotFoundException idEx = assertThrows(
                SubscriptionNotFoundException.class,
                () -> lookupService.getByIdOrThrow("SUB-404")
        );
        assertEquals("SUB-404", idEx.getLookupKey());
        assertTrue(idEx.getMessage().contains("SUB-404"));

        SubscriptionNotFoundException emailEx = assertThrows(
                SubscriptionNotFoundException.class,
                () -> lookupService.getByCustomerEmailOrThrow("missing@technova.io")
        );
        assertEquals("missing@technova.io", emailEx.getLookupKey());
    }
}
