-- HANA-Specific Functions
-- String Functions
SELECT CONCAT(first_name, ' ', last_name) FROM users;
SELECT REPLACE_REGEXPR('([0-9]+)' IN 'abc123def' WITH 'X') FROM dummy;
SELECT BINTOHEX(binary_data) FROM products;
SELECT LIKE_REGEXPR('^[A-Z]+$', name) FROM products;

-- Datetime Functions
SELECT CURRENT_UTCDATE FROM dummy;
SELECT ADD_DAYS(order_date, 7) FROM orders;
SELECT DAYS_BETWEEN(start_date, end_date) FROM contracts;
SELECT ADD_WORKDAYS(order_date, 5) FROM orders;

-- JSON Functions
SELECT JSON_VALUE(data, '$.name') FROM json_table;
SELECT JSON_OBJECT('id', id, 'name', name) FROM users;
SELECT IS_JSON(json_string) FROM data;

-- Hierarchy Functions
SELECT IS_CHILD(node, parent) FROM hierarchy_table;
SELECT LEVEL(node) FROM hierarchy_table;

-- Security Functions
SELECT HASH_SHA256(data) FROM table;

-- Aggregate Functions
SELECT STRING_AGG(name, ', ') WITHIN GROUP (ORDER BY name) FROM users;
SELECT MEDIAN(price) FROM products;
SELECT PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY price) FROM products;

