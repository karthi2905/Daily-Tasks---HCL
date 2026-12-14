package com.technova.notificationlab.lifecycle;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Role;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe audit trail capturing Spring bean lifecycle phases in execution order.
 */
@Component
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class LifecycleAuditLog {

    private final CopyOnWriteArrayList<String> events = new CopyOnWriteArrayList<>();

    public void record(String beanName, String phase, String detail) {
        String entry = String.format("[%-29s] %-26s -> %s", beanName, phase, detail);
        events.add(entry);
    }

    public List<String> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public List<String> getEventsForBean(String beanNamePrefix) {
        return events.stream()
                .filter(e -> e.contains("[" + beanNamePrefix))
                .toList();
    }
}
