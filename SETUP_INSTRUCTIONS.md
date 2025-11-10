# Setup Instructions

## Quick Setup

1. **Copy the GSP JAR file to the lib directory:**
   ```bash
   mkdir -p lib
   cp /path/to/gudusoft.gsqlparser.trail.3.0.9.0/lib/original-gsqlparser-3.0.9.0.jar lib/gsqlparser-3.0.9.0.jar
   ```

2. **Build the project:**
   ```bash
   mvn clean compile
   ```

3. **Run the parser:**
   ```bash
   ./run.sh "SELECT * FROM users WHERE id = 1"
   ```

## Library Installation

The General SQL Parser (GSP) library is not available in public Maven repositories. You need to:

1. Download the GSP library from the official website
2. Extract the JAR file from the distribution
3. Copy it to the `lib/` directory in this project

The expected path is: `lib/gsqlparser-3.0.9.0.jar`

## Notes

- The `lib/` directory is excluded from git (see `.gitignore`)
- The library is used via system scope dependency in Maven
- For production use, consider installing the library to your local Maven repository

