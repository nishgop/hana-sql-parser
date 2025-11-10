-- Aggregate Functions
SELECT COUNT(*) FROM users;
SELECT SUM(total) FROM orders;
SELECT AVG(price) FROM products;
SELECT MAX(price) FROM products;
SELECT MIN(price) FROM products;
SELECT COUNT(DISTINCT category) FROM products;
SELECT category, COUNT(*) FROM products GROUP BY category;

