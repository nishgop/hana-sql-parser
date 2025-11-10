-- WHERE Clause Patterns
SELECT * FROM users WHERE id = 1;
SELECT * FROM products WHERE price > 100;
SELECT * FROM users WHERE age > 18 AND status = 'active';
SELECT * FROM orders WHERE status IN ('pending', 'processing');
SELECT * FROM users WHERE email LIKE '%@gmail.com';
SELECT * FROM users WHERE deleted_at IS NULL;

