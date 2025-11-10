-- CASE Expressions
SELECT id, CASE status WHEN 'active' THEN 'Active User' ELSE 'Inactive User' END AS status_desc FROM users;
SELECT id, CASE WHEN age < 18 THEN 'Minor' WHEN age < 65 THEN 'Adult' ELSE 'Senior' END AS age_group FROM users;
SELECT category, SUM(CASE WHEN price > 100 THEN 1 ELSE 0 END) AS expensive_count FROM products GROUP BY category;

