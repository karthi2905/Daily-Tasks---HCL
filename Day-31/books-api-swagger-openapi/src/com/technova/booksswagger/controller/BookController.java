package com.technova.booksswagger.controller;

import com.technova.booksswagger.dto.ApiErrorProblem;
import com.technova.booksswagger.dto.BookCreateRequest;
import com.technova.booksswagger.dto.BookPatchRequest;
import com.technova.booksswagger.model.Book;
import com.technova.booksswagger.repository.InMemoryBookRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Books REST controller documented with OpenAPI 3 descriptions, examples, and error responses.
 */
@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "CRUD, filtering, and ISBN-validated operations on the Books catalog")
public class BookController {

    private static final String EXAMPLE_400 = """
            {
              "type": "https://api.technova.com/errors/validation",
              "title": "Validation Failed",
              "status": 400,
              "detail": "Request validation failed for 2 field(s)",
              "instance": "/api/books",
              "timestamp": "2026-12-22T09:00:00Z",
              "errors": [
                {
                  "field": "isbn",
                  "rejectedValue": "978-0-13-468599-9",
                  "message": "Invalid ISBN: must be a valid ISBN-10 or ISBN-13 check digit"
                }
              ]
            }
            """;

    private static final String EXAMPLE_404 = """
            {
              "type": "https://api.technova.com/errors/not-found",
              "title": "Book Not Found",
              "status": 404,
              "detail": "Book with id 999 was not found",
              "instance": "/api/books/999",
              "timestamp": "2026-12-22T09:00:00Z"
            }
            """;

    private static final String EXAMPLE_409 = """
            {
              "type": "https://api.technova.com/errors/duplicate-isbn",
              "title": "Duplicate ISBN",
              "status": 409,
              "detail": "A book with ISBN 978-0-13-468599-1 already exists",
              "instance": "/api/books",
              "timestamp": "2026-12-22T09:00:00Z"
            }
            """;

    private final InMemoryBookRepository repository;

    public BookController(InMemoryBookRepository repository) {
        this.repository = repository;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "List or filter books",
            description = "Returns all books in the catalog, optionally filtered by genre and availability."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Matching books returned",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = Book.class))
                    )
            )
    })
    public List<Book> listBooks(
            @Parameter(description = "Optional genre filter (case-insensitive)", example = "Software")
            @RequestParam(required = false) String genre,
            @Parameter(description = "Optional availability filter", example = "true")
            @RequestParam(required = false) Boolean available
    ) {
        return repository.search(genre, available);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Get book by ID",
            description = "Fetches a single book resource by its unique numeric ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Book found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Book.class),
                            examples = @ExampleObject(
                                    name = "EffectiveJava",
                                    value = "{\"id\":1,\"isbn\":\"978-0-13-468599-1\",\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"genre\":\"Software\",\"publishedYear\":2018,\"available\":true}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book ID not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorProblem.class),
                            examples = @ExampleObject(name = "BookNotFound", value = EXAMPLE_404)
                    )
            )
    })
    public Book getBookById(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id
    ) {
        return repository.findById(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Create a new book",
            description = "Validates DTO fields and ISBN checksum, persists the book in memory, and returns 201 Created with a Location header."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Book created successfully",
                    headers = @Header(
                            name = "Location",
                            description = "URI of the newly created book",
                            schema = @Schema(type = "string", example = "http://localhost:8080/api/books/3")
                    ),
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Book.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation failed for one or more fields",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorProblem.class),
                            examples = @ExampleObject(name = "ValidationError", value = EXAMPLE_400)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Book with the same ISBN already exists",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorProblem.class),
                            examples = @ExampleObject(name = "DuplicateIsbn", value = EXAMPLE_409)
                    )
            )
    })
    public ResponseEntity<Book> createBook(@Valid @RequestBody BookCreateRequest request) {
        Book created = repository.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Replace an existing book",
            description = "Fully replaces all fields of an existing book after validating the DTO and ISBN uniqueness."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Book updated",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Book.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorProblem.class),
                            examples = @ExampleObject(name = "ValidationError", value = EXAMPLE_400)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book ID not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorProblem.class),
                            examples = @ExampleObject(name = "BookNotFound", value = EXAMPLE_404)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Duplicate ISBN conflict",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorProblem.class),
                            examples = @ExampleObject(name = "DuplicateIsbn", value = EXAMPLE_409)
                    )
            )
    })
    public Book replaceBook(
            @Parameter(description = "Book ID to replace", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody BookCreateRequest request
    ) {
        return repository.replace(id, request);
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Partially update a book",
            description = "Updates only non-null fields provided in BookPatchRequest while leaving other properties unchanged."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Book patched",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Book.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorProblem.class),
                            examples = @ExampleObject(name = "ValidationError", value = EXAMPLE_400)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book ID not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorProblem.class),
                            examples = @ExampleObject(name = "BookNotFound", value = EXAMPLE_404)
                    )
            )
    })
    public Book patchBook(
            @Parameter(description = "Book ID to patch", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody BookPatchRequest request
    ) {
        return repository.patch(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a book",
            description = "Removes a book from the catalog by ID and returns 204 No Content."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Book ID not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorProblem.class),
                            examples = @ExampleObject(name = "BookNotFound", value = EXAMPLE_404)
                    )
            )
    })
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "Book ID to delete", example = "2")
            @PathVariable Long id
    ) {
        repository.delete(id);
        return ResponseEntity.noContent().build();
    }
}
