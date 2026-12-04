CREATE TABLE transactions (
    id INTEGER PRIMARY KEY,
    date TEXT NOT NULL,
    account TEXT,
    notes TEXT NOT NULL DEFAULT '',
    category TEXT NOT NULL,
    amount_milliunits INTEGER NOT NULL
);
