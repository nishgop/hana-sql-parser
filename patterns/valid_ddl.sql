-- DDL Operations (CREATE, ALTER, DROP)
CREATE TABLE users (id INT PRIMARY KEY, name VARCHAR(100) NOT NULL, email VARCHAR(255));
CREATE TABLE active_users AS SELECT * FROM users WHERE status = 'active';
ALTER TABLE users ADD COLUMN phone VARCHAR(20);
ALTER TABLE users DROP COLUMN phone;
DROP TABLE IF EXISTS users;
CREATE VIEW active_users_view AS SELECT * FROM users WHERE status = 'active';
DROP VIEW active_users_view;
CREATE INDEX idx_users_email ON users(email);

