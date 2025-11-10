package com.example.hanaparser;

import gudusoft.gsqlparser.EDbVendor;
import gudusoft.gsqlparser.TGSqlParser;

/**
 * HANA SQL Validator - Performs syntax validation using GSP library
 * 
 * This class focuses on syntax validation only. For semantic validation
 * (custom business logic rules), use HANASQLSemanticValidator separately.
 */
public class HANASQLValidator {
    
    private final TGSqlParser parser;
    private final boolean enableSemanticValidation;
    private HANASQLSemanticValidator semanticValidator;
    
    /**
     * Creates a validator with semantic validation enabled by default
     */
    public HANASQLValidator() {
        this(true);
    }
    
    /**
     * Creates a validator with optional semantic validation
     * @param enableSemanticValidation Whether to perform semantic validation
     */
    public HANASQLValidator(boolean enableSemanticValidation) {
        this.parser = new TGSqlParser(EDbVendor.dbvhana);
        this.enableSemanticValidation = enableSemanticValidation;
        if (enableSemanticValidation) {
            this.semanticValidator = new HANASQLSemanticValidator(parser);
        }
    }
    
    /**
     * Validates a HANA SQL statement
     * 
     * @param sql The SQL statement to validate
     * @return ValidationResult containing validity status and error information
     */
    public ValidationResult validate(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return new ValidationResult(false, "SQL statement is null or empty");
        }
        
        parser.sqltext = sql;
        int parseResult = parser.parse();
        
        if (parseResult != 0) {
            String errorMessage = parser.getErrormessage();
            // Check if error message is null or empty
            if (errorMessage == null || errorMessage.trim().isEmpty()) {
                errorMessage = "SQL parsing failed. Please check your SQL syntax.";
            }
            // Enhance error messages for common issues
            String enhancedError = enhanceErrorMessage(sql, errorMessage);
            // Ensure we always have a non-empty error message
            if (enhancedError == null || enhancedError.trim().isEmpty()) {
                enhancedError = errorMessage;
            }
            return new ValidationResult(false, enhancedError);
        }
        
        // Perform semantic validation if enabled
        if (enableSemanticValidation && semanticValidator != null) {
            String semanticError = semanticValidator.validate();
            if (semanticError != null) {
                return new ValidationResult(false, semanticError, HANASQLValidator.ErrorType.SEMANTIC);
            }
        }
        
