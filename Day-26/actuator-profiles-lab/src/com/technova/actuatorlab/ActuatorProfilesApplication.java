package com.technova.actuatorlab;

import com.technova.actuatorlab.config.LibraryPlatformProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Day 26 Lab: Spring Boot Web + Actuator + @ConfigurationProperties + dev/prod Profiles + --debug Auto-Config Report.
 */
@SpringBootApplication
@EnableConfigurationProperties(LibraryPlatformProperties.class)
public class ActuatorProfilesApplication {

    public static void main(String[] args) {
        System.out.println("====================================================================================");
        System.out.println("  DAY 26: SPRING BOOT WEB, ACTUATOR, @ConfigurationProperties & PROFILES (--debug)");
        System.out.println("====================================================================================\n");

        long matched = 0;
        long unmatched = 0;
        int exclusions = 0;
        List<String> sampleMatched = List.of();

        try (ConfigurableApplicationContext devCtx = new SpringApplicationBuilder(ActuatorProfilesApplication.class)
                .properties("spring.profiles.active=dev", "logging.level.root=WARN")
                .run()) {
            int port = Integer.parseInt(devCtx.getEnvironment().getProperty("local.server.port", "8080"));
            RestClient client = RestClient.create("http://localhost:" + port);

            String devConfig = client.get().uri("/api/config").retrieve().body(String.class);
            String health = client.get().uri("/actuator/health").retrieve().body(String.class);
            String info = client.get().uri("/actuator/info").retrieve().body(String.class);

            System.out.println("=== 1. DEV Profile (@ConfigurationProperties + Web + Actuator) ===");
            System.out.println("  GET /api/config      -> " + devConfig);
            System.out.println("  GET /actuator/health -> " + health);
            System.out.println("  GET /actuator/info   -> " + info);

            ConditionEvaluationReport report = ConditionEvaluationReport.get(devCtx.getBeanFactory());
            matched = report.getConditionAndOutcomesBySource().values().stream()
                    .filter(ConditionEvaluationReport.ConditionAndOutcomes::isFullMatch)
                    .count();
            unmatched = report.getConditionAndOutcomesBySource().size() - matched;
            exclusions = report.getExclusions().size();
            sampleMatched = report.getConditionAndOutcomesBySource().entrySet().stream()
                    .filter(e -> e.getValue().isFullMatch())
                    .map(Map.Entry::getKey)
                    .filter(k -> k.contains("WebMvcAutoConfiguration")
                            || k.contains("HealthEndpointAutoConfiguration")
                            || k.contains("JacksonAutoConfiguration")
                            || k.contains("TomcatServletWebServerFactory"))
                    .map(k -> k.substring(k.lastIndexOf('.') + 1))
                    .distinct()
                    .limit(4)
                    .toList();
        }

        try (ConfigurableApplicationContext prodCtx = new SpringApplicationBuilder(ActuatorProfilesApplication.class)
                .properties("spring.profiles.active=prod")
                .run()) {
            int port = Integer.parseInt(prodCtx.getEnvironment().getProperty("local.server.port", "8080"));
            RestClient client = RestClient.create("http://localhost:" + port);
            String prodConfig = client.get().uri("/api/config").retrieve().body(String.class);

            System.out.println("\n=== 2. PROD Profile (@ConfigurationProperties Switch) ===");
            System.out.println("  GET /api/config      -> " + prodConfig);
        }

        System.out.println("\n=== 3. Auto-Configuration Report Summary (--debug / ConditionEvaluationReport) ===");
        System.out.printf("  Positive matches: %d | Negative matches: %d | Exclusions: %d%n",
                matched, unmatched, exclusions);
        System.out.println("  Sample matched auto-configs: " + sampleMatched);

        System.out.println("\n====================================================================================");
        System.out.println("  VERIFICATION COMPLETE: 3 Externalised Settings | dev/prod Profiles | Actuator OK");
        System.out.println("====================================================================================");
    }
}
