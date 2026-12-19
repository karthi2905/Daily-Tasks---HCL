package com.technova.actuatorlab.controller;

import com.technova.actuatorlab.config.LibraryPlatformProperties;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Exposes bound @ConfigurationProperties and active profiles over HTTP.
 */
@RestController
@RequestMapping("/api/config")
public class PlatformConfigController {

    private final LibraryPlatformProperties properties;
    private final Environment environment;

    public PlatformConfigController(LibraryPlatformProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
    }

    @GetMapping
    public Map<String, Object> getConfig() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("activeProfiles", environment.getActiveProfiles());
        payload.put("appName", properties.getAppName());
        payload.put("maxBooksPerLoan", properties.getMaxBooksPerLoan());
        payload.put("auditEnabled", properties.isAuditEnabled());
        return payload;
    }
}
