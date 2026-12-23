CREATE TABLE IF NOT EXISTS authors (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    country VARCHAR(80) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_authors_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS books (
    id BIGINT NOT NULL AUTO_INCREMENT,
    isbn VARCHAR(20) NOT NULL,
    title VARCHAR(160) NOT NULL,
    genre VARCHAR(60) NOT NULL,
    published_year INT NOT NULL,
    available_copies INT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    author_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_books_isbn UNIQUE (isbn),
    CONSTRAINT fk_books_author FOREIGN KEY (author_id) REFERENCES authors (id)
);

CREATE TABLE IF NOT EXISTS borrow_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    book_id BIGINT NOT NULL,
    borrower_name VARCHAR(120) NOT NULL,
    borrowed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES books (id)
);

CREATE INDEX idx_books_author_id ON books (author_id);
CREATE INDEX idx_books_genre ON books (genre);
