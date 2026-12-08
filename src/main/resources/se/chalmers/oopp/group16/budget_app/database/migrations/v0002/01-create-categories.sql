CREATE TABLE categories (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    name_key TEXT NOT NULL UNIQUE
);

ALTER TABLE transactions ADD COLUMN category_id INTEGER REFERENCES categories(id);
