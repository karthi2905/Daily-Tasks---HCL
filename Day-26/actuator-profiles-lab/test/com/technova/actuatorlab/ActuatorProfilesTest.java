package com.technova.actuatorlab;

import com.technova.actuatorlab.config.LibraryPlatformProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies dev vs prod @ConfigurationProperties binding, Web + Actuator endpoints,
 * and the --debug auto-configuration ConditionEvaluationReport.
 */
class ActuatorProfilesTest {

    @Test
    @DisplayName("DEV profile binds dev settings, exposes /api/config and Actuator endpoints, and records --debug report")
    void devProfileAndActuatorEndpoints() {
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ActuatorProfilesApplication.class)
                .properties("spring.profiles.active=dev", "debug=true", "logging.level.root=WARN")
                .run()) {

            LibraryPlatformProperties props = ctx.getBean(LibraryPlatformProperties.class);
            assertEquals("TechNova Library [DEV Sandbox]", props.getAppName());
            assertEquals(10, props.getMaxBooksPerLoan());
            assertFalse(props.isAuditEnabled());

            int port = Integer.parseInt(ctx.getEnvironment().getProperty("local.server.port"));
            RestClient client = RestClient.create("http://localhost:" + port);

            @SuppressWarnings("unchecked")
            Map<String, Object> config = client.get().uri("/api/config").retrieve().body(Map.class);
            assertNotNull(config);
            assertEquals("TechNova Library [DEV Sandbox]", config.get("appName"));
            assertEquals(10, config.get("maxBooksPerLoan"));
            assertEquals(false, config.get("auditEnabled"));

            String health = client.get().uri("/actuator/health").retrieve().body(String.class);
            assertNotNull(health);
            assertTrue(health.contains("\"status\":\"UP\""));

            String conditions = client.get().uri("/actuator/conditions").retrieve().body(String.class);
            assertNotNull(conditions);
            assertTrue(conditions.contains("positiveMatches"));

            ConditionEvaluationReport report = ConditionEvaluationReport.get(ctx.getBeanFactory());
            assertFalse(report.getConditionAndOutcomesBySource().isEmpty());
        }
    }

    @Test
    @DisplayName("PROD profile switches all 3 @ConfigurationProperties settings")
    void prodProfileSwitchesValues() {
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ActuatorProfilesApplication.class)
                .properties("spring.profiles.active=prod", "logging.level.root=WARN")
                .run()) {

            LibraryPlatformProperties props = ctx.getBean(LibraryPlatformProperties.class);
            assertEquals("TechNova Library [PROD Enterprise]", props.getAppName());
            assertEquals(5, props.getMaxBooksPerLoan());
            assertTrue(props.isAuditEnabled());
        }
    }
}
