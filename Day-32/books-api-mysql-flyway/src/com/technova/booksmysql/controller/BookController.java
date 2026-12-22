package com.technova.booksmysql.controller;

import com.technova.booksmysql.dto.BookCreateRequest;
import com.technova.booksmysql.dto.BookPatchRequest;
import com.technova.booksmysql.dto.BookResponse;
import com.technova.booksmysql.service.BookService;
import jakarta.validation.Valid;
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
 * REST endpoints exposing MySQL/JPA-backed CRUD, derived queries, and @Query searches.
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public List<BookResponse> listBooks(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Boolean available
    ) {
        return service.listBooks(genre, available);
    }

    @GetMapping("/{id}")
    public BookResponse getBookById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/search/author")
    public List<BookResponse> searchByAuthor(@RequestParam("q") String author) {
        return service.findByAuthor(author);
    }

    @GetMapping("/search/recent-available")
    public List<BookResponse> searchRecentAvailable(@RequestParam(defaultValue = "2015") int minYear) {
        return service.findAvailablePublishedSince(minYear);
    }

    @GetMapping("/search/keyword")
    public List<BookResponse> searchByKeyword(@RequestParam("q") String keyword) {
        return service.searchByKeyword(keyword);
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookCreateRequest request) {
        BookResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public BookResponse replaceBook(@PathVariable Long id, @Valid @RequestBody BookCreateRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public BookResponse patchBook(@PathVariable Long id, @Valid @RequestBody BookPatchRequest request) {
        return service.patch(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
