package com.technova.notificationlab.lifecycle;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

/**
 * Intercepts bean initialization callbacks for Notification Lab beans
 * to illustrate BeanPostProcessor before/after initialization hooks.
 */
@Component
public class LifecycleLoggingPostProcessor implements BeanPostProcessor {

    private final LifecycleAuditLog auditLog;

    public LifecycleLoggingPostProcessor(LifecycleAuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (isTrackedLabBean(bean)) {
            auditLog.record(beanName, "BPP.beforeInit",
                    "BeanPostProcessor pre-init (" + bean.getClass().getSimpleName() + ")");
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (isTrackedLabBean(bean)) {
            auditLog.record(beanName, "BPP.afterInit",
                    "BeanPostProcessor post-init (" + bean.getClass().getSimpleName() + ")");
        }
        return bean;
    }

    private static boolean isTrackedLabBean(Object bean) {
        String pkg = bean.getClass().getPackageName();
        return pkg.startsWith("com.technova.notificationlab.sender")
                || pkg.startsWith("com.technova.notificationlab.service");
    }
}
