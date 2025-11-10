-- Invalid: Aggregate functions without GROUP BY when mixing with columns
SELECT id, SUM(amount) FROM orders;
SELECT name, COUNT(*) FROM users;
SELECT category, AVG(price), name FROM products;

