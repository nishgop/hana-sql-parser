-- Window Functions
SELECT id, name, ROW_NUMBER() OVER (ORDER BY created_at) AS row_num FROM users;
SELECT id, name, RANK() OVER (ORDER BY score DESC) AS rank FROM students;
SELECT id, order_date, total, SUM(total) OVER (ORDER BY order_date) AS running_total FROM orders;
SELECT id, price, LAG(price) OVER (ORDER BY date) AS previous_price FROM prices;
SELECT id, name, FIRST_VALUE(price) OVER (PARTITION BY category ORDER BY created_at) AS first_price FROM products;

