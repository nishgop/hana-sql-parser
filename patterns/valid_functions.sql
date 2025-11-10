-- SQL Functions
SELECT CONCAT(first_name, ' ', last_name) AS full_name FROM users;
SELECT UPPER(name) FROM products;
SELECT LOWER(email) FROM users;
SELECT ROUND(price, 2) FROM products;
SELECT YEAR(order_date) FROM orders;
SELECT CURRENT_DATE;
SELECT CASE WHEN age < 18 THEN 'Minor' ELSE 'Adult' END AS age_group FROM users;
SELECT COALESCE(deleted_at, created_at) FROM users;

