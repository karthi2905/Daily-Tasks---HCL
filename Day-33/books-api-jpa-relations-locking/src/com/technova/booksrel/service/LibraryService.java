package com.technova.booksrel.service;

import com.technova.booksrel.dto.AuthorWithBooksResponse;
import com.technova.booksrel.dto.BookCreateRequest;
import com.technova.booksrel.dto.BookResponse;
import com.technova.booksrel.dto.BorrowRequest;
import com.technova.booksrel.dto.BorrowResponse;
import com.technova.booksrel.dto.NPlusOneReport;
import com.technova.booksrel.dto.PagedBooksResponse;
import com.technova.booksrel.dto.StockUpdateRequest;
import com.technova.booksrel.entity.Author;
import com.technova.booksrel.entity.Book;
import com.technova.booksrel.entity.BorrowRecord;
import com.technova.booksrel.exception.BorrowProcessingException;
import com.technova.booksrel.exception.OutOfCopiesException;
import com.technova.booksrel.exception.ResourceNotFoundException;
import com.technova.booksrel.repository.AuthorRepository;
import com.technova.booksrel.repository.BookRepository;
import com.technova.booksrel.repository.BorrowRecordRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/**
 * Coordinates Author <-> Book associations, paginated/sorted listings,
 * N+1 fetch-join diagnostics, transactional borrow with rollback, and @Version locking.
 */
@Service
public class LibraryService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final EntityManager entityManager;
    private final EntityManagerFactory entityManagerFactory;
    private final TransactionTemplate requiresNewTx;

    public LibraryService(
            AuthorRepository authorRepository,
            BookRepository bookRepository,
            BorrowRecordRepository borrowRecordRepository,
            EntityManager entityManager,
            EntityManagerFactory entityManagerFactory,
            PlatformTransactionManager transactionManager
    ) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.entityManager = entityManager;
        this.entityManagerFactory = entityManagerFactory;
        this.requiresNewTx = new TransactionTemplate(transactionManager);
        this.requiresNewTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Transactional(readOnly = true)
    public PagedBooksResponse listBooksPaged(Pageable pageable) {
        Page<BookResponse> page = bookRepository.findAllPagedWithAuthor(pageable).map(BookResponse::from);
        return PagedBooksResponse.from(page);
    }

    @Transactional(readOnly = true)
    public BookResponse getBook(Long id) {
        Book book = bookRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book #" + id + " not found"));
        return BookResponse.from(book);
    }

    @Transactional(readOnly = true)
    public List<AuthorWithBooksResponse> listAuthorsWithBooks() {
        return authorRepository.findAllWithBooksFetchJoin().stream()
                .map(AuthorWithBooksResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AuthorWithBooksResponse getAuthorWithBooks(Long authorId) {
        Author author = authorRepository.findByIdWithBooksFetchJoin(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author #" + authorId + " not found"));
        return AuthorWithBooksResponse.from(author);
    }

    @Transactional
    public BookResponse addBookToAuthor(Long authorId, BookCreateRequest req) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author #" + authorId + " not found"));
        Book book = new Book(
                req.isbn().trim(),
                req.title().trim(),
                req.genre().trim(),
                req.publishedYear(),
                req.availableCopies(),
                author
        );
        author.addBook(book);
        Book saved = bookRepository.saveAndFlush(book);
        return BookResponse.from(saved);
    }

    /**
     * Transactional borrow: decrements stock AND inserts BorrowRecord atomically.
     * Throws BorrowProcessingException after DB writes when simulateFailure=true so Spring rolls back both changes.
     */
    @Transactional
    public BorrowResponse borrowBook(Long bookId, BorrowRequest request) {
        Book book = bookRepository.findByIdWithAuthor(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book #" + bookId + " not found"));

        if (book.getAvailableCopies() <= 0) {
            throw new OutOfCopiesException(bookId, book.getTitle());
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        Book updatedBook = bookRepository.saveAndFlush(book);

        BorrowRecord record = borrowRecordRepository.saveAndFlush(
                new BorrowRecord(updatedBook, request.borrowerName().trim())
        );

        if (request.simulateFailure()) {
            throw new BorrowProcessingException(
                    "Simulated downstream notification/audit failure after DB write — transaction rolled back"
            );
        }

        return new BorrowResponse(
                record.getId(),
                updatedBook.getId(),
                updatedBook.getTitle(),
                record.getBorrowerName(),
                updatedBook.getAvailableCopies(),
                updatedBook.getVersion(),
                record.getBorrowedAt()
        );
    }

    /**
     * Updates availableCopies using caller-supplied @Version so stale concurrent updates fail with
     * ObjectOptimisticLockingFailureException.
     */
    @Transactional
    public BookResponse updateCopiesWithVersion(Long bookId, StockUpdateRequest request) {
        Book current = bookRepository.findByIdWithAuthor(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book #" + bookId + " not found"));
        entityManager.detach(current);
        current.setAvailableCopies(request.availableCopies());
        current.setVersion(request.version());
        Book merged = bookRepository.saveAndFlush(current);
        return BookResponse.from(merged);
    }

    /**
     * Compares Hibernate SQL statement counts between naive lazy loading (N+1) and JOIN FETCH.
     */
    public NPlusOneReport measureNPlusOneVsFetchJoin() {
        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.setStatisticsEnabled(true);

        stats.clear();
        Integer countWithoutJoin = requiresNewTx.execute(status -> {
            List<Book> books = bookRepository.findAllWithoutAuthorFetch();
            books.forEach(b -> b.getAuthor().getName());
            return books.size();
        });
        long nPlusOneQueries = stats.getPrepareStatementCount();

        stats.clear();
        Integer countWithFetchJoin = requiresNewTx.execute(status -> {
            List<Book> books = bookRepository.findAllWithAuthorFetchJoin();
            books.forEach(b -> b.getAuthor().getName());
            return books.size();
        });
        long fetchJoinQueries = stats.getPrepareStatementCount();

        int bookCount = countWithFetchJoin != null ? countWithFetchJoin : (countWithoutJoin != null ? countWithoutJoin : 0);
        return new NPlusOneReport(
                bookCount,
                nPlusOneQueries,
                fetchJoinQueries,
                Math.max(0L, nPlusOneQueries - fetchJoinQueries)
        );
    }

    /**
     * Loads a detached Book snapshot inside an isolated read transaction for @Version conflict simulation.
     */
    public Book loadDetachedBook(Long bookId) {
        return requiresNewTx.execute(status -> {
            Book b = bookRepository.findByIdWithAuthor(bookId)
                    .orElseThrow(() -> new ResourceNotFoundException("Book #" + bookId + " not found"));
            entityManager.detach(b);
            return b;
        });
    }

    /**
     * Merges a detached Book entity inside a fresh transaction so Hibernate checks @Version.
     */
    public Book saveDetachedInNewTx(Book detachedBook) {
        return requiresNewTx.execute(status -> bookRepository.saveAndFlush(detachedBook));
    }
}
