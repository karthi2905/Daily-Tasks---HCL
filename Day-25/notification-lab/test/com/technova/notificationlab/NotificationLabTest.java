package com.technova.notificationlab;

import com.technova.notificationlab.lifecycle.LifecycleAuditLog;
import com.technova.notificationlab.scope.PrototypeDispatchTicket;
import com.technova.notificationlab.scope.SingletonAuditTracker;
import com.technova.notificationlab.sender.EmailNotificationSender;
import com.technova.notificationlab.sender.NotificationSender;
import com.technova.notificationlab.sender.SmsNotificationSender;
import com.technova.notificationlab.service.NotificationDispatcherService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies constructor injection (@Primary vs @Qualifier), complete Spring bean
 * lifecycle callbacks (including shutdown destruction), and singleton vs prototype
 * identity hash codes.
 */
class NotificationLabTest {

    @Test
    @DisplayName("@Primary selects EmailNotificationSender while @Qualifier(\"smsSender\") selects SmsNotificationSender")
    void constructorInjectionUsesPrimaryAndQualifier() {
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(NotificationLabApplication.class)
                .properties("spring.main.banner-mode=off", "logging.level.root=WARN")
                .run()) {

            NotificationSender primaryBean = ctx.getBean(NotificationSender.class);
            assertInstanceOf(EmailNotificationSender.class, primaryBean);

            NotificationDispatcherService dispatcher = ctx.getBean(NotificationDispatcherService.class);
            assertInstanceOf(EmailNotificationSender.class, dispatcher.getPrimarySender());
            assertInstanceOf(SmsNotificationSender.class, dispatcher.getSmsSender());

            assertEquals("[EMAIL -> user@hcl.com] Welcome",
                    dispatcher.sendViaPrimary("user@hcl.com", "Welcome"));
            assertEquals("[SMS   -> +91-9000011111] Alert",
                    dispatcher.sendViaSmsQualifier("+91-9000011111", "Alert"));
        }
    }

    @Test
    @DisplayName("Singleton beans share identical System.identityHashCode; Prototype beans have distinct identityHashCodes")
    void singletonVsPrototypeIdentityHashCodes() {
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(NotificationLabApplication.class)
                .properties("spring.main.banner-mode=off", "logging.level.root=WARN")
                .run()) {

            SingletonAuditTracker s1 = ctx.getBean(SingletonAuditTracker.class);
            SingletonAuditTracker s2 = ctx.getBean(SingletonAuditTracker.class);
            assertSame(s1, s2);
            assertEquals(System.identityHashCode(s1), System.identityHashCode(s2));

            PrototypeDispatchTicket p1 = ctx.getBean(PrototypeDispatchTicket.class);
            PrototypeDispatchTicket p2 = ctx.getBean(PrototypeDispatchTicket.class);
            PrototypeDispatchTicket p3 = ctx.getBean(PrototypeDispatchTicket.class);
            assertNotSame(p1, p2);
            assertNotSame(p2, p3);
            assertNotSame(p1, p3);
            assertNotEquals(System.identityHashCode(p1), System.identityHashCode(p2));
            assertNotEquals(System.identityHashCode(p2), System.identityHashCode(p3));
            assertTrue(p2.getInstanceNumber() > p1.getInstanceNumber());
        }
    }

    @Test
    @DisplayName("Bean lifecycle hooks fire in exact Spring order from Constructor to @PreDestroy / DisposableBean")
    void fullBeanLifecycleOrderIsLogged() {
        LifecycleAuditLog auditLog;
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(NotificationLabApplication.class)
                .properties("spring.main.banner-mode=off", "logging.level.root=WARN")
                .run()) {
            auditLog = ctx.getBean(LifecycleAuditLog.class);
            ctx.getBean(PrototypeDispatchTicket.class);
        }

        List<String> emailEvents = auditLog.getEventsForBean("emailSender");
        assertEquals(8, emailEvents.size(), () -> "Unexpected emailSender events: " + emailEvents);
        assertTrue(emailEvents.get(0).contains("1. Constructor"));
        assertTrue(emailEvents.get(1).contains("2. BeanNameAware"));
        assertTrue(emailEvents.get(2).contains("BPP.beforeInit"));
        assertTrue(emailEvents.get(3).contains("3. @PostConstruct"));
        assertTrue(emailEvents.get(4).contains("4. InitializingBean"));
        assertTrue(emailEvents.get(5).contains("BPP.afterInit"));
        assertTrue(emailEvents.get(6).contains("5. @PreDestroy"));
        assertTrue(emailEvents.get(7).contains("6. DisposableBean"));

        // Confirm Spring does NOT invoke @PreDestroy on prototype beans
        boolean prototypeDestroyed = auditLog.getEvents().stream()
                .anyMatch(e -> e.contains("prototypeTicket#") && e.contains("@PreDestroy"));
        assertFalse(prototypeDestroyed, "Container must not call @PreDestroy on prototype beans");
    }
}
