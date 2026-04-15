CREATE TABLE books (
    id                 BIGSERIAL PRIMARY KEY,
    title              VARCHAR(255)   NOT NULL,
    price              NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    publication_status VARCHAR(20)    NOT NULL DEFAULT 'UNPUBLISHED'
);
