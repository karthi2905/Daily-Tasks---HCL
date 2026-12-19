package com.technova.booksapi;

import com.technova.booksapi.dto.CreateBookRequest;
import com.technova.booksapi.dto.PatchBookRequest;
import com.technova.booksapi.model.Book;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Day 29 Demo Runner: Verifies Accept: application/json vs application/xml,
 * PATCH partial updates, and nested GET/POST /authors/{id}/books.
 */
@SpringBootApplication
public class BooksXmlPatchApplication {

    public static void main(String[] args) {
        System.out.println("====================================================================================");
        System.out.println("  DAY 29: BOOKS API (JSON/XML ACCEPT NEGOTIATION, PATCH & NESTED /authors/{id}/books)");
        System.out.println("====================================================================================\n");

        try (ConfigurableApplicationContext ctx = SpringApplication.run(BooksXmlPatchApplication.class, args)) {
            int port = Integer.parseInt(ctx.getEnvironment().getProperty("local.server.port", "8080"));
            RestClient client = RestClient.builder()
                    .requestFactory(new JdkClientHttpRequestFactory())
                    .baseUrl("http://localhost:" + port)
                    .build();

            // 1. JSON vs XML content negotiation via Accept header
            ResponseEntity<String> jsonResp = client.get()
                    .uri("/books/1")
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .retrieve()
                    .toEntity(String.class);
            ResponseEntity<String> xmlResp = client.get()
                    .uri("/books/1")
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_XML_VALUE)
                    .retrieve()
                    .toEntity(String.class);

            System.out.println("=== 1. Content Negotiation via Accept Header (GET /books/1) ===");
            System.out.println("  Accept: application/json -> " + jsonResp.getHeaders().getContentType());
            System.out.println("    " + jsonResp.getBody());
            System.out.println("  Accept: application/xml  -> " + xmlResp.getHeaders().getContentType());
            System.out.println("    " + xmlResp.getBody());

            // 2. PATCH partial update (only available=false and title changed; author/year/genre preserved)
            ResponseEntity<Book> patched = client.method(org.springframework.http.HttpMethod.PATCH)
                    .uri("/books/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .body("{\"title\":\"Effective Java (Revised)\",\"available\":false}")
                    .retrieve()
                    .toEntity(Book.class);

            System.out.println("\n=== 2. Partial Update (PATCH /books/1) ===");
            System.out.println("  Status: " + patched.getStatusCode());
            Book pb = patched.getBody();
            System.out.printf("  Result: id=%d | title=%s | author=%s | genre=%s | year=%d | available=%s%n",
                    pb.getId(), pb.getTitle(), pb.getAuthor(), pb.getGenre(), pb.getPublishedYear(), pb.isAvailable());

            // 3. Nested /authors/{id}/books (GET + POST)
            String nestedGetJson = client.get()
                    .uri("/authors/1/books")
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .retrieve()
                    .body(String.class);
            ResponseEntity<String> nestedPostXml = client.post()
                    .uri("/authors/1/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_XML_VALUE)
                    .body(new CreateBookRequest(1L, "Java Concurrency Notes", "Software", 2024, true))
                    .retrieve()
                    .toEntity(String.class);

            System.out.println("\n=== 3. Nested Resource Endpoints (/authors/1/books) ===");
            System.out.println("  GET  /authors/1/books (JSON) -> " + nestedGetJson);
            System.out.println("  POST /authors/1/books (XML)  -> " + nestedPostXml.getStatusCode()
                    + " | Location=" + nestedPostXml.getHeaders().getLocation());
            System.out.println("    " + nestedPostXml.getBody());
        }

        System.out.println("\n====================================================================================");
        System.out.println("  VERIFICATION COMPLETE: JSON/XML Accept | PATCH Partial Update | Nested Author Books");
        System.out.println("====================================================================================");
    }
}