        return new ValidationResult(true, null);
    }
    
    /**
     * Gets the underlying GSP parser (for advanced use cases)
     * @return The TGSqlParser instance
     */
    public TGSqlParser getParser() {
        return parser;
    }
    
    /**
     * Gets the semantic validator (if enabled)
     * @return The semantic validator instance, or null if disabled
     */
    public HANASQLSemanticValidator getSemanticValidator() {
        return semanticValidator;
    }
    
    /**
     * Enhances error messages to be more user-friendly
     * @param sql The original SQL statement
     * @param originalError The original error message from parser
     * @return Enhanced error message
     */
    private String enhanceErrorMessage(String sql, String originalError) {
        if (originalError == null || originalError.trim().isEmpty()) {
            return "SQL syntax error detected. Please check your SQL statement.";
        }
        
        String sqlUpper = sql.toUpperCase().trim();
        String enhanced = originalError;
        
        // Check for missing table name after FROM
        if (sqlUpper.endsWith("FROM") || sqlUpper.matches(".*\\bFROM\\s+WHERE.*")) {
            enhanced = "Missing table name after FROM clause. Expected: SELECT ... FROM table_name ...";
        }
        // Check for missing SELECT columns (SELECT FROM without columns)
        else if (sqlUpper.startsWith("SELECT") && sqlUpper.contains("FROM") && 
                 sqlUpper.substring(6, sqlUpper.indexOf("FROM")).trim().isEmpty()) {
            enhanced = "Missing column list in SELECT statement. Expected: SELECT column1, column2 FROM ...";
        }
        // Check for missing WHERE condition
        else if (sqlUpper.endsWith("WHERE") || sqlUpper.matches(".*\\bWHERE\\s+(AND|OR)\\b.*")) {
            enhanced = "Missing condition in WHERE clause. Expected: WHERE column = value";
        }
        // Check for missing JOIN table
        else if (sqlUpper.endsWith("JOIN") || sqlUpper.matches(".*\\b(INNER|LEFT|RIGHT|FULL)\\s+JOIN\\s*$")) {
            enhanced = "Missing table name after JOIN keyword. Expected: ... JOIN table_name ON ...";
        }
        // Check for missing GROUP BY columns
        else if (sqlUpper.endsWith("GROUP BY") || sqlUpper.endsWith("GROUP BY ")) {
            enhanced = "Missing column list in GROUP BY clause. Expected: GROUP BY column1, column2";
        }
        // Check for missing ORDER BY columns
        else if (sqlUpper.endsWith("ORDER BY") || sqlUpper.endsWith("ORDER BY ")) {
            enhanced = "Missing column list in ORDER BY clause. Expected: ORDER BY column1, column2";
        }
        // Check for missing VALUES in INSERT
        else if (sqlUpper.matches(".*\\bINSERT\\s+INTO\\s+\\w+\\s*\\([^)]+\\)\\s*$")) {
            enhanced = "Missing VALUES clause in INSERT statement. Expected: INSERT INTO ... VALUES (...)";
        }
        // Check for missing SET in UPDATE
        else if (sqlUpper.matches(".*\\bUPDATE\\s+\\w+\\s+WHERE.*") && !sqlUpper.contains("SET")) {
            enhanced = "Missing SET clause in UPDATE statement. Expected: UPDATE table SET column = value WHERE ...";
        }
        // Check for common "end of input" errors with better context
        else if (originalError.contains("end of input") || originalError.contains("near:")) {
            // Try to provide context based on the SQL structure
            int fromIdx = sqlUpper.lastIndexOf("FROM");
            int whereIdx = sqlUpper.indexOf("WHERE");
            int groupByIdx = sqlUpper.indexOf("GROUP BY");
            int orderByIdx = sqlUpper.indexOf("ORDER BY");
            
            // Check if FROM is the last keyword (missing table name)
            if (fromIdx >= 0) {
                int lastKeywordPos = fromIdx + 4; // Position after "FROM"
                if (whereIdx > 0 && whereIdx < lastKeywordPos) lastKeywordPos = whereIdx + 5;
                if (groupByIdx > 0 && groupByIdx < lastKeywordPos) lastKeywordPos = groupByIdx + 8;
                if (orderByIdx > 0 && orderByIdx < lastKeywordPos) lastKeywordPos = orderByIdx + 8;
                
                // If FROM is near the end and no table name follows
                if (fromIdx >= 0 && sqlUpper.length() - lastKeywordPos < 3) {
                    String afterFrom = sqlUpper.substring(fromIdx + 4).trim();
                    if (afterFrom.isEmpty() || afterFrom.startsWith("WHERE") || afterFrom.startsWith("GROUP") || afterFrom.startsWith("ORDER")) {
                        enhanced = "Missing table name after FROM clause. Expected: SELECT ... FROM table_name ...";
                    }
                }
            }
            
            // Check if WHERE is missing condition
            if (whereIdx >= 0 && sqlUpper.length() - (whereIdx + 5) < 3) {
                enhanced = "Missing condition in WHERE clause. Expected: WHERE column = value";
            }
        }
        
        // Clean up redundant error messages
        if (enhanced.contains("no_root_node")) {
            // Remove the technical no_root_node error, keep the meaningful part
            enhanced = enhanced.replaceAll("no_root_node\\(-1000\\).*?near:.*", "").trim();
            if (enhanced.isEmpty()) {
                enhanced = "SQL syntax error: " + originalError;
            }
        }
        
        return enhanced;
    }
    
    /**
     * Error type enumeration
     */
    public enum ErrorType {
        SYNTAX,      // Syntax error from GSP parser
        SEMANTIC,    // Semantic error from custom validation rules
        NONE         // No error (valid SQL)
    }
    
    /**
     * Result class for SQL validation
     */
    public static class ValidationResult {
        private final boolean isValid;
        private final String errorMessage;
        private final HANASQLValidator.ErrorType errorType;
        
        public ValidationResult(boolean isValid, String errorMessage) {
            this(isValid, errorMessage, isValid ? HANASQLValidator.ErrorType.NONE : HANASQLValidator.ErrorType.SYNTAX);
        }
        
        public ValidationResult(boolean isValid, String errorMessage, HANASQLValidator.ErrorType errorType) {
            this.isValid = isValid;
            this.errorMessage = errorMessage;
            this.errorType = errorType;
        }
        
        public boolean isValid() {
            return isValid;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public HANASQLValidator.ErrorType getErrorType() {
            return errorType;
        }
        
        public boolean isSyntaxError() {
            return errorType == HANASQLValidator.ErrorType.SYNTAX;
        }
        
        public boolean isSemanticError() {
            return errorType == HANASQLValidator.ErrorType.SEMANTIC;
        }
        
        @Override
        public String toString() {
            if (isValid) {
                return "✅ SQL is VALID";
            } else {
                String errorLabel = errorType == ErrorType.SEMANTIC ? "Semantic Error" : "Syntax Error";
                return "❌ SQL is INVALID (" + errorLabel + ")\n   Error: " + errorMessage;
            }
        }
    }
}

