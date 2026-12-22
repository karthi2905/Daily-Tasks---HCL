CREATE TABLE IF NOT EXISTS books (
    id BIGINT NOT NULL AUTO_INCREMENT,
    isbn VARCHAR(20) NOT NULL,
    title VARCHAR(160) NOT NULL,
    author VARCHAR(120) NOT NULL,
    genre VARCHAR(60) NOT NULL,
    published_year INT NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_books_isbn UNIQUE (isbn)
);

CREATE INDEX idx_books_author ON books (author);
CREATE INDEX idx_books_genre_available ON books (genre, available);
