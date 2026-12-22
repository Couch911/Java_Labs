CREATE TABLE IF NOT EXISTS books (
                                     id SERIAL PRIMARY KEY,
                                     type VARCHAR(30) NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    price INT NOT NULL,
    year INT NOT NULL,
    country VARCHAR(100) NOT NULL,
    pages INT NOT NULL,
    genre VARCHAR(50) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    file_format VARCHAR(30),
    file_size_mb DOUBLE PRECISION,
    cover_type VARCHAR(100),
    weight_grams INT,
    narrator VARCHAR(255),
    duration_minutes INT,
    platform VARCHAR(100),
    interactive_elements INT
    );
SELECT *
FROM books;