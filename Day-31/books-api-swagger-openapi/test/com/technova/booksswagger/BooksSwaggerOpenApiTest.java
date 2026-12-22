package com.technova.booksswagger;

import com.technova.booksswagger.repository.InMemoryBookRepository;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Verifies Swagger UI availability, OpenAPI 3.0 schema validity via OpenAPIV3Parser,
 * documented examples & error responses, and Books API CRUD endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BooksSwaggerOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InMemoryBookRepository repository;

    @BeforeEach
    void reset() {
        repository.seedDefaults();
    }

    @Test
    @DisplayName("Swagger UI renders and /v3/api-docs validates cleanly with OpenAPIV3Parser")
    void swaggerUiAndOpenApiSpecAreValid() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Swagger UI")));

        String specJson = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("TechNova Books Catalog API"))
                .andExpect(jsonPath("$.paths['/api/books'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/books'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/books'].post.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/api/books/{id}'].get.responses['404']").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ParseOptions options = new ParseOptions();
        options.setResolve(true);
        SwaggerParseResult parsed = new OpenAPIV3Parser().readContents(specJson, null, options);
        assertNotNull(parsed.getOpenAPI());
        assertTrue(parsed.getMessages().isEmpty(),
                () -> "OpenAPI validation warnings/errors: " + parsed.getMessages());
    }

    @Test
    @DisplayName("CRUD + ProblemDetail 400/404/409 responses match Swagger documentation")
    void documentedResponsesMatchRuntime() throws Exception {
        String createBody = """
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
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/books/3")));

        // Duplicate ISBN -> 409 ProblemDetail
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Duplicate ISBN"));

        // Invalid ISBN -> 400 ProblemDetail
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"bad\",\"title\":\"Book\",\"author\":\"Author\",\"genre\":\"Tech\",\"publishedYear\":2020,\"available\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("isbn"));

        // Missing ID -> 404 ProblemDetail
        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Book Not Found"));
    }
}
