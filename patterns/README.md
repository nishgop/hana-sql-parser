# HANA SQL Patterns Test Files

This directory contains SQL pattern files organized by category for testing and validation.

## File Structure

### Query Patterns
- `valid_select.sql` - Basic SELECT statement patterns
- `valid_where.sql` - WHERE clause patterns
- `valid_group_by.sql` - GROUP BY patterns
- `valid_joins.sql` - JOIN patterns (INNER, LEFT, RIGHT, etc.)
- `valid_set_operations.sql` - UNION, INTERSECT, EXCEPT patterns
- `valid_aggregates.sql` - Aggregate function patterns
- `valid_window_functions.sql` - Window function patterns
- `valid_functions.sql` - SQL functions (string, numeric, date)
- `valid_hana_functions.sql` - HANA-specific functions (JSON, Hierarchy, Fulltext, etc.)
- `valid_case.sql` - CASE expression patterns
- `valid_ctes.sql` - Common Table Expressions
- `valid_derived_tables.sql` - Derived tables in FROM clause

### DML Patterns
- `valid_dml.sql` - INSERT, UPDATE, DELETE operations
- `valid_merge.sql` - MERGE/UPSERT operations

### DDL Patterns
- `valid_ddl.sql` - CREATE, ALTER, DROP, VIEW, INDEX operations

### Invalid Patterns
- `invalid_aggregates.sql` - Invalid patterns (for testing validation rules)

## Usage

### Test all patterns
```bash
# Make sure service is running
./run.sh service

# Test specific pattern file
cat patterns/valid_select.sql | while read sql; do
    if [ ! -z "$sql" ] && [[ ! "$sql" =~ ^-- ]]; then
        python3 validate.py "$sql"
    fi
done
```

### Extract and test patterns from markdown
```bash
grep -A 1 "^```sql" HANA_SQL_PATTERNS.md | grep -v "^```" | grep -v "^--" | while read sql; do
    if [ ! -z "$sql" ]; then
        python3 validate.py "$sql"
    fi
done
```

