package com.technova.booksmysql;

import com.technova.booksmysql.dto.BookCreateRequest;
import com.technova.booksmysql.dto.BookResponse;
import com.technova.booksmysql.entity.Book;
import com.technova.booksmysql.repository.BookRepository;
import com.technova.booksmysql.service.BookService;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.List;

/**
 * Day 32 Demo Runner: Boots the Books API with Flyway migrations and JPA/MySQL repository,
 * verifies schema history, executes derived & @Query lookups, and prints formatted results.
 */
@SpringBootApplication
public class BooksMysqlApplication {

    public static void main(String[] args) throws Exception {
        System.out.println("====================================================================================");
        System.out.println("  DAY 32: BOOKS API CONNECTED TO MYSQL (JPA ENTITY, REPO, QUERIES & FLYWAY)");
        System.out.println("====================================================================================\n");

        try (ConfigurableApplicationContext ctx = SpringApplication.run(BooksMysqlApplication.class, args)) {
            DataSource ds = ctx.getBean(DataSource.class);
            Flyway flyway = ctx.getBean(Flyway.class);
            BookRepository repo = ctx.getBean(BookRepository.class);
            BookService service = ctx.getBean(BookService.class);

            try (Connection conn = ds.getConnection()) {
                System.out.println("=== 1. Database & Flyway Migration Verification ===");
                System.out.println("  JDBC Product : " + conn.getMetaData().getDatabaseProductName()
                        + " " + conn.getMetaData().getDatabaseProductVersion());
                System.out.println("  JDBC URL     : " + conn.getMetaData().getURL());
            }

            for (MigrationInfo info : flyway.info().applied()) {
                System.out.printf("  Flyway %-4s  : %-28s [%s]%n",
                        "V" + info.getVersion(), info.getDescription(), info.getState());
            }

            System.out.println("\n=== 2. Seeded Catalog & Derived Queries ===");
            System.out.println("  Total books in DB (repo.count)              : " + repo.count());
            System.out.println("  Available count (@Query native)             : " + repo.countAvailableBooksNative());

            List<Book> byAuthor = repo.findByAuthorContainingIgnoreCase("bloch");
            System.out.println("  Derived findByAuthorContainingIgnoreCase(\"bloch\"):");
            byAuthor.forEach(b -> System.out.printf("    -> #%d | %s | %s (%d)%n",
                    b.getId(), b.getTitle(), b.getAuthor(), b.getPublishedYear()));

            List<Book> byGenre = repo.findByGenreIgnoreCaseAndAvailable("software", true);
            System.out.println("  Derived findByGenreIgnoreCaseAndAvailable(\"software\", true): "
                    + byGenre.size() + " match(es)");

            System.out.println("\n=== 3. Custom @Query Methods & Persistence Check ===");
            List<Book> recent = repo.findAvailablePublishedSince(2016);
            System.out.println("  @Query findAvailablePublishedSince(2016):");
            recent.forEach(b -> System.out.printf("    -> #%d | %s | %d | available=%s%n",
                    b.getId(), b.getTitle(), b.getPublishedYear(), b.getAvailable()));

            BookResponse inserted = service.create(new BookCreateRequest(
                    "978-0-321-35668-0",
                    "Effective C++",
                    "Scott Meyers",
                    "Systems",
                    2005,
                    true
            ));
            System.out.println("  Persisted via BookService.create -> #" + inserted.id()
                    + " (" + inserted.title() + ", author=" + inserted.author() + ")");

            List<Book> keywordMatches = repo.searchByKeyword("effective");
            System.out.println("  @Query searchByKeyword(\"effective\") returned " + keywordMatches.size() + " row(s):");
            keywordMatches.forEach(b -> System.out.printf("    -> #%d | %s | %s%n",
                    b.getId(), b.getTitle(), b.getAuthor()));
        }
    }
}
