CREATE TABLE budget_limits (
    category_id INTEGER PRIMARY KEY REFERENCES categories(id),
    limit_milliunits INTEGER NOT NULL CHECK (limit_milliunits > 0)
);

CREATE TABLE savings_goals (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    name_key TEXT NOT NULL UNIQUE,
    target_milliunits INTEGER NOT NULL CHECK (target_milliunits > 0),
    saved_milliunits INTEGER NOT NULL DEFAULT 0 CHECK (saved_milliunits >= 0)
);
