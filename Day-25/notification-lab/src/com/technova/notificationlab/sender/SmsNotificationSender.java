package com.technova.notificationlab.sender;

import com.technova.notificationlab.lifecycle.LifecycleAuditLog;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * Secondary NotificationSender implementation selected explicitly via @Qualifier("smsSender").
 */
@Component("smsSender")
public class SmsNotificationSender
        implements NotificationSender, BeanNameAware, InitializingBean, DisposableBean {

    private final LifecycleAuditLog auditLog;
    private String beanName = "smsSender";

    public SmsNotificationSender(LifecycleAuditLog auditLog) {
        this.auditLog = auditLog;
        this.auditLog.record(beanName, "1. Constructor",
                "SmsNotificationSender instantiated");
    }

    @Override
    public void setBeanName(String name) {
        this.beanName = name;
        auditLog.record(beanName, "2. BeanNameAware", "setBeanName('" + name + "')");
    }

    @PostConstruct
    public void onPostConstruct() {
        auditLog.record(beanName, "3. @PostConstruct", "SMS gateway client initialized");
    }

    @Override
    public void afterPropertiesSet() {
        auditLog.record(beanName, "4. InitializingBean", "afterPropertiesSet() completed");
    }

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public String send(String recipient, String message) {
        return String.format("[SMS   -> %s] %s", recipient, message);
    }

    @PreDestroy
    public void onPreDestroy() {
        auditLog.record(beanName, "5. @PreDestroy", "Releasing SMS carrier session");
    }

    @Override
    public void destroy() {
        auditLog.record(beanName, "6. DisposableBean", "SMS gateway disconnected");
    }
}
