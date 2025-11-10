# HANA SQL Parser

A Java-based SQL parser for validating SAP HANA SQL statements using the General SQL Parser (GSP) library.

## Features

- ✅ Validates HANA SQL syntax
- ❌ Reports parsing errors with detailed messages
- 🔧 Command-line and interactive modes
- 📝 Supports multi-line SQL statements

## Prerequisites

- Java 8 or higher
- Maven 3.6 or higher

### Installation (macOS)

If you don't have Java and Maven installed, install them via Homebrew:

```bash
brew install openjdk maven
```

After installation, verify:

```bash
java -version
mvn -version
```

## Setup

1. **Install the GSP Library**

   The GSP library needs to be installed locally. If you have the GSP JAR file:
   
   ```bash
   # Copy the JAR to the lib directory
   mkdir -p lib
   cp /path/to/original-gsqlparser-3.0.9.0.jar lib/gsqlparser-3.0.9.0.jar
   ```

2. **Build the project:**
   ```bash
   mvn clean compile
   ```

3. **Run the parser:**
   
   Using the run script (easiest):
   ```bash
   ./run.sh
   ```
   
   Or with a SQL statement as argument:
   ```bash
   ./run.sh "SELECT * FROM users WHERE id = 1"
   ```
   
   Using Java directly:
   ```bash
   java -cp "target/classes:lib/gsqlparser-3.0.9.0.jar" com.example.hanaparser.HANASQLParser
   ```
   
   Or with a SQL statement as argument:
   ```bash
   java -cp "target/classes:lib/gsqlparser-3.0.9.0.jar" com.example.hanaparser.HANASQLParser "SELECT * FROM users WHERE id = 1"
   ```

## Usage

### Quick Validation (Easiest)

**Using the simple wrapper script:**
```bash
./validate.sh "SELECT * FROM users WHERE id = 1"
```

**Using Python:**
```bash
python3 validate.py "SELECT * FROM users WHERE id = 1"
```

**Using Node.js:**
```bash
node validate.js "SELECT * FROM users WHERE id = 1"
```

These scripts handle URL encoding automatically - just paste your SQL!

### HTTP REST API Service (Recommended)

Start the validation service:

```bash
# Start on default port 8080 with semantic validation enabled
./run.sh service

# Start on custom port
./run.sh service 9000

# Start without semantic validation (syntax only)
java -cp "target/classes:lib/gsqlparser-3.0.9.0.jar" \
     com.example.hanaparser.HANASQLValidationService 8080 --no-semantic
```

**Note:** Semantic validation includes custom business logic rules (e.g., requiring GROUP BY with aggregate functions). You can disable it to only perform syntax validation.

The service provides REST API endpoints:

**Health Check:**
```bash
curl http://localhost:8080/health
```

**Validate SQL via GET:**
```bash
curl "http://localhost:8080/validate?sql=SELECT%20*%20FROM%20users"
```

**Validate SQL via POST (JSON):**
```bash
curl -X POST -H "Content-Type: application/json" \
     -d '{"sql":"SELECT * FROM users WHERE id = 1"}' \
     http://localhost:8080/validate/json
```

**Response Format:**
```json
{
  "valid": true,
  "sql": "SELECT * FROM users",
  "error": null
}
```

Or for invalid SQL:
```json
{
  "valid": false,
  "sql": "SELECT * FROM WHERE id = 1",
  "error": "syntax error, state:1276(10102) near: =..."
}
```

### CLI Mode

**Interactive Mode:**

Run without arguments to enter interactive mode:

```bash
./run.sh
```

Then enter SQL statements to validate:

```
SQL> SELECT * FROM users WHERE id = 1;
```

**Command-Line Mode:**

Provide SQL as command-line arguments:

```bash
./run.sh "SELECT * FROM users WHERE id = 1"
```

## Examples

### Valid SQL
```
SQL> SELECT * FROM employees WHERE salary > 50000;
✅ SQL is VALID
```

### Invalid SQL
```
SQL> SELECT * FROM WHERE id = 1;
❌ SQL is INVALID
   Error: [Parse error details from GSP]
```

## API Usage

You can also use the `HANASQLValidator` class programmatically:

```java
import com.example.hanaparser.HANASQLValidator;
import com.example.hanaparser.HANASQLValidator.ValidationResult;

HANASQLValidator validator = new HANASQLValidator();
ValidationResult result = validator.validate("SELECT * FROM users");

if (result.isValid()) {
    System.out.println("SQL is valid!");
} else {
    System.out.println("Error: " + result.getErrorMessage());
}
```

## Dependencies

- **General SQL Parser (GSP)**: Version 3.0.9.0
  - GroupId: `gudusoft`
  - ArtifactId: `gsqlparser`

## SQL Patterns Repository

A comprehensive collection of HANA SQL patterns is available:

- **`HANA_SQL_PATTERNS.md`** - Complete pattern reference with examples
- **`patterns/`** - Directory with SQL pattern files organized by category
  - `valid_select.sql` - Basic SELECT patterns
  - `valid_where.sql` - WHERE clause patterns
  - `valid_group_by.sql` - GROUP BY patterns
  - `valid_joins.sql` - JOIN patterns
  - `valid_aggregates.sql` - Aggregate functions
  - `valid_window_functions.sql` - Window functions
  - `valid_functions.sql` - SQL functions
  - `valid_ctes.sql` - Common Table Expressions
  - `invalid_aggregates.sql` - Invalid patterns (for testing)

### Test Patterns

Test all patterns against the validation service:

```bash
# Start service
./run.sh service

# In another terminal, run pattern tests
./run_pattern_tests.sh
```

## Project Structure

```
Parser/
├── pom.xml
├── README.md
├── HANA_SQL_PATTERNS.md           # Complete SQL patterns reference
├── run.sh                          # Run script (CLI or service mode)
├── run_pattern_tests.sh            # Test all SQL patterns
├── test_service.sh                 # Test script for service
├── validate.sh                      # Quick validation wrapper
├── validate.py                     # Python validation script
├── validate.js                     # Node.js validation script
├── patterns/                        # SQL pattern files
│   ├── README.md
│   ├── valid_*.sql
│   └── invalid_*.sql
├── lib/
│   └── gsqlparser-3.0.9.0.jar     # GSP library (not in git)
└── src/
    └── main/
        └── java/
            └── com/
                └── example/
                    └── hanaparser/
                        ├── HANASQLParser.java          # CLI entry point
                        ├── HANASQLValidator.java       # Validation logic
                        └── HANASQLValidationService.java # HTTP REST API service
```

## License

This project uses the General SQL Parser library. Please refer to the GSP license terms for usage restrictions.

