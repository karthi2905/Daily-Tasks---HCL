# Day 25 — Notification Lab (Constructor DI, `@Primary`, `@Qualifier`, Lifecycle & Scopes)

## 1. Objective
Build a Spring Boot IoC lab demonstrating:
1. **`NotificationSender` Interface & Implementations**: `EmailNotificationSender` (`@Component("emailSender")`, `@Primary`) and `SmsNotificationSender` (`@Component("smsSender")`).
2. **Constructor Injection (`@Primary` & `@Qualifier`)**: `NotificationDispatcherService` injects the default `NotificationSender` (resolved via `@Primary` to Email) alongside `@Qualifier("smsSender")` (resolved explicitly to SMS).
3. **Complete Bean Lifecycle Logging**: Captures and verifies `Constructor` $\to$ `BeanNameAware` $\to$ `BeanPostProcessor.beforeInit` $\to$ `@PostConstruct` $\to$ `InitializingBean.afterPropertiesSet` $\to$ `BeanPostProcessor.afterInit` $\to$ `@PreDestroy` $\to$ `DisposableBean.destroy` in `LifecycleAuditLog`.
4. **Singleton vs. Prototype Scope (`System.identityHashCode`)**: Compares `SingletonAuditTracker` (same instance & identical `System.identityHashCode` across lookups) against `@Scope("prototype")` `PrototypeDispatchTicket` (new instance, incrementing sequence, and distinct `System.identityHashCode` per lookup, with no container `@PreDestroy` callback).

---

## 2. Directory Structure

```text
Day-25/notification-lab/
├── pom.xml                                                        # Spring Boot 3.3.5 + Java 17 + JUnit 5
├── run.bat                                                        # Console runner / Maven test runner
├── README.md                                                      # Day 25 documentation & observed results
├── sample-output.png                                              # Terminal execution screenshot
├── .gitignore                                                     # Ignores target/ and out/
├── resources/
│   └── application.properties                                     # Clean console output (banner off)
├── src/com/technova/notificationlab/
│   ├── NotificationLabApplication.java                            # Main runner printing DI, scopes & lifecycle
│   ├── sender/
│   │   ├── NotificationSender.java                                # Channel abstraction
│   │   ├── EmailNotificationSender.java                           # @Primary Email implementation + lifecycle
│   │   └── SmsNotificationSender.java                             # @Qualifier("smsSender") SMS implementation
│   ├── service/
│   │   └── NotificationDispatcherService.java                     # Constructor DI (@Primary + @Qualifier)
│   ├── lifecycle/
│   │   ├── LifecycleAuditLog.java                                 # Ordered thread-safe lifecycle log
│   │   └── LifecycleLoggingPostProcessor.java                     # BeanPostProcessor pre/post-init hook
│   └── scope/
│       ├── SingletonAuditTracker.java                             # @Scope("singleton") identity tracker
│       └── PrototypeDispatchTicket.java                           # @Scope("prototype") identity tracker
└── test/com/technova/notificationlab/
    └── NotificationLabTest.java                                   # 3 JUnit 5 tests verifying DI, scopes & lifecycle
```

---

## 3. Running & Testing

```powershell
# Run all 3 JUnit 5 verification tests
mvn test

# Run the console demonstration
mvn -q compile exec:java
```

Or via batch script:
```cmd
run.bat
run.bat --test
```
