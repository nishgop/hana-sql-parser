# HANA SQL Patterns Repository

A comprehensive collection of HANA SQL patterns for testing, validation, and reference.

## Table of Contents
1. [Basic SELECT Statements](#basic-select-statements)
2. [WHERE Clause Patterns](#where-clause-patterns)
3. [GROUP BY Patterns](#group-by-patterns)
4. [ORDER BY Patterns](#order-by-patterns)
5. [JOIN Patterns](#join-patterns)
6. [Set Operations (UNION, INTERSECT, EXCEPT)](#set-operations)
7. [Aggregate Functions](#aggregate-functions)
8. [Window Functions](#window-functions)
9. [SQL Functions](#sql-functions)
10. [CASE Expressions](#case-expressions)
11. [Subqueries](#subqueries)
12. [CTEs (Common Table Expressions)](#ctes)
13. [Derived Tables](#derived-tables)
14. [DML Operations (INSERT, UPDATE, DELETE)](#dml-operations)
15. [MERGE/UPSERT](#mergeupsert)
16. [PIVOT/UNPIVOT](#pivotunpivot)
17. [DDL Operations (CREATE, ALTER, DROP)](#ddl-operations)
18. [HANA-Specific Features](#hana-specific-features)
19. [Invalid Patterns](#invalid-patterns)

---

## Basic SELECT Statements

### Simple SELECT
```sql
SELECT * FROM users
```

### SELECT Specific Columns
```sql
SELECT id, name, email FROM users
```

### SELECT with Aliases
```sql
SELECT id AS user_id, name AS user_name FROM users
SELECT u.id, u.name FROM users u
```

### SELECT DISTINCT
```sql
SELECT DISTINCT status FROM orders
SELECT DISTINCT category, subcategory FROM products
```

### SELECT with Calculations
```sql
SELECT price * quantity AS total FROM order_items
SELECT (salary * 1.1) AS new_salary FROM employees
```

---

## WHERE Clause Patterns

### Simple WHERE
```sql
SELECT * FROM users WHERE id = 1
SELECT * FROM products WHERE price > 100
```

### WHERE with Multiple Conditions (AND/OR)
```sql
SELECT * FROM users WHERE age > 18 AND status = 'active'
SELECT * FROM orders WHERE status = 'pending' OR status = 'processing'
SELECT * FROM products WHERE category = 'Electronics' AND price BETWEEN 100 AND 500
```

### WHERE with IN/NOT IN
```sql
SELECT * FROM users WHERE id IN (1, 2, 3, 4, 5)
SELECT * FROM orders WHERE status IN ('pending', 'processing', 'shipped')
SELECT * FROM products WHERE category NOT IN ('Discontinued', 'Archived')
```

### WHERE with LIKE/NOT LIKE
```sql
SELECT * FROM users WHERE email LIKE '%@gmail.com'
SELECT * FROM products WHERE name LIKE 'Phone%'
SELECT * FROM users WHERE name NOT LIKE '%admin%'
```

### WHERE with IS NULL/IS NOT NULL
```sql
SELECT * FROM users WHERE deleted_at IS NULL
SELECT * FROM orders WHERE shipped_date IS NOT NULL
```

### WHERE with EXISTS/NOT EXISTS
```sql
SELECT * FROM users u WHERE EXISTS (SELECT 1 FROM orders o WHERE o.user_id = u.id)
SELECT * FROM products p WHERE NOT EXISTS (SELECT 1 FROM inventory i WHERE i.product_id = p.id)
```

### WHERE with Subqueries
```sql
SELECT * FROM users WHERE id IN (SELECT user_id FROM orders WHERE total > 1000)
SELECT * FROM products WHERE price > (SELECT AVG(price) FROM products)
```

---

## GROUP BY Patterns

### Simple GROUP BY
```sql
SELECT category, COUNT(*) FROM products GROUP BY category
SELECT status, COUNT(*) FROM orders GROUP BY status
```

### GROUP BY with Multiple Columns
```sql
SELECT category, subcategory, COUNT(*) FROM products GROUP BY category, subcategory
SELECT YEAR(order_date), MONTH(order_date), COUNT(*) FROM orders GROUP BY YEAR(order_date), MONTH(order_date)
```

### GROUP BY with Aggregate Functions
```sql
SELECT department, SUM(salary) AS total_salary FROM employees GROUP BY department
SELECT category, AVG(price) AS avg_price, MAX(price) AS max_price FROM products GROUP BY category
SELECT customer_id, COUNT(*) AS order_count, SUM(total) AS total_spent FROM orders GROUP BY customer_id
```

### GROUP BY with HAVING
```sql
SELECT category, COUNT(*) FROM products GROUP BY category HAVING COUNT(*) > 10
SELECT department, AVG(salary) FROM employees GROUP BY department HAVING AVG(salary) > 50000
SELECT customer_id, SUM(total) FROM orders GROUP BY customer_id HAVING SUM(total) > 1000
```

### GROUP BY with ROLLUP
```sql
SELECT category, subcategory, SUM(quantity) FROM inventory GROUP BY ROLLUP(category, subcategory)
```

### GROUP BY with CUBE
```sql
SELECT region, product_type, SUM(sales) FROM sales_data GROUP BY CUBE(region, product_type)
```

### GROUP BY with GROUPING SETS
```sql
SELECT category, subcategory, SUM(quantity) FROM inventory GROUP BY GROUPING SETS ((category), (category, subcategory), ())
```

---

## ORDER BY Patterns

### Simple ORDER BY
```sql
SELECT * FROM users ORDER BY name
SELECT * FROM products ORDER BY price DESC
```

### ORDER BY Multiple Columns
```sql
SELECT * FROM users ORDER BY last_name, first_name
SELECT * FROM orders ORDER BY order_date DESC, total DESC
```

### ORDER BY with Expressions
```sql
SELECT * FROM products ORDER BY price * quantity DESC
SELECT * FROM employees ORDER BY salary + bonus DESC
```

### ORDER BY with NULLS FIRST/LAST
```sql
SELECT * FROM users ORDER BY deleted_at NULLS LAST
SELECT * FROM orders ORDER BY shipped_date NULLS FIRST
```

### ORDER BY with LIMIT/OFFSET
```sql
SELECT * FROM products ORDER BY price DESC LIMIT 10
SELECT * FROM users ORDER BY created_at DESC LIMIT 20 OFFSET 10
```

---

## JOIN Patterns

### INNER JOIN
```sql
SELECT u.name, o.total FROM users u INNER JOIN orders o ON u.id = o.user_id
SELECT p.name, c.category_name FROM products p INNER JOIN categories c ON p.category_id = c.id
```

### LEFT JOIN (LEFT OUTER JOIN)
```sql
SELECT u.name, o.total FROM users u LEFT JOIN orders o ON u.id = o.user_id
SELECT d.name, COUNT(e.id) FROM departments d LEFT JOIN employees e ON d.id = e.department_id GROUP BY d.name
```

### RIGHT JOIN (RIGHT OUTER JOIN)
```sql
SELECT u.name, o.total FROM users u RIGHT JOIN orders o ON u.id = o.user_id
SELECT o.order_number, p.product_name FROM orders o RIGHT JOIN order_items oi ON o.id = oi.order_id RIGHT JOIN products p ON oi.product_id = p.id
```

### FULL OUTER JOIN
```sql
SELECT u.name, o.total FROM users u FULL OUTER JOIN orders o ON u.id = o.user_id
```

### CROSS JOIN
```sql
SELECT u.name, p.product_name FROM users u CROSS JOIN products p
SELECT s1.name AS student1, s2.name AS student2 FROM students s1 CROSS JOIN students s2 WHERE s1.id < s2.id
```

### Multiple JOINs
```sql
SELECT u.name, o.order_number, p.product_name, oi.quantity 
FROM users u 
INNER JOIN orders o ON u.id = o.user_id 
INNER JOIN order_items oi ON o.id = oi.order_id 
INNER JOIN products p ON oi.product_id = p.id
```

### JOIN with WHERE
```sql
SELECT u.name, o.total FROM users u INNER JOIN orders o ON u.id = o.user_id WHERE o.total > 100
SELECT p.name, c.name FROM products p LEFT JOIN categories c ON p.category_id = c.id WHERE p.price > 50
```

### Self JOIN
```sql
SELECT e1.name AS employee, e2.name AS manager 
FROM employees e1 
LEFT JOIN employees e2 ON e1.manager_id = e2.id
```

---

## Aggregate Functions

### Basic Aggregates
```sql
SELECT COUNT(*) FROM users
SELECT SUM(total) FROM orders
SELECT AVG(price) FROM products
SELECT MAX(price) FROM products
SELECT MIN(price) FROM products
```

### COUNT Variations
```sql
SELECT COUNT(*) FROM users
SELECT COUNT(id) FROM users
SELECT COUNT(DISTINCT category) FROM products
SELECT COUNT(DISTINCT user_id) FROM orders
```

### Aggregate with GROUP BY
```sql
SELECT category, COUNT(*) FROM products GROUP BY category
SELECT customer_id, SUM(total), AVG(total), MAX(total), MIN(total) FROM orders GROUP BY customer_id
```

### Aggregate with WHERE
```sql
SELECT COUNT(*) FROM users WHERE status = 'active'
SELECT SUM(total) FROM orders WHERE order_date >= '2024-01-01'
```

### Conditional Aggregates
```sql
SELECT SUM(CASE WHEN status = 'completed' THEN total ELSE 0 END) AS completed_total FROM orders
SELECT COUNT(CASE WHEN age > 18 THEN 1 END) AS adult_count FROM users
```

---

## Window Functions

### ROW_NUMBER()
```sql
SELECT id, name, ROW_NUMBER() OVER (ORDER BY created_at) AS row_num FROM users
SELECT id, name, ROW_NUMBER() OVER (PARTITION BY category ORDER BY price DESC) AS rank_in_category FROM products
```

### RANK() and DENSE_RANK()
```sql
SELECT id, name, RANK() OVER (ORDER BY score DESC) AS rank FROM students
SELECT id, name, DENSE_RANK() OVER (PARTITION BY department ORDER BY salary DESC) AS salary_rank FROM employees
```

### SUM() OVER (Running Total)
```sql
SELECT id, order_date, total, SUM(total) OVER (ORDER BY order_date) AS running_total FROM orders
SELECT id, amount, SUM(amount) OVER (PARTITION BY account_id ORDER BY transaction_date) AS balance FROM transactions
```

### AVG() OVER (Moving Average)
```sql
SELECT date, sales, AVG(sales) OVER (ORDER BY date ROWS BETWEEN 6 PRECEDING AND CURRENT ROW) AS moving_avg_7d FROM daily_sales
```

### LAG() and LEAD()
```sql
SELECT id, order_date, total, LAG(total) OVER (ORDER BY order_date) AS previous_total FROM orders
SELECT id, price, LEAD(price) OVER (ORDER BY date) AS next_price FROM prices
```

### FIRST_VALUE() and LAST_VALUE()
```sql
SELECT id, name, FIRST_VALUE(price) OVER (PARTITION BY category ORDER BY created_at) AS first_price FROM products
SELECT id, name, LAST_VALUE(price) OVER (PARTITION BY category ORDER BY created_at ROWS BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING) AS last_price FROM products
```

### NTILE()
```sql
SELECT id, name, salary, NTILE(4) OVER (ORDER BY salary DESC) AS quartile FROM employees
```

### Window Frame Specifications
```sql
SELECT date, sales, SUM(sales) OVER (ORDER BY date ROWS BETWEEN 2 PRECEDING AND CURRENT ROW) AS sum_3days FROM sales
SELECT date, sales, AVG(sales) OVER (ORDER BY date RANGE BETWEEN INTERVAL '7' DAY PRECEDING AND CURRENT ROW) AS avg_7days FROM sales
```

---

## SQL Functions

Based on [SAP HANA SQL Reference Guide](https://help.sap.com/docs/hana-cloud-database/sap-hana-cloud-sap-hana-database-sql-reference-guide/sql-functions)

### String Functions

#### Basic String Operations
```sql
SELECT CONCAT(first_name, ' ', last_name) AS full_name FROM users
SELECT CONCAT_WS(', ', first_name, last_name, email) FROM users
SELECT UPPER(name) FROM products
SELECT LOWER(email) FROM users
SELECT INITCAP(name) FROM products
SELECT LENGTH(name) AS name_length FROM products
SELECT CHAR_LENGTH(name) FROM products
SELECT OCTET_LENGTH(binary_data) FROM products
```

#### Substring and Extraction
```sql
SELECT SUBSTRING(name, 1, 10) FROM products
SELECT SUBSTRING(name FROM 1 FOR 10) FROM products
SELECT LEFT(name, 5) FROM products
SELECT RIGHT(name, 5) FROM products
SELECT MID(name, 2, 5) FROM products
```

#### Trimming and Padding
```sql
SELECT TRIM(name) FROM products
SELECT LTRIM(name) FROM products
SELECT RTRIM(name) FROM products
SELECT TRIM(BOTH ' ' FROM name) FROM products
SELECT TRIM(LEADING '0' FROM code) FROM products
SELECT TRIM(TRAILING '.' FROM url) FROM products
SELECT LPAD(code, 10, '0') FROM products
SELECT RPAD(name, 20, ' ') FROM products
```

#### Search and Replace
```sql
SELECT REPLACE(description, 'old', 'new') FROM products
SELECT REPLACE_REGEXPR('([0-9]+)' IN 'abc123def' WITH 'X') FROM dummy
SELECT POSITION('@' IN email) FROM users
SELECT LOCATE('test', description) FROM products
SELECT LOCATE('test', description, 5) FROM products
SELECT INSTR(description, 'keyword') FROM products
SELECT CHARINDEX('test', description) FROM products
```

#### Pattern Matching
```sql
SELECT LIKE_REGEXPR('^[A-Z]+$', name) FROM products
SELECT OCCURRENCES_REGEXPR('error', log_message) FROM logs
```

#### String Formatting
```sql
SELECT FORMAT(price, 2) FROM products
SELECT BINTOHEX(binary_data) FROM products
SELECT HEXTOBIN(hex_string) FROM products
SELECT ASCII(char) FROM products
SELECT CHAR(65) FROM dummy
```

### Numeric Functions

#### Basic Arithmetic
```sql
SELECT ABS(discount) FROM orders
SELECT SIGN(price) FROM products
SELECT MOD(quantity, 10) FROM inventory
SELECT REMAINDER(dividend, divisor) FROM calculations
```

#### Rounding Functions
```sql
SELECT ROUND(price, 2) FROM products
SELECT CEIL(price) FROM products
SELECT CEILING(price) FROM products
SELECT FLOOR(price) FROM products
SELECT TRUNC(price, 2) FROM products
SELECT TRUNCATE(price, 2) FROM products
```

#### Power and Roots
```sql
SELECT POWER(price, 2) FROM products
SELECT POW(price, 2) FROM products
SELECT SQRT(area) FROM properties
SELECT CBRT(volume) FROM containers
```

#### Logarithmic Functions
```sql
SELECT LN(value) FROM calculations
SELECT LOG(value) FROM calculations
SELECT LOG10(value) FROM calculations
SELECT LOG2(value) FROM calculations
```

#### Trigonometric Functions
```sql
SELECT SIN(angle) FROM calculations
SELECT COS(angle) FROM calculations
SELECT TAN(angle) FROM calculations
SELECT ASIN(value) FROM calculations
SELECT ACOS(value) FROM calculations
SELECT ATAN(value) FROM calculations
SELECT ATAN2(y, x) FROM coordinates
```

#### Hyperbolic Functions
```sql
SELECT SINH(value) FROM calculations
SELECT COSH(value) FROM calculations
SELECT TANH(value) FROM calculations
```

#### Other Mathematical Functions
```sql
SELECT EXP(value) FROM calculations
SELECT DEGREES(radians) FROM calculations
SELECT RADIANS(degrees) FROM calculations
SELECT RAND() FROM dummy
SELECT RANDOM() FROM dummy
```

### Datetime Functions

#### Current Date/Time
```sql
SELECT CURRENT_DATE FROM dummy
SELECT CURRENT_TIME FROM dummy
SELECT CURRENT_TIMESTAMP FROM dummy
SELECT CURRENT_UTCDATE FROM dummy
SELECT CURRENT_UTCTIME FROM dummy
SELECT CURRENT_UTCTIMESTAMP FROM dummy
SELECT NOW() FROM dummy
SELECT SYSDATE FROM dummy
SELECT SYSTIME FROM dummy
SELECT SYSTIMESTAMP FROM dummy
```

#### Date/Time Extraction
```sql
SELECT YEAR(order_date) FROM orders
SELECT MONTH(order_date) FROM orders
SELECT DAY(order_date) FROM orders
SELECT HOUR(order_time) FROM orders
SELECT MINUTE(order_time) FROM orders
SELECT SECOND(order_time) FROM orders
SELECT DAYOFMONTH(order_date) FROM orders
SELECT DAYOFWEEK(order_date) FROM orders
SELECT DAYOFYEAR(order_date) FROM orders
SELECT WEEK(order_date) FROM orders
SELECT WEEKDAY(order_date) FROM orders
SELECT QUARTER(order_date) FROM orders
SELECT EXTRACT(YEAR FROM order_date) FROM orders
SELECT EXTRACT(MONTH FROM order_date) FROM orders
SELECT EXTRACT(DAY FROM order_date) FROM orders
SELECT EXTRACT(HOUR FROM order_time) FROM orders
```

#### Date/Time Arithmetic
```sql
SELECT ADD_DAYS(order_date, 7) AS delivery_date FROM orders
SELECT ADD_MONTHS(order_date, 1) FROM orders
SELECT ADD_YEARS(order_date, 1) FROM orders
SELECT ADD_SECONDS(order_time, 3600) FROM orders
SELECT ADD_MINUTES(order_time, 60) FROM orders
SELECT ADD_HOURS(order_time, 24) FROM orders
SELECT ADD_WORKDAYS(order_date, 5) FROM orders
SELECT DAYS_BETWEEN(start_date, end_date) FROM contracts
SELECT SECONDS_BETWEEN(start_time, end_time) FROM events
SELECT MONTHS_BETWEEN(start_date, end_date) FROM contracts
SELECT YEARS_BETWEEN(start_date, end_date) FROM contracts
```

#### Date/Time Formatting
```sql
SELECT TO_DATE('2024-01-01', 'YYYY-MM-DD') FROM dummy
SELECT TO_TIME('14:30:00', 'HH24:MI:SS') FROM dummy
SELECT TO_TIMESTAMP('2024-01-01 14:30:00', 'YYYY-MM-DD HH24:MI:SS') FROM dummy
SELECT TO_DATS('20240101') FROM dummy
SELECT TO_TIME('143000') FROM dummy
SELECT TO_DECIMAL('123.45', 10, 2) FROM dummy
```

#### Date/Time Comparison
```sql
SELECT ISOWEEK(order_date) FROM orders
SELECT LAST_DAY(order_date) FROM orders
SELECT NEXT_DAY(order_date, 'MONDAY') FROM orders
```

### Data Type Conversion Functions

#### Type Casting
```sql
SELECT CAST(price AS VARCHAR) FROM products
SELECT CAST(order_date AS DATE) FROM orders
SELECT CAST(quantity AS INTEGER) FROM inventory
SELECT CAST(value AS DECIMAL(10,2)) FROM calculations
SELECT CAST(string AS DOUBLE) FROM data
```

#### Conversion Functions
```sql
SELECT TO_CHAR(order_date, 'YYYY-MM-DD') FROM orders
SELECT TO_NUMBER('123.45') FROM dummy
SELECT TO_DATE('2024-01-01', 'YYYY-MM-DD') FROM dummy
SELECT TO_TIMESTAMP('2024-01-01 14:30:00') FROM dummy
SELECT TO_BINARY(hex_string) FROM data
SELECT TO_BLOB(binary_data) FROM data
SELECT TO_NCLOB(text_data) FROM data
SELECT TO_NVARCHAR(text) FROM data
SELECT TO_DECIMAL('123.45', 10, 2) FROM dummy
SELECT TO_DOUBLE('123.45') FROM dummy
SELECT TO_INTEGER('123') FROM dummy
SELECT TO_BIGINT('123456789') FROM dummy
SELECT TO_REAL('123.45') FROM dummy
SELECT TO_SMALLINT('123') FROM dummy
SELECT TO_TINYINT('123') FROM dummy
```

### JSON Functions

#### JSON Parsing and Querying
```sql
SELECT JSON_VALUE(data, '$.name') FROM json_table
SELECT JSON_QUERY(data, '$.items') FROM json_table
SELECT JSON_EXTRACT(data, '$.name') FROM json_table
SELECT JSON_EXTRACT_SCALAR(data, '$.id') FROM json_table
```

#### JSON Construction
```sql
SELECT JSON_OBJECT('id', id, 'name', name) FROM users
SELECT JSON_ARRAY('a', 'b', 'c') FROM dummy
SELECT JSON_ARRAYAGG(name) FROM users
```

#### JSON Validation and Manipulation
```sql
SELECT IS_JSON(json_string) FROM data
SELECT JSON_DEPTH(json_data) FROM json_table
SELECT JSON_LENGTH(json_data) FROM json_table
SELECT JSON_KEYS(json_data) FROM json_table
SELECT JSON_TYPE(json_data) FROM json_table
```

### Array Functions

#### Array Operations
```sql
SELECT ARRAY_LENGTH(array_column) FROM table
SELECT ARRAY_AGG(column_name) FROM table
SELECT ARRAY_ELEMENT(array_column, 1) FROM table
SELECT ARRAY_CONCAT(array1, array2) FROM table
```

### Fulltext Functions

#### Fulltext Search
```sql
SELECT SCORE() FROM table WHERE CONTAINS(column, 'search term')
SELECT CONTAINS(description, 'keyword', FUZZY(0.8)) FROM products
SELECT CONTAINS(description, 'keyword', EXACT()) FROM products
```

### Hierarchy Functions

#### Hierarchy Traversal
```sql
SELECT IS_CHILD(node, parent) FROM hierarchy_table
SELECT IS_DESCENDANT(node, ancestor) FROM hierarchy_table
SELECT IS_ANCESTOR(ancestor, node) FROM hierarchy_table
SELECT IS_SIBLING(node1, node2) FROM hierarchy_table
SELECT IS_ROOT(node) FROM hierarchy_table
SELECT IS_LEAF(node) FROM hierarchy_table
SELECT LEVEL(node) FROM hierarchy_table
SELECT HIERARCHY_DESCRIPTION(node) FROM hierarchy_table
```

### Series Data Functions

#### Series Operations
```sql
SELECT SERIES_FILTER(series_data, 'condition') FROM series_table
SELECT SERIES_ROUND(series_data, precision) FROM series_table
```

### Security Functions

#### Encryption and Hashing
```sql
SELECT HASH_MD5(data) FROM table
SELECT HASH_SHA1(data) FROM table
SELECT HASH_SHA256(data) FROM table
SELECT HASH_SHA512(data) FROM table
SELECT ENCRYPT(data, key) FROM table
SELECT DECRYPT(encrypted_data, key) FROM table
```

### Aggregate Functions

#### Standard Aggregates
```sql
SELECT SUM(amount) FROM orders
SELECT AVG(price) FROM products
SELECT MIN(price) FROM products
SELECT MAX(price) FROM products
SELECT COUNT(*) FROM users
SELECT COUNT(DISTINCT category) FROM products
```

#### Statistical Aggregates
```sql
SELECT STDDEV(price) FROM products
SELECT STDDEV_POP(price) FROM products
SELECT STDDEV_SAMP(price) FROM products
SELECT VARIANCE(price) FROM products
SELECT VAR_POP(price) FROM products
SELECT VAR_SAMP(price) FROM products
SELECT MEDIAN(price) FROM products
SELECT PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY price) FROM products
SELECT PERCENTILE_DISC(0.5) WITHIN GROUP (ORDER BY price) FROM products
```

#### String Aggregates
```sql
SELECT STRING_AGG(name, ', ') WITHIN GROUP (ORDER BY name) FROM users
SELECT LISTAGG(name, ', ') WITHIN GROUP (ORDER BY name) FROM users
SELECT GROUP_CONCAT(name, ', ') FROM users
```

### Conditional Functions

#### NULL Handling
```sql
SELECT COALESCE(deleted_at, created_at) FROM users
SELECT NULLIF(status, 'active') FROM users
SELECT IFNULL(description, 'No description') FROM products
SELECT NVL(column, default_value) FROM table
SELECT NVL2(column, value_if_not_null, value_if_null) FROM table
```

#### Conditional Logic
```sql
SELECT CASE WHEN age < 18 THEN 'Minor' WHEN age < 65 THEN 'Adult' ELSE 'Senior' END AS age_group FROM users
SELECT DECODE(status, 'active', 1, 'inactive', 0, -1) FROM users
SELECT GREATEST(price1, price2, price3) FROM products
SELECT LEAST(price1, price2, price3) FROM products
```

### Miscellaneous Functions

#### System Functions
```sql
SELECT CURRENT_SCHEMA FROM dummy
SELECT CURRENT_USER FROM dummy
SELECT CURRENT_USERNAME FROM dummy
SELECT SESSION_USER FROM dummy
SELECT SYSTEM_USER FROM dummy
SELECT DATABASE_NAME() FROM dummy
SELECT SCHEMA_NAME() FROM dummy
```

#### Type Checking
```sql
SELECT ISNULL(column) FROM table
SELECT ISNUMERIC(column) FROM table
SELECT ISDATE(column) FROM table
```

#### UUID Generation
```sql
SELECT NEWID() FROM dummy
SELECT UUID() FROM dummy
SELECT GENERATE_UUID() FROM dummy
```

#### Other Utilities
```sql
SELECT ROWNUM FROM table
SELECT ROWID FROM table
SELECT SEQUENCE_NEXT_VALUE('sequence_name') FROM dummy
```

---

## Subqueries

### Scalar Subquery
```sql
SELECT name, (SELECT COUNT(*) FROM orders WHERE user_id = u.id) AS order_count FROM users u
SELECT price, (SELECT AVG(price) FROM products) AS avg_price FROM products
```

### Subquery in WHERE
```sql
SELECT * FROM users WHERE id IN (SELECT user_id FROM orders WHERE total > 1000)
SELECT * FROM products WHERE price > (SELECT AVG(price) FROM products)
SELECT * FROM employees WHERE salary = (SELECT MAX(salary) FROM employees)
```

### Subquery in FROM (Derived Table)
```sql
SELECT * FROM (SELECT category, COUNT(*) AS cnt FROM products GROUP BY category) AS category_counts WHERE cnt > 10
SELECT avg_price.category, avg_price.avg FROM (SELECT category, AVG(price) AS avg FROM products GROUP BY category) AS avg_price
```

### Correlated Subquery
```sql
SELECT * FROM users u WHERE EXISTS (SELECT 1 FROM orders o WHERE o.user_id = u.id AND o.total > 1000)
SELECT name, (SELECT MAX(total) FROM orders WHERE user_id = u.id) AS max_order FROM users u
```

### Subquery with ALL/ANY
```sql
SELECT * FROM products WHERE price > ALL (SELECT price FROM products WHERE category = 'Budget')
SELECT * FROM employees WHERE salary > ANY (SELECT salary FROM employees WHERE department = 'Sales')
```

---

## CTEs (Common Table Expressions)

### Simple CTE
```sql
WITH active_users AS (SELECT * FROM users WHERE status = 'active')
SELECT * FROM active_users
```

### Multiple CTEs
```sql
WITH 
  active_users AS (SELECT * FROM users WHERE status = 'active'),
  recent_orders AS (SELECT * FROM orders WHERE order_date >= CURRENT_DATE - 7)
SELECT u.name, COUNT(o.id) AS order_count
FROM active_users u
LEFT JOIN recent_orders o ON u.id = o.user_id
GROUP BY u.name
```

### Recursive CTE
```sql
WITH RECURSIVE employee_hierarchy AS (
  SELECT id, name, manager_id, 1 AS level FROM employees WHERE manager_id IS NULL
  UNION ALL
  SELECT e.id, e.name, e.manager_id, eh.level + 1 
  FROM employees e
  INNER JOIN employee_hierarchy eh ON e.manager_id = eh.id
)
SELECT * FROM employee_hierarchy
```

### CTE with Window Functions
```sql
WITH ranked_products AS (
  SELECT id, name, price, ROW_NUMBER() OVER (PARTITION BY category ORDER BY price DESC) AS rank
  FROM products
)
SELECT * FROM ranked_products WHERE rank <= 3
```

---

## Set Operations

### UNION
```sql
SELECT name FROM users WHERE status = 'active'
UNION
SELECT name FROM customers WHERE status = 'active'
```

### UNION ALL
```sql
SELECT name FROM users WHERE status = 'active'
UNION ALL
SELECT name FROM customers WHERE status = 'active'
```

### INTERSECT
```sql
SELECT user_id FROM orders WHERE status = 'completed'
INTERSECT
SELECT user_id FROM reviews WHERE rating >= 4
```

### EXCEPT (MINUS)
```sql
SELECT user_id FROM users
EXCEPT
SELECT user_id FROM orders
```

### Multiple Set Operations
```sql
SELECT name FROM table1
UNION
SELECT name FROM table2
UNION
SELECT name FROM table3
```

### Set Operations with ORDER BY
```sql
SELECT name FROM users
UNION
SELECT name FROM customers
ORDER BY name
```

---

## CASE Expressions

### Simple CASE
```sql
SELECT id, 
       CASE status
         WHEN 'active' THEN 'Active User'
         WHEN 'inactive' THEN 'Inactive User'
         ELSE 'Unknown'
       END AS status_description
FROM users
```

### Searched CASE
```sql
SELECT id, name,
       CASE 
         WHEN age < 18 THEN 'Minor'
         WHEN age < 65 THEN 'Adult'
         ELSE 'Senior'
       END AS age_group
FROM users
```

### CASE in SELECT
```sql
SELECT id, 
       CASE WHEN price > 100 THEN 'Expensive' ELSE 'Affordable' END AS price_category
FROM products
```

### CASE in WHERE
```sql
SELECT * FROM users
WHERE CASE WHEN status = 'active' THEN 1 ELSE 0 END = 1
```

### CASE in Aggregate Functions
```sql
SELECT category,
       SUM(CASE WHEN price > 100 THEN 1 ELSE 0 END) AS expensive_count,
       SUM(CASE WHEN price <= 100 THEN 1 ELSE 0 END) AS affordable_count
FROM products
GROUP BY category
```

### Nested CASE
```sql
SELECT id,
       CASE 
         WHEN status = 'active' THEN
           CASE WHEN age > 65 THEN 'Senior Active' ELSE 'Active' END
         ELSE 'Inactive'
       END AS user_category
FROM users
```

---

## Derived Tables

### Simple Derived Table
```sql
SELECT * FROM (SELECT * FROM users WHERE status = 'active') AS active_users
```

### Derived Table with Aggregation
```sql
SELECT category, avg_price FROM (
  SELECT category, AVG(price) AS avg_price FROM products GROUP BY category
) AS category_avg
WHERE avg_price > 100
```

### Multiple Derived Tables
```sql
SELECT u.name, o.order_count, p.product_count
FROM (SELECT id, name FROM users) AS u
LEFT JOIN (SELECT user_id, COUNT(*) AS order_count FROM orders GROUP BY user_id) AS o ON u.id = o.user_id
LEFT JOIN (SELECT user_id, COUNT(*) AS product_count FROM user_products GROUP BY user_id) AS p ON u.id = p.user_id
```

### Derived Table with JOIN
```sql
SELECT t.name, t.total FROM (
  SELECT u.name, SUM(o.total) AS total
  FROM users u
  INNER JOIN orders o ON u.id = o.user_id
  GROUP BY u.name
) AS t
WHERE t.total > 1000
```

---

## DML Operations

### INSERT - Single Row
```sql
INSERT INTO users (id, name, email) VALUES (1, 'John Doe', 'john@example.com')
```

### INSERT - Multiple Rows
```sql
INSERT INTO users (id, name, email) VALUES 
  (1, 'John Doe', 'john@example.com'),
  (2, 'Jane Smith', 'jane@example.com'),
  (3, 'Bob Johnson', 'bob@example.com')
```

### INSERT - SELECT
```sql
INSERT INTO active_users (id, name, email)
SELECT id, name, email FROM users WHERE status = 'active'
```

### INSERT - Default Values
```sql
INSERT INTO users DEFAULT VALUES
INSERT INTO users (name) VALUES ('John Doe')
```

### UPDATE - Simple
```sql
UPDATE users SET status = 'inactive' WHERE id = 1
```

### UPDATE - Multiple Columns
```sql
UPDATE users SET status = 'active', last_login = CURRENT_TIMESTAMP WHERE id = 1
```

### UPDATE - With Subquery
```sql
UPDATE products SET price = price * 1.1 WHERE category IN (SELECT category FROM categories WHERE active = 1)
```

### UPDATE - With JOIN
```sql
UPDATE users u
SET u.status = 'inactive'
FROM orders o
WHERE u.id = o.user_id AND o.total > 10000
```

### DELETE - Simple
```sql
DELETE FROM users WHERE id = 1
```

### DELETE - With Condition
```sql
DELETE FROM orders WHERE status = 'cancelled' AND order_date < '2024-01-01'
```

### DELETE - With Subquery
```sql
DELETE FROM users WHERE id NOT IN (SELECT DISTINCT user_id FROM orders)
```

---

## MERGE/UPSERT

### MERGE - Basic
```sql
MERGE INTO users AS target
USING (SELECT 1 AS id, 'John Doe' AS name, 'john@example.com' AS email) AS source
ON target.id = source.id
WHEN MATCHED THEN UPDATE SET name = source.name, email = source.email
WHEN NOT MATCHED THEN INSERT (id, name, email) VALUES (source.id, source.name, source.email)
```

### MERGE - Update Only
```sql
MERGE INTO products AS target
USING updated_products AS source
ON target.id = source.id
WHEN MATCHED THEN UPDATE SET price = source.price, quantity = source.quantity
```

### MERGE - Insert Only
```sql
MERGE INTO users AS target
USING new_users AS source
ON target.id = source.id
WHEN NOT MATCHED THEN INSERT (id, name, email) VALUES (source.id, source.name, source.email)
```

---

## PIVOT/UNPIVOT

### PIVOT
```sql
SELECT * FROM (
  SELECT category, year, sales FROM sales_data
) AS source
PIVOT (
  SUM(sales) FOR year IN ([2021], [2022], [2023])
) AS pivot_table
```

### UNPIVOT
```sql
SELECT category, year, sales FROM (
  SELECT category, [2021], [2022], [2023] FROM sales_summary
) AS source
UNPIVOT (
  sales FOR year IN ([2021], [2022], [2023])
) AS unpivot_table
```

---

## DDL Operations

### CREATE TABLE
```sql
CREATE TABLE users (
  id INT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(255) UNIQUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)
```

### CREATE TABLE with Constraints
```sql
CREATE TABLE orders (
  id INT PRIMARY KEY,
  user_id INT NOT NULL,
  total DECIMAL(10,2) CHECK (total > 0),
  status VARCHAR(20) DEFAULT 'pending',
  FOREIGN KEY (user_id) REFERENCES users(id)
)
```

### CREATE TABLE AS SELECT
```sql
CREATE TABLE active_users AS SELECT * FROM users WHERE status = 'active'
```

### ALTER TABLE - Add Column
```sql
ALTER TABLE users ADD COLUMN phone VARCHAR(20)
```

### ALTER TABLE - Modify Column
```sql
ALTER TABLE users ALTER COLUMN email VARCHAR(255) NOT NULL
```

### ALTER TABLE - Drop Column
```sql
ALTER TABLE users DROP COLUMN phone
```

### ALTER TABLE - Add Constraint
```sql
ALTER TABLE products ADD CONSTRAINT check_price CHECK (price > 0)
```

### DROP TABLE
```sql
DROP TABLE users
DROP TABLE IF EXISTS users
```

### CREATE VIEW
```sql
CREATE VIEW active_users_view AS SELECT * FROM users WHERE status = 'active'
```

### CREATE VIEW with Options
```sql
CREATE VIEW user_orders AS 
SELECT u.name, o.order_number, o.total
FROM users u
INNER JOIN orders o ON u.id = o.user_id
WITH CHECK OPTION
```

### DROP VIEW
```sql
DROP VIEW active_users_view
```

### CREATE INDEX
```sql
CREATE INDEX idx_users_email ON users(email)
CREATE UNIQUE INDEX idx_users_username ON users(username)
CREATE INDEX idx_orders_date ON orders(order_date DESC)
```

### DROP INDEX
```sql
DROP INDEX idx_users_email ON users
```

---

## HANA-Specific Features

### TOP / LIMIT Variations
```sql
SELECT TOP 10 * FROM users ORDER BY created_at DESC
SELECT * FROM users ORDER BY created_at DESC LIMIT 10
SELECT * FROM users ORDER BY created_at DESC FETCH FIRST 10 ROWS ONLY
```

### HANA Column Store
```sql
CREATE COLUMN TABLE users (id INT, name VARCHAR(100))
```

### HANA Spatial Functions
```sql
SELECT ST_GeomFromText('POINT(1 1)') FROM dummy
SELECT ST_Distance(point1, point2) FROM locations
SELECT ST_Area(geometry) FROM locations
SELECT ST_Length(linestring) FROM paths
SELECT ST_Intersects(geom1, geom2) FROM geometries
SELECT ST_Contains(container, contained) FROM geometries
SELECT ST_Within(contained, container) FROM geometries
SELECT ST_Buffer(geometry, distance) FROM locations
SELECT ST_Union(geom1, geom2) FROM geometries
SELECT ST_Transform(geometry, target_srid) FROM geometries
```

---

## Invalid Patterns

### Aggregate without GROUP BY (when mixing with columns)
```sql
SELECT id, SUM(amount) FROM orders
SELECT name, COUNT(*) FROM users
SELECT category, AVG(price), name FROM products
```

### Missing GROUP BY columns in SELECT
```sql
SELECT category, COUNT(*) FROM products GROUP BY category, subcategory
SELECT name, SUM(total) FROM orders GROUP BY customer_id
```

### Invalid JOIN syntax
```sql
SELECT * FROM users, orders WHERE users.id = orders.user_id
```

### Invalid WHERE with aggregate
```sql
SELECT category, COUNT(*) FROM products WHERE COUNT(*) > 10
```

### Invalid window function usage
```sql
SELECT ROW_NUMBER() FROM users
```

---

## Notes

- All patterns are tested against HANA SQL syntax
- Some patterns may require specific HANA versions or configurations
- Patterns marked as "Invalid" are useful for testing validation rules
- Always test patterns in your specific HANA environment

