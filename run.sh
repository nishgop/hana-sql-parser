#!/bin/bash

# HANA SQL Parser Run Script

# Find Java - check common locations and verify it actually works
JAVA_CMD=""

# Test if a Java command actually works (not just a stub)
test_java() {
    local java_path="$1"
    if [ -f "$java_path" ] && "$java_path" -version 2>&1 | grep -q "version"; then
        return 0
    fi
    return 1
}

# Try Homebrew locations first (most reliable)
if [ -f "/opt/homebrew/opt/openjdk/bin/java" ] && test_java "/opt/homebrew/opt/openjdk/bin/java"; then
    JAVA_CMD="/opt/homebrew/opt/openjdk/bin/java"
elif [ -f "/opt/homebrew/opt/openjdk@17/bin/java" ] && test_java "/opt/homebrew/opt/openjdk@17/bin/java"; then
    JAVA_CMD="/opt/homebrew/opt/openjdk@17/bin/java"
# Try PATH java (but verify it works)
elif command -v java &> /dev/null && java -version 2>&1 | grep -q "version"; then
    JAVA_CMD="java"
# Try JAVA_HOME
elif [ -n "$JAVA_HOME" ] && [ -f "$JAVA_HOME/bin/java" ] && test_java "$JAVA_HOME/bin/java"; then
    JAVA_CMD="$JAVA_HOME/bin/java"
# Try macOS java_home utility
elif [ -f "/usr/libexec/java_home" ]; then
    JAVA_HOME_PATH=$(/usr/libexec/java_home 2>/dev/null)
    if [ -n "$JAVA_HOME_PATH" ] && [ -f "$JAVA_HOME_PATH/bin/java" ] && test_java "$JAVA_HOME_PATH/bin/java"; then
        JAVA_CMD="$JAVA_HOME_PATH/bin/java"
    fi
fi

if [ -z "$JAVA_CMD" ]; then
    echo "Error: Java is not installed or not found"
    echo ""
    echo "Please install Java using one of these methods:"
    echo "  1. Homebrew: brew install openjdk"
    echo "  2. Or set JAVA_HOME environment variable"
    echo ""
    echo "After installation, you may need to:"
    echo "  export PATH=\"/opt/homebrew/opt/openjdk/bin:\$PATH\""
    exit 1
fi

echo "Using Java: $JAVA_CMD"

# Check if the JAR exists
if [ ! -f "lib/gsqlparser-3.0.9.0.jar" ]; then
    echo "Error: GSP library not found at lib/gsqlparser-3.0.9.0.jar"
    echo "Please copy the GSP JAR file to lib/gsqlparser-3.0.9.0.jar"
    exit 1
fi

# Check if classes are compiled
if [ ! -d "target/classes" ]; then
    echo "Classes not compiled. Running mvn compile..."
    # Try to find Maven with Java in PATH
    export PATH="/opt/homebrew/opt/openjdk/bin:$PATH"
    mvn clean compile
    if [ $? -ne 0 ]; then
        echo "Compilation failed!"
        exit 1
    fi
fi

# Check if running as service
if [ "$1" = "service" ] || [ "$1" = "server" ]; then
    PORT=${2:-8080}
    echo "Starting HANA SQL Validation Service on port $PORT..."
    "$JAVA_CMD" -cp "target/classes:lib/gsqlparser-3.0.9.0.jar" com.example.hanaparser.HANASQLValidationService "$PORT"
else
    # Run the parser (CLI mode)
    "$JAVA_CMD" -cp "target/classes:lib/gsqlparser-3.0.9.0.jar" com.example.hanaparser.HANASQLParser "$@"
fi

