package com.technova.day31books.controller;

import com.technova.day31books.dto.BookCreateRequest;
import com.technova.day31books.dto.BookPatchRequest;
import com.technova.day31books.model.Book;
import com.technova.day31books.repository.InMemoryBookRepository;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Validated Books REST controller integrating Bean Validation and ProblemDetail responses.
 */
@RestController
@RequestMapping("/api/books")
public class BookValidationController {

    private final InMemoryBookRepository repository;

    public BookValidationController(InMemoryBookRepository repository) {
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

    @PutMapping("/{id}")
    public Book replace(@PathVariable Long id, @Valid @RequestBody BookCreateRequest request) {
        return repository.replace(id, request);
    }

    @PatchMapping("/{id}")
    public Book patch(@PathVariable Long id, @Valid @RequestBody BookPatchRequest request) {
        return repository.patch(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(id);
        return ResponseEntity.noContent().build();
    }
}
