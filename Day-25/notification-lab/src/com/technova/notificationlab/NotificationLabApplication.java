package com.technova.notificationlab;

import com.technova.notificationlab.lifecycle.LifecycleAuditLog;
import com.technova.notificationlab.scope.PrototypeDispatchTicket;
import com.technova.notificationlab.scope.SingletonAuditTracker;
import com.technova.notificationlab.sender.NotificationSender;
import com.technova.notificationlab.service.NotificationDispatcherService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Day 25 Notification Lab entrypoint demonstrating:
 * 1. NotificationSender interface with Email (@Primary) and SMS (@Qualifier) via constructor injection
 * 2. Singleton vs Prototype scopes verified via System.identityHashCode
 * 3. Full Spring bean lifecycle log (Constructor -> Aware -> BPP -> @PostConstruct -> InitializingBean -> @PreDestroy -> DisposableBean)
 */
@SpringBootApplication
public class NotificationLabApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(NotificationLabApplication.class, args);
        LifecycleAuditLog auditLog = context.getBean(LifecycleAuditLog.class);

        System.out.println("====================================================================================");
        System.out.println("  DAY 25: SPRING NOTIFICATION LAB (@Primary, @Qualifier, Lifecycle & Scopes)");
        System.out.println("====================================================================================\n");

        // 1. Constructor Injection: @Primary vs @Qualifier
        NotificationDispatcherService dispatcher = context.getBean(NotificationDispatcherService.class);
        NotificationSender defaultFromContext = context.getBean(NotificationSender.class);

        System.out.println("=== 1. Constructor Injection (@Primary vs @Qualifier) ===");
        System.out.println("  Default bean (NotificationSender.class) -> "
                + defaultFromContext.getClass().getSimpleName() + " (channel=" + defaultFromContext.channel() + ")");
        System.out.println("  Constructor @Primary   -> "
                + dispatcher.sendViaPrimary("aarav@technova.in", "Order #1001 confirmed"));
        System.out.println("  Constructor @Qualifier -> "
                + dispatcher.sendViaSmsQualifier("+91-9876543210", "OTP: 482910"));

        // 2. Singleton vs Prototype Scopes with System.identityHashCode
        System.out.println("\n=== 2. Bean Scopes: Singleton vs Prototype (System.identityHashCode) ===");
        SingletonAuditTracker s1 = context.getBean(SingletonAuditTracker.class);
        SingletonAuditTracker s2 = context.getBean(SingletonAuditTracker.class);
        SingletonAuditTracker s3 = context.getBean(SingletonAuditTracker.class);
        System.out.printf("  Singleton #1 -> instance=%d | identityHashCode=%d (%s)%n",
                s1.getInstanceNumber(), s1.identityHashCode(), s1.identityHex());
        System.out.printf("  Singleton #2 -> instance=%d | identityHashCode=%d (%s)%n",
                s2.getInstanceNumber(), s2.identityHashCode(), s2.identityHex());
        System.out.printf("  Singleton #3 -> instance=%d | identityHashCode=%d (%s)%n",
                s3.getInstanceNumber(), s3.identityHashCode(), s3.identityHex());
        System.out.println("  Same singleton reference (s1 == s2 && s2 == s3)? -> " + (s1 == s2 && s2 == s3));

        PrototypeDispatchTicket p1 = context.getBean(PrototypeDispatchTicket.class);
        PrototypeDispatchTicket p2 = context.getBean(PrototypeDispatchTicket.class);
        PrototypeDispatchTicket p3 = context.getBean(PrototypeDispatchTicket.class);
        System.out.printf("  Prototype #1 -> instance=%d | identityHashCode=%d (%s)%n",
                p1.getInstanceNumber(), p1.identityHashCode(), p1.identityHex());
        System.out.printf("  Prototype #2 -> instance=%d | identityHashCode=%d (%s)%n",
                p2.getInstanceNumber(), p2.identityHashCode(), p2.identityHex());
        System.out.printf("  Prototype #3 -> instance=%d | identityHashCode=%d (%s)%n",
                p3.getInstanceNumber(), p3.identityHashCode(), p3.identityHex());
        System.out.println("  Distinct prototype instances (p1 != p2 && p2 != p3 && p1 != p3)? -> "
                + (p1 != p2 && p2 != p3 && p1 != p3));

        // 3. Close context to trigger @PreDestroy & DisposableBean.destroy()
        context.close();

        System.out.println("\n=== 3. Complete Spring Bean Lifecycle Log (Startup -> Shutdown) ===");
        for (String event : auditLog.getEvents()) {
            System.out.println("  " + event);
        }

        System.out.println("\n====================================================================================");
        System.out.println("  VERIFICATION COMPLETE: DI (@Primary/@Qualifier), Lifecycle & Scopes Verified");
        System.out.println("====================================================================================");
    }
}
