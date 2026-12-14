package com.technova.notificationlab.sender;

import com.technova.notificationlab.lifecycle.LifecycleAuditLog;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Primary NotificationSender implementation delivering notifications over Email.
 */
@Component("emailSender")
@Primary
public class EmailNotificationSender
        implements NotificationSender, BeanNameAware, InitializingBean, DisposableBean {

    private final LifecycleAuditLog auditLog;
    private String beanName = "emailSender";

    public EmailNotificationSender(LifecycleAuditLog auditLog) {
        this.auditLog = auditLog;
        this.auditLog.record(beanName, "1. Constructor",
                "EmailNotificationSender instantiated (@Primary)");
    }

    @Override
    public void setBeanName(String name) {
        this.beanName = name;
        auditLog.record(beanName, "2. BeanNameAware", "setBeanName('" + name + "')");
    }

    @PostConstruct
    public void onPostConstruct() {
        auditLog.record(beanName, "3. @PostConstruct", "SMTP channel config validated");
    }

    @Override
    public void afterPropertiesSet() {
        auditLog.record(beanName, "4. InitializingBean", "afterPropertiesSet() completed");
    }

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public String send(String recipient, String message) {
        return String.format("[EMAIL -> %s] %s", recipient, message);
    }

    @PreDestroy
    public void onPreDestroy() {
        auditLog.record(beanName, "5. @PreDestroy", "Flushing pending email queue");
    }

    @Override
    public void destroy() {
        auditLog.record(beanName, "6. DisposableBean", "SMTP transport closed");
    }
}
