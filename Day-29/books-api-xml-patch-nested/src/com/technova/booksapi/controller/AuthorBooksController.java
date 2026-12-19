package com.technova.booksapi.controller;

import com.technova.booksapi.dto.CreateBookRequest;
import com.technova.booksapi.model.Book;
import com.technova.booksapi.repository.LibraryStore;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Nested author-to-books resource endpoints: GET/POST /authors/{id}/books.
 */
@RestController
@RequestMapping({"/authors", "/api/authors"})
public class AuthorBooksController {

    private final LibraryStore store;

    public AuthorBooksController(LibraryStore store) {
        this.store = store;
    }

    @GetMapping(value = "/{id}/books", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<Book>> getAuthorBooks(@PathVariable Long id) {
        if (store.findAuthorById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(store.findBooksByAuthor(id));
    }

    @PostMapping(value = "/{id}/books", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<Book> createAuthorBook(@PathVariable Long id, @RequestBody CreateBookRequest request) {
        return store.createBookForAuthor(id, request.title(), request.genre(), request.publishedYear(), request.available())
                .map(created -> {
                    URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                            .path("/books/{bookId}")
                            .buildAndExpand(created.getId())
                            .toUri();
                    return ResponseEntity.created(location).body(created);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
