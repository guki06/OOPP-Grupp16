-- unicode_strip and unicode_lower are registered by MigrationRunner. SQLite's own trim() and lower()
-- only handle spaces and ASCII, so "Öl" and "öl" would end up as two categories.

-- The first transaction ID in each category determines the display spelling.
INSERT INTO categories (name, name_key)
SELECT unicode_strip(category), unicode_lower(unicode_strip(category))
FROM transactions
WHERE unicode_strip(category) <> ''
ORDER BY id
ON CONFLICT(name_key) DO NOTHING;

-- Blank categories have no matching row, so their category_id stays NULL.
UPDATE transactions
SET category_id = (
    SELECT id FROM categories
    WHERE name_key = unicode_lower(unicode_strip(transactions.category))
);

ALTER TABLE transactions DROP COLUMN category;
