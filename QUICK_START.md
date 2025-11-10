# Quick Start Guide - HANA SQL Validation Service

## 🚀 Quick Setup

1. **Install GSP Library:**
   ```bash
   mkdir -p lib
   cp /path/to/original-gsqlparser-3.0.9.0.jar lib/gsqlparser-3.0.9.0.jar
   ```

2. **Build:**
   ```bash
   mvn clean compile
   ```

3. **Start Service:**
   ```bash
   ./run.sh service
   ```

That's it! The service is now running on `http://localhost:8080`

## ⚡ Super Easy Validation

Once the service is running, you can validate SQL in **3 simple ways**:

### 1. Shell Script (No dependencies)
```bash
./validate.sh "SELECT * FROM users WHERE id = 1"
```

### 2. Python Script
```bash
python3 validate.py "SELECT * FROM users WHERE id = 1"
```

### 3. Node.js Script
```bash
node validate.js "SELECT * FROM users WHERE id = 1"
```

**No URL encoding needed!** Just paste your SQL query in quotes.

## 📡 API Endpoints

### 1. Health Check
```bash
curl http://localhost:8080/health
```

### 2. Validate SQL (GET)
```bash
curl "http://localhost:8080/validate?sql=SELECT%20*%20FROM%20users"
```

### 3. Validate SQL (POST JSON)
```bash
curl -X POST -H "Content-Type: application/json" \
     -d '{"sql":"SELECT * FROM users WHERE id = 1"}' \
     http://localhost:8080/validate/json
```

## 📝 Response Format

**Valid SQL:**
```json
{
  "valid": true,
  "sql": "SELECT * FROM users",
  "error": null
}
```

**Invalid SQL:**
```json
{
  "valid": false,
  "sql": "SELECT * FROM WHERE id = 1",
  "error": "syntax error, state:1276(10102) near: =..."
}
```

## 🔧 Custom Port

```bash
./run.sh service 9000
```

## 🧪 Test the Service

```bash
./test_service.sh
```

## 💡 Usage Examples

### JavaScript/Node.js
```javascript
const response = await fetch('http://localhost:8080/validate/json', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ sql: 'SELECT * FROM users' })
});
const result = await response.json();
console.log(result.valid ? 'Valid SQL' : 'Invalid: ' + result.error);
```

### Python
```python
import requests

response = requests.post(
    'http://localhost:8080/validate/json',
    json={'sql': 'SELECT * FROM users WHERE id = 1'}
)
result = response.json()
print('Valid' if result['valid'] else f"Invalid: {result['error']}")
```

### cURL (Complex SQL)
```bash
curl -X POST -H "Content-Type: application/json" \
     -d '{"sql":"SELECT e.id, e.name, d.name FROM employees e JOIN departments d ON e.dept_id = d.id WHERE e.salary > 50000"}' \
     http://localhost:8080/validate/json
```

## 🛑 Stop the Service

Press `Ctrl+C` in the terminal where the service is running.

