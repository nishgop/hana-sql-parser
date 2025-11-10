-- Common Table Expressions (CTEs)
WITH active_users AS (SELECT * FROM users WHERE status = 'active') SELECT * FROM active_users;
WITH ranked_products AS (SELECT id, name, price, ROW_NUMBER() OVER (PARTITION BY category ORDER BY price DESC) AS rank FROM products) SELECT * FROM ranked_products WHERE rank <= 3;

