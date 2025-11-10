# Easy Usage Guide

## The Easiest Way to Validate SQL

Instead of manually URL-encoding your SQL queries, use one of these simple tools:

## Option 1: Shell Script (Recommended)

```bash
# Start the service (in one terminal)
./run.sh service

# Validate SQL (in another terminal or background)
./validate.sh "SELECT * FROM users WHERE id = 1"
```

**Output:**
```
VALID
```

Or for invalid SQL:
```
INVALID
Error: syntax error, state:1276(10102) near: =...
```

## Option 2: Python Script

```bash
python3 validate.py "SELECT * FROM users WHERE id = 1"
```

**Output:**
```
✅ VALID
```

## Option 3: Node.js Script

```bash
node validate.js "SELECT * FROM users WHERE id = 1"
```

**Output:**
```
✅ VALID
```

## Option 4: Direct cURL (if you prefer)

```bash
curl "http://localhost:8080/validate?sql=SELECT%20*%20FROM%20users"
```

## Comparison

| Method | URL Encoding | Dependencies | Output Format |
|--------|--------------|--------------|---------------|
| `validate.sh` | Automatic | None | Simple text |
| `validate.py` | Automatic | Python + requests | Emoji + text |
| `validate.js` | Automatic | Node.js | Emoji + text |
| `curl` | Manual | None | Raw JSON |

## Examples

### Complex Queries
```bash
./validate.sh "SELECT e.id, e.name, d.name FROM employees e JOIN departments d ON e.dept_id = d.id WHERE e.salary > 50000"
```

### Multi-line Queries
```bash
./validate.sh "SELECT * FROM users WHERE id IN (SELECT user_id FROM orders WHERE total > 100)"
```

### Invalid Query Detection
```bash
./validate.sh "SELECT * FROM WHERE id = 1"
# Output: INVALID
# Error: syntax error, state:1276(10102) near: =...
```

## Environment Variables

You can set a custom service URL:

```bash
export HANA_VALIDATOR_URL="http://localhost:9000"
./validate.sh "SELECT * FROM users"
```

## Tips

1. **Keep the service running** in one terminal window
2. **Use validate.sh** for quick checks - no dependencies needed
3. **Quote your SQL** to handle special characters properly
4. **Use Python/Node versions** for better formatted output in scripts

