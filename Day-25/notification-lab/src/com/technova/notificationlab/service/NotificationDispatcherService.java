package com.technova.notificationlab.service;

import com.technova.notificationlab.lifecycle.LifecycleAuditLog;
import com.technova.notificationlab.sender.NotificationSender;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Demonstrates constructor injection selecting both the @Primary bean (Email)
 * and an explicit @Qualifier("smsSender") bean (SMS), alongside full lifecycle callbacks.
 */
@Service("notificationDispatcher")
public class NotificationDispatcherService
        implements BeanNameAware, InitializingBean, DisposableBean {

    private final NotificationSender primarySender;
    private final NotificationSender smsSender;
    private final LifecycleAuditLog auditLog;
    private String beanName = "notificationDispatcher";

    public NotificationDispatcherService(
            NotificationSender primarySender,
            @Qualifier("smsSender") NotificationSender smsSender,
            LifecycleAuditLog auditLog) {
        this.primarySender = primarySender;
        this.smsSender = smsSender;
        this.auditLog = auditLog;
        this.auditLog.record(beanName, "1. Constructor",
                "Injected primary=" + primarySender.channel() + ", qualified=" + smsSender.channel());
    }

    @Override
    public void setBeanName(String name) {
        this.beanName = name;
        auditLog.record(beanName, "2. BeanNameAware", "setBeanName('" + name + "')");
    }

    @PostConstruct
    public void onPostConstruct() {
        auditLog.record(beanName, "3. @PostConstruct", "Dispatcher routes verified");
    }

    @Override
    public void afterPropertiesSet() {
        auditLog.record(beanName, "4. InitializingBean", "afterPropertiesSet() ready");
    }

    public String sendViaPrimary(String recipient, String message) {
        return primarySender.send(recipient, message);
    }

    public String sendViaSmsQualifier(String recipient, String message) {
        return smsSender.send(recipient, message);
    }

    public NotificationSender getPrimarySender() {
        return primarySender;
    }

    public NotificationSender getSmsSender() {
        return smsSender;
    }

    @PreDestroy
    public void onPreDestroy() {
        auditLog.record(beanName, "5. @PreDestroy", "Stopping notification dispatcher");
    }

    @Override
    public void destroy() {
        auditLog.record(beanName, "6. DisposableBean", "Dispatcher shutdown complete");
    }
}
