package com.technova.booksapi;

import com.technova.booksapi.repository.LibraryStore;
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
 * Verifies JSON & XML Accept negotiation, PATCH partial updates, and nested /authors/{id}/books.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BooksExtendedApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LibraryStore store;

    @BeforeEach
    void reset() {
        store.seedDefaults();
    }

    @Test
    @DisplayName("Accept header switches response cleanly between JSON and XML")
    void contentNegotiationJsonAndXml() throws Exception {
        mockMvc.perform(get("/books/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Effective Java"));

        mockMvc.perform(get("/books/1").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/book/title").string("Effective Java"))
                .andExpect(xpath("/book/author").string("Joshua Bloch"));
    }

    @Test
    @DisplayName("PATCH /books/{id} updates only non-null fields and preserves remaining properties")
    void patchPartialUpdate() throws Exception {
        mockMvc.perform(patch("/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{\"available\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.author").value("Joshua Bloch"))
                .andExpect(jsonPath("$.publishedYear").value(2018))
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    @DisplayName("Nested /authors/{id}/books lists author books, creates new book with 201 + Location, and 404s on missing author")
    void nestedAuthorBooks() throws Exception {
        mockMvc.perform(get("/authors/1/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].authorId").value(1));

        mockMvc.perform(post("/authors/1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_XML)
                        .content("{\"title\":\"Java Concurrency Notes\",\"genre\":\"Software\",\"publishedYear\":2024,\"available\":true}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/books/5")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/book/authorId").string("1"))
                .andExpect(xpath("/book/author").string("Joshua Bloch"));

        mockMvc.perform(get("/authors/999/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
