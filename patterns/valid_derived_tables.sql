-- Derived Tables
SELECT * FROM (SELECT * FROM users WHERE status = 'active') AS active_users;
SELECT category, avg_price FROM (SELECT category, AVG(price) AS avg_price FROM products GROUP BY category) AS category_avg WHERE avg_price > 100;

