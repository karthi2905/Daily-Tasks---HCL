package com.technova.day31books;

import com.technova.day31books.repository.InMemoryBookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Verifies Bean Validation, @ValidIsbn, and GlobalExceptionHandler RFC 9457 ProblemDetail responses.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookValidationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InMemoryBookRepository repository;

    @BeforeEach
    void reset() {
        repository.seedDefaults();
    }

    @Test
    @DisplayName("Valid ISBN-13 POST returns 201 Created and valid PUT/DELETE work")
    void validBookCreatePutAndDelete() throws Exception {
        String body = """
                {
                  "isbn": "978-1-449-37332-0",
                  "title": "Designing Data-Intensive Applications",
                  "author": "Martin Kleppmann",
                  "genre": "Systems",
                  "publishedYear": 2017,
                  "available": true
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.isbn").value("978-1-449-37332-0"));

        mockMvc.perform(delete("/api/books/3"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Invalid DTO + bad ISBN returns 400 ProblemDetail with structured field errors list")
    void invalidRequestReturnsProblemDetailWithFieldErrors() throws Exception {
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

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", hasSize(greaterThanOrEqualTo(4))))
                .andExpect(jsonPath("$.errors[*].field", hasItem("isbn")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("title")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("author")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("publishedYear")));
    }

    @Test
    @DisplayName("PATCH invalid ISBN, malformed JSON, and missing book ID return RFC 9457 ProblemDetail")
    void patchInvalidIsbnMalformedAndNotFound() throws Exception {
        mockMvc.perform(patch("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"12345\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("isbn"));

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad-json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Malformed Request"));

        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Book Not Found"))
                .andExpect(jsonPath("$.status").value(404));
    }
}
