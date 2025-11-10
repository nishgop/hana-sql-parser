#!/bin/bash

# Script to test all SQL patterns from the patterns directory
# Usage: ./run_pattern_tests.sh

SERVICE_URL="${HANA_VALIDATOR_URL:-http://localhost:8080}"
PATTERNS_DIR="patterns"

echo "═══════════════════════════════════════════════════════"
echo "   Testing HANA SQL Patterns"
echo "═══════════════════════════════════════════════════════"
echo "Service URL: $SERVICE_URL"
echo ""

# Check if service is running
if ! curl -s "${SERVICE_URL}/health" > /dev/null 2>&1; then
    echo "❌ Service is not running at $SERVICE_URL"
    echo "   Please start the service with: ./run.sh service"
    exit 1
fi

TOTAL_VALID=0
TOTAL_SYNTAX_ERRORS=0
TOTAL_SEMANTIC_ERRORS=0
TOTAL_TESTS=0

# Test each pattern file
for pattern_file in "$PATTERNS_DIR"/*.sql; do
    if [ ! -f "$pattern_file" ]; then
        continue
    fi
    
    filename=$(basename "$pattern_file")
    echo "📄 Testing: $filename"
    echo "───────────────────────────────────────────────────────"
    
    valid_count=0
    syntax_error_count=0
    semantic_error_count=0
    test_count=0
    
    # Read each SQL statement
    while IFS= read -r sql || [ -n "$sql" ]; do
        # Skip empty lines and comments
        if [[ -z "$sql" ]] || [[ "$sql" =~ ^[[:space:]]*-- ]]; then
            continue
        fi
        
        # Remove trailing semicolon for validation
        sql=$(echo "$sql" | sed 's/;[[:space:]]*$//')
        
        if [ -z "$sql" ]; then
            continue
        fi
        
        test_count=$((test_count + 1))
        TOTAL_TESTS=$((TOTAL_TESTS + 1))
        
        # Validate
        ENCODED_SQL=$(python3 -c "import urllib.parse, sys; print(urllib.parse.quote(sys.argv[1]))" "$sql" 2>/dev/null)
        RESPONSE=$(curl -s "${SERVICE_URL}/validate?sql=${ENCODED_SQL}")
        IS_VALID=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['valid'])" 2>/dev/null)
        
        if [ "$IS_VALID" = "True" ]; then
            echo "  ✅ $sql"
            valid_count=$((valid_count + 1))
            TOTAL_VALID=$((TOTAL_VALID + 1))
        else
            # Extract error message and error type
            ERROR_DATA=$(echo "$RESPONSE" | python3 -c "import sys, json; data=json.load(sys.stdin); err = data.get('error', None); err_type = data.get('errorType', None); print(f\"{err if err and err != 'null' else 'Unknown error'}|{err_type if err_type and err_type != 'null' else 'unknown'}\")" 2>/dev/null)
            
            if [ -z "$ERROR_DATA" ]; then
                ERROR="Unknown error (could not parse error message)"
                ERROR_TYPE="unknown"
            else
                ERROR=$(echo "$ERROR_DATA" | cut -d'|' -f1)
                ERROR_TYPE=$(echo "$ERROR_DATA" | cut -d'|' -f2)
            fi
            
            # Determine error type label
            if [ "$ERROR_TYPE" = "semantic" ]; then
                ERROR_LABEL="[SEMANTIC]"
                echo "  ❌ $sql $ERROR_LABEL"
                semantic_error_count=$((semantic_error_count + 1))
                TOTAL_SEMANTIC_ERRORS=$((TOTAL_SEMANTIC_ERRORS + 1))
            elif [ "$ERROR_TYPE" = "syntax" ]; then
                ERROR_LABEL="[SYNTAX]"
                echo "  ❌ $sql $ERROR_LABEL"
                syntax_error_count=$((syntax_error_count + 1))
                TOTAL_SYNTAX_ERRORS=$((TOTAL_SYNTAX_ERRORS + 1))
            else
                ERROR_LABEL="[UNKNOWN]"
                echo "  ❌ $sql $ERROR_LABEL"
                syntax_error_count=$((syntax_error_count + 1))
                TOTAL_SYNTAX_ERRORS=$((TOTAL_SYNTAX_ERRORS + 1))
            fi
            echo "     Error: $ERROR"
        fi
    done < "$pattern_file"
    
    TOTAL_INVALID=$((syntax_error_count + semantic_error_count))
    echo ""
    echo "  Summary: $valid_count valid, $TOTAL_INVALID invalid (out of $test_count tests)"
    if [ $TOTAL_INVALID -gt 0 ]; then
        echo "    - Syntax errors: $syntax_error_count"
        echo "    - Semantic errors: $semantic_error_count"
    fi
    echo ""
done

TOTAL_INVALID=$((TOTAL_SYNTAX_ERRORS + TOTAL_SEMANTIC_ERRORS))

echo "═══════════════════════════════════════════════════════"
echo "   Overall Summary"
echo "═══════════════════════════════════════════════════════"
echo "  Total Tests: $TOTAL_TESTS"
echo "  ✅ Valid: $TOTAL_VALID"
echo "  ❌ Invalid: $TOTAL_INVALID"
if [ $TOTAL_INVALID -gt 0 ]; then
    echo "    - 🔴 Syntax Errors (GSP): $TOTAL_SYNTAX_ERRORS"
    echo "    - 🟡 Semantic Errors (Custom): $TOTAL_SEMANTIC_ERRORS"
fi
echo "═══════════════════════════════════════════════════════"

