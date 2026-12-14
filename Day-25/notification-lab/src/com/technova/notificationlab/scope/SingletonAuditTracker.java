package com.technova.notificationlab.scope;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Default singleton-scoped bean used to verify that every context lookup
 * returns the exact same object reference and System.identityHashCode.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class SingletonAuditTracker {

    private static final AtomicInteger CREATED_COUNT = new AtomicInteger(0);
    private final int instanceNumber;

    public SingletonAuditTracker() {
        this.instanceNumber = CREATED_COUNT.incrementAndGet();
    }

    public int getInstanceNumber() {
        return instanceNumber;
    }

    public int identityHashCode() {
        return System.identityHashCode(this);
    }

    public String identityHex() {
        return "0x" + Integer.toHexString(identityHashCode());
    }
}
