INSERT INTO categories (id, name, name_key) VALUES
    (1, 'Income', 'income'),
    (2, 'Food', 'food'),
    (3, 'Travel', 'travel'),
    (4, 'Housing', 'housing'),
    (5, 'Entertainment', 'entertainment'),
    (6, 'Shopping', 'shopping');

INSERT INTO transactions (date, account, notes, category_id, amount_milliunits) VALUES
    (date('now', 'localtime'), 'Maestro', 'Salary', 1, 25000000),
    (date('now', 'localtime', '-1 day'), 'Visa', 'Groceries', 2, -523500),
    (date('now', 'localtime', '-2 days'), 'Maestro', 'Bus ticket', 3, -36000),
    (date('now', 'localtime', '-3 days'), 'Visa', 'Coffee', 2, -42500),
    (date('now', 'localtime', '-4 days'), 'Maestro', 'Rent', 4, -7500000),
    (date('now', 'localtime', '-5 days'), 'Visa', 'Cinema', 5, -159000),
    (date('now', 'localtime', '-6 days'), 'Maestro', 'Train ticket', 3, -295750),
    (date('now', 'localtime', '-7 days'), 'Visa', 'Refund', 6, 349900);

INSERT INTO savings_goals (name, name_key, target_milliunits, saved_milliunits) VALUES
    ('Emergency fund', 'emergency fund', 50000000, 32000000),
    ('Trip to Japan', 'trip to japan', 30000000, 18400000),
    ('Laptop', 'laptop', 15000000, 3250000),
    ('New bike', 'new bike', 8000000, 8000000);
