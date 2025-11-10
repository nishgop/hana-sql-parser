-- GROUP BY Patterns
SELECT category, COUNT(*) FROM products GROUP BY category;
SELECT category, SUM(price) FROM products GROUP BY category;
SELECT department, AVG(salary) FROM employees GROUP BY department HAVING AVG(salary) > 50000;
SELECT customer_id, COUNT(*), SUM(total) FROM orders GROUP BY customer_id;

