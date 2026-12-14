package com.technova.notificationlab.scope;

import com.technova.notificationlab.lifecycle.LifecycleAuditLog;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Prototype-scoped bean used to verify that each context lookup produces
 * a brand-new instance with a distinct System.identityHashCode.
 * Note: Spring invokes @PostConstruct on each created prototype, but does NOT
 * track or invoke @PreDestroy on prototype beans at container shutdown.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrototypeDispatchTicket {

    private static final AtomicInteger CREATED_COUNT = new AtomicInteger(0);
    private final int instanceNumber;
    private final LifecycleAuditLog auditLog;

    public PrototypeDispatchTicket(LifecycleAuditLog auditLog) {
        this.auditLog = auditLog;
        this.instanceNumber = CREATED_COUNT.incrementAndGet();
    }

    @PostConstruct
    public void onInit() {
        auditLog.record("prototypeTicket#" + instanceNumber, "@PostConstruct",
                "Created new prototype instance (identity=" + identityHex() + ")");
    }

    @PreDestroy
    public void onDestroy() {
        // Spring does NOT call @PreDestroy for prototype-scoped beans.
        auditLog.record("prototypeTicket#" + instanceNumber, "@PreDestroy", "Should not be invoked by container");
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
