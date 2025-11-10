#!/bin/bash

# Simple SQL validation wrapper script
# Usage: ./validate.sh "SELECT * FROM users"

SERVICE_URL="${HANA_VALIDATOR_URL:-http://localhost:8080}"

if [ -z "$1" ]; then
    echo "Usage: ./validate.sh \"SQL QUERY\""
    echo ""
    echo "Examples:"
    echo "  ./validate.sh \"SELECT * FROM users\""
    echo "  ./validate.sh \"SELECT id, name FROM employees WHERE salary > 50000\""
    echo ""
    echo "Set HANA_VALIDATOR_URL to use a different service URL"
    exit 1
fi

SQL="$1"

# URL encode the SQL (basic encoding)
ENCODED_SQL=$(python3 -c "import urllib.parse, sys; print(urllib.parse.quote(sys.argv[1]))" "$SQL" 2>/dev/null)

if [ $? -ne 0 ]; then
    # Fallback to sed if Python not available
    ENCODED_SQL=$(echo "$SQL" | sed 's/ /%20/g; s/"/%22/g; s/#/%23/g; s/\$/%24/g; s/&/%26/g; s/+/%2B/g; s/,/%2C/g; s/:/%3A/g; s/;/%3B/g; s/=/%3D/g; s/?/%3F/g; s/@/%40/g')
fi

# Make the request
RESPONSE=$(curl -s "${SERVICE_URL}/validate?sql=${ENCODED_SQL}")

# Parse and display nicely
VALID=$(echo "$RESPONSE" | python3 -c "import sys, json; data=json.load(sys.stdin); print('VALID' if data['valid'] else 'INVALID')" 2>/dev/null)

if [ $? -eq 0 ]; then
    echo "$VALID"
    if [ "$VALID" = "INVALID" ]; then
        ERROR=$(echo "$RESPONSE" | python3 -c "import sys, json; print(json.load(sys.stdin)['error'])" 2>/dev/null)
        echo "Error: $ERROR"
    fi
else
    # Fallback if Python not available - just show raw JSON
    echo "$RESPONSE"
fi

