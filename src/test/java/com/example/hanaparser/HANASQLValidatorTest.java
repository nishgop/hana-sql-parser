package com.example.hanaparser;

/**
 * Simple test class to verify HANA SQL validation
 */
public class HANASQLValidatorTest {
    
    public static void main(String[] args) {
        System.out.println("Testing HANA SQL Validator...\n");
        
        // Test with semantic validation enabled (default)
        System.out.println("=== WITH Semantic Validation ===");
        HANASQLValidator validator1 = new HANASQLValidator(true);
        
        // Test valid SQL
        System.out.println("Test 1: Valid SELECT statement");
        HANASQLValidator.ValidationResult result1 = validator1.validate("SELECT * FROM users WHERE id = 1");
        System.out.println(result1);
        System.out.println();
        
        // Test invalid SQL (syntax error)
        System.out.println("Test 2: Invalid SQL (missing table name)");
        HANASQLValidator.ValidationResult result2 = validator1.validate("SELECT * FROM");
        System.out.println(result2);
        System.out.println();
        
        // Test semantic validation - aggregate without GROUP BY
        System.out.println("Test 3: Semantic validation - aggregate without GROUP BY");
        HANASQLValidator.ValidationResult result3 = validator1.validate("SELECT id, sum(amount) FROM users");
        System.out.println(result3);
        System.out.println();
        
        // Test without semantic validation
        System.out.println("=== WITHOUT Semantic Validation ===");
        HANASQLValidator validator2 = new HANASQLValidator(false);
        
        System.out.println("Test 4: Same SQL without semantic validation");
        HANASQLValidator.ValidationResult result4 = validator2.validate("SELECT id, sum(amount) FROM users");
        System.out.println(result4);
        System.out.println();
        
        // Test another valid SQL
        System.out.println("Test 5: Valid INSERT statement");
        HANASQLValidator.ValidationResult result5 = validator1.validate("INSERT INTO users (id, name) VALUES (1, 'John')");
        System.out.println(result5);
        System.out.println();
        
        System.out.println("Tests completed!");
    }
}

