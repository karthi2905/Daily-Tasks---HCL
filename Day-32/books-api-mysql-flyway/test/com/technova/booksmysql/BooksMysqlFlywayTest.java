package com.technova.booksmysql;

import com.technova.booksmysql.entity.Book;
import com.technova.booksmysql.repository.BookRepository;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Properties;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests verifying Flyway V1/V2 schema migrations, JPA Entity <-> DB validation,
 * derived queries (including findByAuthorContainingIgnoreCase), custom @Query methods,
 * REST CRUD persistence, and MySQL profile/driver readiness.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BooksMysqlFlywayTest {

    @Autowired
    private Flyway flyway;

    @Autowired
    private BookRepository repository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Flyway V1 & V2 migrations run cleanly and MySQL driver/profile exist")
    void flywayMigrationsAndMysqlConfigPresent() throws Exception {
        MigrationInfo[] applied = flyway.info().applied();
        assertEquals(2, applied.length);
        assertEquals("1", applied[0].getVersion().getVersion());
        assertEquals(MigrationState.SUCCESS, applied[0].getState());
        assertEquals("2", applied[1].getVersion().getVersion());
        assertEquals(MigrationState.SUCCESS, applied[1].getState());
        assertEquals(5, repository.count());

        Class.forName("com.mysql.cj.jdbc.Driver");
        Properties mysqlProps = new Properties();
        mysqlProps.load(new ClassPathResource("application-mysql.properties").getInputStream());
        assertTrue(mysqlProps.getProperty("spring.datasource.url").startsWith("jdbc:mysql://"));
        assertEquals("validate", mysqlProps.getProperty("spring.jpa.hibernate.ddl-auto"));
    }

    @Test
    @DisplayName("Derived queries filter case-insensitively by author, genre, availability, and ISBN")
    void derivedQueriesWorkAsExpected() {
        List<Book> bloch = repository.findByAuthorContainingIgnoreCase("bloch");
        assertEquals(1, bloch.size());
        assertEquals("Effective Java", bloch.get(0).getTitle());

        List<Book> kleppmann = repository.findByAuthorContainingIgnoreCase("KLEPP");
        assertEquals(1, kleppmann.size());
        assertEquals("Martin Kleppmann", kleppmann.get(0).getAuthor());

        List<Book> availableSoftware = repository.findByGenreIgnoreCaseAndAvailable("SOFTWARE", true);
        assertEquals(2, availableSoftware.size());

        assertTrue(repository.existsByIsbn("978-0-13-468599-1"));
        assertTrue(repository.findByIsbn("978-1-617-29757-1").isPresent());
    }

    @Test
    @DisplayName("Custom @Query JPQL and native queries return ordered and filtered results")
    void customAtQueriesWorkAsExpected() {
        List<Book> recentAvailable = repository.findAvailablePublishedSince(2016);
        assertEquals(2, recentAvailable.size());
        assertEquals("Effective Java", recentAvailable.get(0).getTitle());
        assertEquals("Designing Data-Intensive Applications", recentAvailable.get(1).getTitle());

        List<Book> designMatches = repository.searchByKeyword("design");
        assertEquals(2, designMatches.size());

        assertEquals(4L, repository.countAvailableBooksNative());
    }

    @Test
    @DisplayName("REST API persists CRUD operations, search endpoints, and ProblemDetail errors")
    void restApiCrudAndSearchEndpoints() throws Exception {
        String createJson = """
                {
                  "isbn": "978-0-13-708107-3",
                  "title": "The Clean Coder",
                  "author": "Robert C. Martin",
                  "genre": "Software",
                  "publishedYear": 2011,
                  "available": true
                }
                """;

        String location = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/books/")))
                .andExpect(jsonPath("$.title").value("The Clean Coder"))
                .andReturn()
                .getResponse()
                .getHeader("Location");
        assertNotNull(location);

        mockMvc.perform(get("/api/books/search/author").param("q", "martin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mockMvc.perform(get("/api/books/search/recent-available").param("minYear", "2017"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/books/search/keyword").param("q", "coder"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isbn").value("978-0-13-708107-3"));

        // Duplicate ISBN -> 409 Conflict
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate ISBN"));

        // Delete created book -> 204 No Content, then 404 Not Found
        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(location))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Book Not Found"));
    }
}
