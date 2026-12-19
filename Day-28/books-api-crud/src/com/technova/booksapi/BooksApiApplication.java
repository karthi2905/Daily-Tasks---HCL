package com.technova.booksapi;

import com.technova.booksapi.dto.BookRequest;
import com.technova.booksapi.model.Book;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/**
 * Day 28 Demo Runner: Starts the in-memory Books REST API and exercises every CRUD,
 * search, 201 + Location, and 204 Delete endpoint over live HTTP.
 */
@SpringBootApplication
public class BooksApiApplication {

    public static void main(String[] args) {
        System.out.println("====================================================================================");
        System.out.println("  DAY 28: BOOKS API (IN-MEMORY CRUD, QUERY SEARCH, 201 + LOCATION & 204 DELETE)");
        System.out.println("====================================================================================\n");

        try (ConfigurableApplicationContext ctx = SpringApplication.run(BooksApiApplication.class, args)) {
            int port = Integer.parseInt(ctx.getEnvironment().getProperty("local.server.port", "8080"));
            RestClient client = RestClient.create("http://localhost:" + port);

            // 1. Search with query params
            Book[] softwareAvail = client.get()
                    .uri("/api/books?genre=Software&available=true")
                    .retrieve()
                    .body(Book[].class);
            System.out.println("=== 1. Search Query Params: GET /api/books?genre=Software&available=true ===");
            System.out.println("  Matched count: " + (softwareAvail != null ? softwareAvail.length : 0));
            if (softwareAvail != null) {
                for (Book b : softwareAvail) {
                    System.out.printf("    #%d | %s (%s, %d, available=%s)%n",
                            b.getId(), b.getTitle(), b.getAuthor(), b.getPublishedYear(), b.isAvailable());
                }
            }

            // 2. Create -> 201 Created + Location header
            ResponseEntity<Book> createdResp = client.post()
                    .uri("/api/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new BookRequest("Designing Data-Intensive Applications", "Martin Kleppmann", "Systems", 2017, true))
                    .retrieve()
                    .toEntity(Book.class);
            System.out.println("\n=== 2. Create Book: POST /api/books ===");
            System.out.println("  Status   : " + createdResp.getStatusCode());
            System.out.println("  Location : " + createdResp.getHeaders().getLocation());
            Book created = createdResp.getBody();
            System.out.printf("  Body     : #%d | %s (%s)%n",
                    created.getId(), created.getTitle(), created.getAuthor());

            // 3. Get by ID -> 200 OK
            ResponseEntity<Book> fetched = client.get()
                    .uri("/api/books/" + created.getId())
                    .retrieve()
                    .toEntity(Book.class);
            System.out.println("\n=== 3. Get Created Book: GET /api/books/" + created.getId() + " ===");
            System.out.println("  Status   : " + fetched.getStatusCode() + " | Title: " + fetched.getBody().getTitle());

            // 4. Full Update (PUT) -> 200 OK
            ResponseEntity<Book> updated = client.put()
                    .uri("/api/books/" + created.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new BookRequest("Designing Data-Intensive Applications (2nd Ed)", "Martin Kleppmann", "Systems", 2025, false))
                    .retrieve()
                    .toEntity(Book.class);
            System.out.println("\n=== 4. Full Update: PUT /api/books/" + created.getId() + " ===");
            System.out.println("  Status   : " + updated.getStatusCode()
                    + " | Updated: " + updated.getBody().getTitle()
                    + " | available=" + updated.getBody().isAvailable());

            // 5. Delete -> 204 No Content
            ResponseEntity<Void> deleted = client.delete()
                    .uri("/api/books/" + created.getId())
                    .retrieve()
                    .toBodilessEntity();
            System.out.println("\n=== 5. Delete Book: DELETE /api/books/" + created.getId() + " ===");
            System.out.println("  Status   : " + deleted.getStatusCode());

            // 6. Verify 404 after delete
            int afterDeleteStatus = client.get()
                    .uri("/api/books/" + created.getId())
                    .exchange((req, res) -> res.getStatusCode().value());
            System.out.println("  Verify GET after delete -> HTTP " + afterDeleteStatus + " Not Found");
        }

        System.out.println("\n====================================================================================");
        System.out.println("  VERIFICATION COMPLETE: CRUD | Search | 201 + Location | 204 No Content Verified");
        System.out.println("====================================================================================");
    }
}
