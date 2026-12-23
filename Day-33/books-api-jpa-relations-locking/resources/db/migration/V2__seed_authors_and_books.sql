INSERT INTO authors (name, country) VALUES
    ('Joshua Bloch', 'United States'),
    ('Martin Kleppmann', 'United Kingdom'),
    ('Robert C. Martin', 'United States'),
    ('Craig Walls', 'United States'),
    ('Erich Gamma', 'Switzerland');

INSERT INTO books (isbn, title, genre, published_year, available_copies, version, author_id) VALUES
    ('978-0-13-468599-1', 'Effective Java', 'Software', 2018, 3, 0, (SELECT id FROM authors WHERE name = 'Joshua Bloch')),
    ('978-0-321-33678-1', 'Java Puzzlers', 'Software', 2005, 2, 0, (SELECT id FROM authors WHERE name = 'Joshua Bloch')),
    ('978-1-449-37332-0', 'Designing Data-Intensive Applications', 'Systems', 2017, 2, 0, (SELECT id FROM authors WHERE name = 'Martin Kleppmann')),
    ('978-0-13-235088-4', 'Clean Code', 'Software', 2008, 1, 0, (SELECT id FROM authors WHERE name = 'Robert C. Martin')),
    ('978-0-13-708107-3', 'The Clean Coder', 'Software', 2011, 0, 0, (SELECT id FROM authors WHERE name = 'Robert C. Martin')),
    ('978-1-617-29757-1', 'Spring in Action', 'Frameworks', 2022, 2, 0, (SELECT id FROM authors WHERE name = 'Craig Walls')),
    ('978-0-201-63361-0', 'Design Patterns', 'Architecture', 1994, 2, 0, (SELECT id FROM authors WHERE name = 'Erich Gamma'));
