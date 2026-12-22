package com.technova.booksswagger;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Day 31 Demo Runner: Boots the Swagger-enabled Books API, verifies /swagger-ui.html,
 * exports pretty-printed openapi.json from /v3/api-docs, and prints an OpenAPI summary.
 */
@SpringBootApplication
public class BooksSwaggerApplication {

    public static void main(String[] args) throws Exception {
        System.out.println("====================================================================================");
        System.out.println("  DAY 31: BOOKS API WITH SWAGGER UI, DESCRIPTIONS, EXAMPLES & OPENAPI.JSON EXPORT");
        System.out.println("====================================================================================\n");

        try (ConfigurableApplicationContext ctx = SpringApplication.run(BooksSwaggerApplication.class, args)) {
            int port = Integer.parseInt(ctx.getEnvironment().getProperty("local.server.port", "8080"));
            RestClient client = RestClient.create("http://localhost:" + port);

            ResponseEntity<String> swaggerUi = client.get()
                    .uri("/swagger-ui/index.html")
                    .retrieve()
                    .toEntity(String.class);
            System.out.println("=== 1. Swagger UI Endpoint Check ===");
            System.out.println("  GET /swagger-ui/index.html -> " + swaggerUi.getStatusCode()
                    + " (HTML length=" + Objects.requireNonNull(swaggerUi.getBody()).length() + " chars)");

            String rawSpec = client.get()
                    .uri("/v3/api-docs")
                    .retrieve()
                    .body(String.class);

            ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
            JsonNode tree = mapper.readTree(rawSpec);
            String prettySpec = mapper.writeValueAsString(tree);

            Path outPath = Path.of("openapi.json");
            if (!Files.exists(Path.of("pom.xml")) && Files.exists(Path.of("Day-31/books-api-swagger-openapi/pom.xml"))) {
                outPath = Path.of("Day-31/books-api-swagger-openapi/openapi.json");
            }
            Files.writeString(outPath, prettySpec + System.lineSeparator(), StandardCharsets.UTF_8);

            List<String> paths = new ArrayList<>();
            tree.path("paths").fieldNames().forEachRemaining(paths::add);
            List<String> schemas = new ArrayList<>();
            tree.path("components").path("schemas").fieldNames().forEachRemaining(schemas::add);

            System.out.println("\n=== 2. OpenAPI 3 Specification Export (/v3/api-docs -> openapi.json) ===");
            System.out.println("  OpenAPI Version : " + tree.path("openapi").asText());
            System.out.println("  Title & Version : " + tree.path("info").path("title").asText()
                    + " v" + tree.path("info").path("version").asText());
            System.out.println("  Paths           : " + paths);
            System.out.println("  Schemas         : " + schemas);
            System.out.println("  Exported File   : " + outPath.toAbsolutePath().normalize()
                    + " (" + Files.size(outPath) + " bytes)");
        }
    }
}
