package com.technova.booksvalidation.controller;

import com.technova.booksvalidation.dto.BookCreateRequest;
import com.technova.booksvalidation.dto.BookPatchRequest;
import com.technova.booksvalidation.model.Book;
import com.technova.booksvalidation.repository.InMemoryValidatedBookRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Validated Books REST controller triggering GlobalExceptionHandler ProblemDetail responses.
 */
@RestController
@RequestMapping("/api/books")
public class BookValidationController {

    private final InMemoryValidatedBookRepository repository;

    public BookValidationController(InMemoryValidatedBookRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Book> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Book getById(@PathVariable Long id) {
        return repository.findById(id);
    }

    @PostMapping
    public ResponseEntity<Book> create(@Valid @RequestBody BookCreateRequest request) {
        Book created = repository.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{id}")
    public Book patch(@PathVariable Long id, @Valid @RequestBody BookPatchRequest request) {
        return repository.patch(id, request);
    }
}
