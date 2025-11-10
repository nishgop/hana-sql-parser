#!/bin/bash

# Script to test HANA SQL patterns from the repository
# Usage: ./test_patterns.sh [pattern_file]

PATTERN_FILE="${1:-HANA_SQL_PATTERNS.md}"
SERVICE_URL="${HANA_VALIDATOR_URL:-http://localhost:8080}"

if [ ! -f "$PATTERN_FILE" ]; then
    echo "Error: Pattern file not found: $PATTERN_FILE"
    exit 1
fi

echo "Testing HANA SQL Patterns from $PATTERN_FILE"
echo "Service URL: $SERVICE_URL"
echo ""

# Extract SQL patterns from markdown (look for code blocks)
PATTERNS=$(grep -A 1000 "^## " "$PATTERN_FILE" | grep -E "^```sql" -A 1 | grep -v "^```" | grep -v "^--" | grep -v "^$" | head -50)

VALID_COUNT=0
INVALID_COUNT=0
TOTAL_COUNT=0

# Test each pattern
while IFS= read -r sql; do
    if [ -z "$sql" ] || [ "$sql" = "---" ]; then
        continue
    fi
    
    TOTAL_COUNT=$((TOTAL_COUNT + 1))
    
    # URL encode
    ENCODED_SQL=$(python3 -c "import urllib.parse, sys; print(urllib.parse.quote(sys.argv[1]))" "$sql" 2>/dev/null)
    
    # Test validation
    RESPONSE=$(curl -s "${SERVICE_URL}/validate?sql=${ENCODED_SQL}")
    VALID=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['valid'])" 2>/dev/null)
    
    if [ "$VALID" = "True" ]; then
        echo "✅ VALID: $sql"
        VALID_COUNT=$((VALID_COUNT + 1))
    else
        echo "❌ INVALID: $sql"
        INVALID_COUNT=$((INVALID_COUNT + 1))
    fi
    
    # Limit to first 20 for demo
    if [ $TOTAL_COUNT -ge 20 ]; then
        break
    fi
done <<< "$PATTERNS"

echo ""
echo "Summary:"
echo "  Total tested: $TOTAL_COUNT"
echo "  Valid: $VALID_COUNT"
echo "  Invalid: $INVALID_COUNT"

