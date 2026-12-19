package com.technova.actuatorlab.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Externalises 3 library platform settings bound from application-{profile}.yml.
 */
@ConfigurationProperties(prefix = "library.platform")
public class LibraryPlatformProperties {

    private String appName;
    private int maxBooksPerLoan;
    private boolean auditEnabled;

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public int getMaxBooksPerLoan() {
        return maxBooksPerLoan;
    }

    public void setMaxBooksPerLoan(int maxBooksPerLoan) {
        this.maxBooksPerLoan = maxBooksPerLoan;
    }

    public boolean isAuditEnabled() {
        return auditEnabled;
    }

    public void setAuditEnabled(boolean auditEnabled) {
        this.auditEnabled = auditEnabled;
    }
}
