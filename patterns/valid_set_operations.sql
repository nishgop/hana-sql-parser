-- Set Operations (UNION, INTERSECT, EXCEPT)
SELECT name FROM users WHERE status = 'active' UNION SELECT name FROM customers WHERE status = 'active';
SELECT name FROM users UNION ALL SELECT name FROM customers;
SELECT user_id FROM orders WHERE status = 'completed' INTERSECT SELECT user_id FROM reviews WHERE rating >= 4;
SELECT user_id FROM users EXCEPT SELECT user_id FROM orders;

