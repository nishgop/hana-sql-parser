#!/bin/bash

# Test script for HANA SQL Validation Service

echo "Testing HANA SQL Validation Service..."
echo ""

# Test 1: Health check
echo "1. Testing health endpoint:"
curl -s http://localhost:8080/health | python3 -m json.tool || echo "Service not running"
echo ""

# Test 2: Validate valid SQL via GET
echo "2. Testing validation with valid SQL (GET):"
curl -s "http://localhost:8080/validate?sql=SELECT%20*%20FROM%20users%20WHERE%20id%20%3D%201" | python3 -m json.tool || echo "Service not running"
echo ""

# Test 3: Validate invalid SQL via GET
echo "3. Testing validation with invalid SQL (GET):"
curl -s "http://localhost:8080/validate?sql=SELECT%20*%20FROM%20WHERE%20id%20%3D%201" | python3 -m json.tool || echo "Service not running"
echo ""

# Test 4: Validate SQL via POST JSON
echo "4. Testing validation with POST JSON:"
curl -s -X POST -H "Content-Type: application/json" \
     -d '{"sql":"SELECT employee_id, name FROM employees WHERE salary > 50000"}' \
     http://localhost:8080/validate/json | python3 -m json.tool || echo "Service not running"
echo ""

echo "Tests completed!"

