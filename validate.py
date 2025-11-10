#!/usr/bin/env python3
"""
Simple CLI tool for validating HANA SQL queries
Usage: python3 validate.py "SELECT * FROM users"
"""

import sys
import urllib.parse
import json

# Try to use urllib (built-in) first, fallback to requests if available
try:
    from urllib.request import urlopen, Request
    USE_URLLIB = True
except ImportError:
    try:
        import requests
        USE_URLLIB = False
    except ImportError:
        print("Error: Need either urllib (built-in) or requests library")
        sys.exit(1)

SERVICE_URL = "http://localhost:8080"

def validate_sql(sql, service_url=SERVICE_URL):
    """Validate SQL query via the REST API"""
    try:
        encoded_sql = urllib.parse.quote(sql)
        url = f"{service_url}/validate?sql={encoded_sql}"
        
        if USE_URLLIB:
            req = Request(url)
            with urlopen(req, timeout=5) as response:
                data = response.read().decode('utf-8')
                result = json.loads(data)
                return result
        else:
            response = requests.get(url, timeout=5)
            response.raise_for_status()
            return response.json()
    except Exception as e:
        return {"error": f"Failed to connect to service: {e}", "valid": False}

def main():
    if len(sys.argv) < 2:
        print("Usage: python3 validate.py \"SQL QUERY\"")
        print("\nExamples:")
        print('  python3 validate.py "SELECT * FROM users"')
        print('  python3 validate.py "SELECT id, name FROM employees WHERE salary > 50000"')
        sys.exit(1)
    
    sql = " ".join(sys.argv[1:])
    result = validate_sql(sql)
    
    if result.get("valid"):
        print("✅ VALID")
    else:
        print("❌ INVALID")
        if result.get("error"):
            print(f"Error: {result['error']}")
    
    # Return exit code based on validity
    sys.exit(0 if result.get("valid") else 1)

if __name__ == "__main__":
    main()

