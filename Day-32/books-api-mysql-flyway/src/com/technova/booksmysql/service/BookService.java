package com.technova.booksmysql.service;

import com.technova.booksmysql.dto.BookCreateRequest;
import com.technova.booksmysql.dto.BookPatchRequest;
import com.technova.booksmysql.dto.BookResponse;
import com.technova.booksmysql.entity.Book;
import com.technova.booksmysql.exception.BookNotFoundException;
import com.technova.booksmysql.exception.DuplicateIsbnException;
import com.technova.booksmysql.repository.BookRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Transactional service layer delegating persistence and queries to BookRepository.
 */
@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<BookResponse> listBooks(String genre, Boolean available) {
        List<Book> books;
        if (genre != null && !genre.isBlank() && available != null) {
            books = repository.findByGenreIgnoreCaseAndAvailable(genre.trim(), available);
        } else if (genre != null && !genre.isBlank()) {
            books = repository.findByGenreIgnoreCase(genre.trim());
        } else {
            books = repository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        }
        return books.stream().map(BookResponse::from).toList();
    }

    public BookResponse getById(Long id) {
        return BookResponse.from(findEntity(id));
    }

    public List<BookResponse> findByAuthor(String author) {
        return repository.findByAuthorContainingIgnoreCase(author == null ? "" : author.trim())
                .stream()
                .map(BookResponse::from)
                .toList();
    }

    public List<BookResponse> findAvailablePublishedSince(int minYear) {
        return repository.findAvailablePublishedSince(minYear)
                .stream()
                .map(BookResponse::from)
                .toList();
    }

    public List<BookResponse> searchByKeyword(String keyword) {
        return repository.searchByKeyword(keyword == null ? "" : keyword.trim())
                .stream()
                .map(BookResponse::from)
                .toList();
    }

    @Transactional
    public BookResponse create(BookCreateRequest req) {
        String normalizedIsbn = req.isbn().trim();
        if (repository.existsByIsbn(normalizedIsbn)) {
            throw new DuplicateIsbnException(normalizedIsbn);
        }
        Book book = new Book(
                normalizedIsbn,
                req.title().trim(),
                req.author().trim(),
                req.genre().trim(),
                req.publishedYear(),
                req.available() != null ? req.available() : Boolean.TRUE
        );
        return BookResponse.from(repository.save(book));
    }

    @Transactional
    public BookResponse replace(Long id, BookCreateRequest req) {
        Book existing = findEntity(id);
        String normalizedIsbn = req.isbn().trim();
        if (!existing.getIsbn().equalsIgnoreCase(normalizedIsbn) && repository.existsByIsbn(normalizedIsbn)) {
            throw new DuplicateIsbnException(normalizedIsbn);
        }
        existing.setIsbn(normalizedIsbn);
        existing.setTitle(req.title().trim());
        existing.setAuthor(req.author().trim());
        existing.setGenre(req.genre().trim());
        existing.setPublishedYear(req.publishedYear());
        existing.setAvailable(req.available() != null ? req.available() : Boolean.TRUE);
        return BookResponse.from(repository.save(existing));
    }

    @Transactional
    public BookResponse patch(Long id, BookPatchRequest req) {
        Book existing = findEntity(id);
        if (req.isbn() != null && !req.isbn().isBlank()) {
            String normalizedIsbn = req.isbn().trim();
            if (!existing.getIsbn().equalsIgnoreCase(normalizedIsbn) && repository.existsByIsbn(normalizedIsbn)) {
                throw new DuplicateIsbnException(normalizedIsbn);
            }
            existing.setIsbn(normalizedIsbn);
        }
        if (req.title() != null) {
            existing.setTitle(req.title().trim());
        }
        if (req.author() != null) {
            existing.setAuthor(req.author().trim());
        }
        if (req.genre() != null) {
            existing.setGenre(req.genre().trim());
        }
        if (req.publishedYear() != null) {
            existing.setPublishedYear(req.publishedYear());
        }
        if (req.available() != null) {
            existing.setAvailable(req.available());
        }
        return BookResponse.from(repository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        Book existing = findEntity(id);
        repository.delete(existing);
    }

    private Book findEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }
}
