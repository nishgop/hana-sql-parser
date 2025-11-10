package com.example.hanaparser;

import java.util.Scanner;

/**
 * Main class for HANA SQL Parser
 * Provides command-line interface to validate HANA SQL statements
 */
public class HANASQLParser {
    
    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("        HANA SQL Parser - Validation Tool");
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println();
        
        HANASQLValidator validator = new HANASQLValidator();
        
        // If SQL is provided as command-line argument, validate it
        if (args.length > 0) {
            String sql = String.join(" ", args);
            validateAndPrint(validator, sql);
            return;
        }
        
        // Interactive mode
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter HANA SQL statements to validate (type 'exit' to quit):");
        System.out.println();
        
        while (true) {
            System.out.print("SQL> ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                continue;
            }
            
            if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                System.out.println("Goodbye!");
                break;
            }
            
            // Handle multi-line SQL (until empty line or semicolon)
            StringBuilder sql = new StringBuilder(input);
            while (!input.endsWith(";") && scanner.hasNextLine()) {
                String nextLine = scanner.nextLine().trim();
                if (nextLine.isEmpty()) {
                    break;
                }
                sql.append(" ").append(nextLine);
                if (nextLine.endsWith(";")) {
                    break;
                }
            }
            
            String sqlStatement = sql.toString();
            if (!sqlStatement.endsWith(";")) {
                sqlStatement += ";";
            }
            
            validateAndPrint(validator, sqlStatement);
            System.out.println();
        }
        
        scanner.close();
    }
    
    private static void validateAndPrint(HANASQLValidator validator, String sql) {
        System.out.println();
        System.out.println("───────────────────────────────────────────────────────");
        System.out.println("SQL Statement:");
        System.out.println(sql);
        System.out.println("───────────────────────────────────────────────────────");
        
        HANASQLValidator.ValidationResult result = validator.validate(sql);
        System.out.println(result.toString());
        
        if (!result.isValid()) {
            System.out.println();
            System.out.println("Error Details:");
            System.out.println("  " + result.getErrorMessage());
        }
    }
}

