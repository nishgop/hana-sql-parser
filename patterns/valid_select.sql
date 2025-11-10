-- Basic SELECT Statements
SELECT * FROM users;
SELECT id, name, email FROM users;
SELECT id AS user_id, name AS user_name FROM users;
SELECT u.id, u.name FROM users u;
SELECT DISTINCT status FROM orders;
SELECT price * quantity AS total FROM order_items;

