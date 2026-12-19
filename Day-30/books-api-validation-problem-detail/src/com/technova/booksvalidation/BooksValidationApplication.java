package com.technova.booksvalidation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.technova.booksvalidation.dto.BookCreateRequest;
import com.technova.booksvalidation.model.Book;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Day 30 Demo Runner: Exercises @Valid DTO validation, custom @ValidIsbn (ISBN-10 & ISBN-13),
 * and @RestControllerAdvice RFC 9457 ProblemDetail responses with field error lists.
 */
@SpringBootApplication
public class BooksValidationApplication {

    private static final ObjectMapper PRETTY_JSON = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private static String pretty(String rawJson) {
        try {
            Object tree = PRETTY_JSON.readValue(rawJson, Object.class);
            return PRETTY_JSON.writeValueAsString(tree).replace("\n", "\n    ");
        } catch (Exception ignored) {
            return rawJson;
        }
    }

    public static void main(String[] args) {
        System.out.println("====================================================================================");
        System.out.println("  DAY 30: BOOKS API (BEAN VALIDATION, CUSTOM @ValidIsbn & RFC 9457 ProblemDetail)");
        System.out.println("====================================================================================\n");

        try (ConfigurableApplicationContext ctx = SpringApplication.run(BooksValidationApplication.class, args)) {
            int port = Integer.parseInt(ctx.getEnvironment().getProperty("local.server.port", "8080"));
            RestClient client = RestClient.builder()
                    .requestFactory(new JdkClientHttpRequestFactory())
                    .baseUrl("http://localhost:" + port)
                    .build();

            // 1. Valid ISBN-13 create
            ResponseEntity<Book> validIsbn13 = client.post()
                    .uri("/api/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new BookCreateRequest("978-1-449-37332-0",
                            "Designing Data-Intensive Applications", "Martin Kleppmann", "Systems", 2017, true))
                    .retrieve()
                    .toEntity(Book.class);
            System.out.println("=== 1. Valid ISBN-13 Create (POST /api/books) ===");
            System.out.println("  Status: " + validIsbn13.getStatusCode()
                    + " | Location: " + validIsbn13.getHeaders().getLocation());
            System.out.println("  Saved : #" + validIsbn13.getBody().getId()
                    + " | ISBN=" + validIsbn13.getBody().getIsbn()
                    + " | Title=" + validIsbn13.getBody().getTitle());

            // 2. Valid ISBN-10 with 'X' check digit (0-201-63361-2 / 0-306-40615-2 / 0-8044-2957-X)
            ResponseEntity<Book> validIsbn10 = client.post()
                    .uri("/api/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new BookCreateRequest("0-8044-2957-X",
                            "Design Patterns Companion", "Erich Gamma", "Software", 1995, true))
                    .retrieve()
                    .toEntity(Book.class);
            System.out.println("\n=== 2. Valid ISBN-10 ('X' Check Digit) Create (POST /api/books) ===");
            System.out.println("  Status: " + validIsbn10.getStatusCode()
                    + " | ISBN=" + validIsbn10.getBody().getIsbn());

            // 3. Invalid multi-field payload -> 400 ProblemDetail with field errors list
            String invalidBody = """
                    {
                      "isbn": "978-0-13-468599-9",
                      "title": "",
                      "author": "A",
                      "genre": "Software",
                      "publishedYear": 1200,
                      "available": true
                    }
                    """;
            String validationProblem = client.post()
                    .uri("/api/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(invalidBody)
                    .exchange((req, res) -> res.getStatusCode().value() + " | "
                            + res.getHeaders().getContentType() + "\n    "
                            + pretty(new String(res.getBody().readAllBytes())));

            System.out.println("\n=== 3. Invalid DTO + Bad ISBN Checksum -> ProblemDetail (400 Bad Request) ===");
            System.out.println("  Response: " + validationProblem);

            // 4. PATCH with invalid ISBN -> 400 ProblemDetail
            String patchProblem = client.method(HttpMethod.PATCH)
                    .uri("/api/books/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"isbn\":\"12345\"}")
                    .exchange((req, res) -> res.getStatusCode().value() + "\n    "
                            + pretty(new String(res.getBody().readAllBytes())));
            System.out.println("\n=== 4. Invalid PATCH @ValidIsbn -> ProblemDetail (400 Bad Request) ===");
            System.out.println("  Response: " + patchProblem);

            // 5. Missing ID -> 404 ProblemDetail
            String notFoundProblem = client.get()
                    .uri("/api/books/999")
                    .exchange((req, res) -> res.getStatusCode().value() + "\n    "
                            + pretty(new String(res.getBody().readAllBytes())));
            System.out.println("\n=== 5. Missing Book ID -> ProblemDetail (404 Not Found) ===");
            System.out.println("  Response: " + notFoundProblem);
        }

        System.out.println("\n====================================================================================");
        System.out.println("  VERIFICATION COMPLETE: Bean Validation | @ValidIsbn | ProblemDetail Field Errors");
        System.out.println("====================================================================================");
    }
}
