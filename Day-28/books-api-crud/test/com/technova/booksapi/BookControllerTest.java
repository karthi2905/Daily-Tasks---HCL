package com.technova.booksapi;

import com.technova.booksapi.repository.InMemoryBookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Verifies CRUD, search query params, 201 + Location header, and 204 Delete via MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InMemoryBookRepository repository;

    @BeforeEach
    void resetStore() {
        repository.seedDefaults();
    }

    @Test
    @DisplayName("GET /api/books supports query-param filtering by genre, author, title, and availability")
    void searchBooksWithQueryParams() throws Exception {
        mockMvc.perform(get("/api/books")
                        .param("genre", "Software")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Effective Java"))
                .andExpect(jsonPath("$[1].title").value("Clean Code"));

        mockMvc.perform(get("/api/books").param("author", "clear"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Atomic Habits"));
    }

    @Test
    @DisplayName("POST returns 201 + Location, PUT updates resource, DELETE returns 204 and subsequent GET returns 404")
    void fullCrudLifecycle() throws Exception {
        String createBody = """
                {
                  "title": "Refactoring",
                  "author": "Martin Fowler",
                  "genre": "Software",
                  "publishedYear": 2018,
                  "available": true
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/books/6")))
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.title").value("Refactoring"));

        String updateBody = """
                {
                  "title": "Refactoring (2nd Ed)",
                  "author": "Martin Fowler",
                  "genre": "Software",
                  "publishedYear": 2019,
                  "available": false
                }
                """;

        mockMvc.perform(put("/api/books/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Refactoring (2nd Ed)"))
                .andExpect(jsonPath("$.available").value(false));

        mockMvc.perform(delete("/api/books/6"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/books/6"))
                .andExpect(status().isNotFound());
    }
}
