-- DML Operations (INSERT, UPDATE, DELETE)
INSERT INTO users (id, name, email) VALUES (1, 'John Doe', 'john@example.com');
INSERT INTO users (id, name, email) VALUES (1, 'John Doe', 'john@example.com'), (2, 'Jane Smith', 'jane@example.com');
INSERT INTO active_users (id, name, email) SELECT id, name, email FROM users WHERE status = 'active';
UPDATE users SET status = 'inactive' WHERE id = 1;
UPDATE users SET status = 'active', last_login = CURRENT_TIMESTAMP WHERE id = 1;
DELETE FROM users WHERE id = 1;
DELETE FROM orders WHERE status = 'cancelled' AND order_date < '2024-01-01';

