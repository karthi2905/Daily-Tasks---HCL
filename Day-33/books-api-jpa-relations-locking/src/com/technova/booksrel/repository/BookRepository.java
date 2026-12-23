package com.technova.booksrel.repository;

import com.technova.booksrel.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository demonstrating paginated/sorted listing, N+1 vs JOIN FETCH,
 * and bidirectional Author <-> Book traversal.
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByAuthorNameContainingIgnoreCase(String authorName);

    // Baseline query (WITHOUT fetch join) used to reproduce N+1 lazy author loading
    @Query("SELECT b FROM Book b ORDER BY b.id ASC")
    List<Book> findAllWithoutAuthorFetch();

    // Fetch-join fix for listing all books + authors in a single SQL query
    @Query("SELECT b FROM Book b JOIN FETCH b.author ORDER BY b.id ASC")
    List<Book> findAllWithAuthorFetchJoin();

    // Paginated & sorted listing with JOIN FETCH on @ManyToOne + explicit countQuery
    @Query(
            value = "SELECT b FROM Book b JOIN FETCH b.author",
            countQuery = "SELECT COUNT(b) FROM Book b"
    )
    Page<Book> findAllPagedWithAuthor(Pageable pageable);

    @Query("SELECT b FROM Book b JOIN FETCH b.author WHERE b.id = :id")
    Optional<Book> findByIdWithAuthor(@Param("id") Long id);
}
