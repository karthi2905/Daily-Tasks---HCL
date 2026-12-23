package com.technova.booksrel.controller;

import com.technova.booksrel.dto.AuthorWithBooksResponse;
import com.technova.booksrel.dto.BookCreateRequest;
import com.technova.booksrel.dto.BookResponse;
import com.technova.booksrel.dto.BorrowRequest;
import com.technova.booksrel.dto.BorrowResponse;
import com.technova.booksrel.dto.NPlusOneReport;
import com.technova.booksrel.dto.PagedBooksResponse;
import com.technova.booksrel.dto.StockUpdateRequest;
import com.technova.booksrel.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
 * REST endpoints for Author <-> Book navigation, paginated/sorted listing, N+1 diagnostics,
 * transactional borrow, and @Version optimistic locking updates.
 */
@RestController
@RequestMapping("/api")
public class LibraryController {

    private final LibraryService service;

    public LibraryController(LibraryService service) {
        this.service = service;
    }

    @GetMapping("/books")
    public PagedBooksResponse listBooksPaged(
            @PageableDefault(size = 3, sort = "title", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return service.listBooksPaged(pageable);
    }

    @GetMapping("/books/{id}")
    public BookResponse getBook(@PathVariable Long id) {
        return service.getBook(id);
    }

    @GetMapping("/authors")
    public List<AuthorWithBooksResponse> listAuthorsWithBooks() {
        return service.listAuthorsWithBooks();
    }

    @GetMapping("/authors/{id}/books")
    public AuthorWithBooksResponse getAuthorWithBooks(@PathVariable Long id) {
        return service.getAuthorWithBooks(id);
    }

    @PostMapping("/authors/{id}/books")
    public ResponseEntity<BookResponse> createBookForAuthor(
            @PathVariable Long id,
            @Valid @RequestBody BookCreateRequest request
    ) {
        BookResponse created = service.addBookToAuthor(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/books/{bookId}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/books/{id}/borrow")
    public BorrowResponse borrowBook(
            @PathVariable Long id,
            @Valid @RequestBody BorrowRequest request
    ) {
        return service.borrowBook(id, request);
    }

    @PutMapping("/books/{id}/stock")
    public BookResponse updateStock(
            @PathVariable Long id,
            @Valid @RequestBody StockUpdateRequest request
    ) {
        return service.updateCopiesWithVersion(id, request);
    }

    @GetMapping("/books/diagnostics/n-plus-one")
    public NPlusOneReport compareNPlusOneVsFetchJoin() {
        return service.measureNPlusOneVsFetchJoin();
    }
}
