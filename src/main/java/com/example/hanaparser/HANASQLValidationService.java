package com.example.hanaparser;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * HTTP REST API service for HANA SQL validation
 * Provides endpoints to validate SQL queries via HTTP
 */
public class HANASQLValidationService {
    
    private final HANASQLValidator validator;
    private HttpServer server;
    private final int port;
    private final boolean enableSemanticValidation;
    
    /**
     * Creates a validation service with semantic validation enabled by default
     * @param port The port to run the service on
     */
    public HANASQLValidationService(int port) {
        this(port, true);
    }
    
    /**
     * Creates a validation service with optional semantic validation
     * @param port The port to run the service on
     * @param enableSemanticValidation Whether to enable semantic validation
     */
    public HANASQLValidationService(int port, boolean enableSemanticValidation) {
        this.validator = new HANASQLValidator(enableSemanticValidation);
        this.port = port;
        this.enableSemanticValidation = enableSemanticValidation;
    }
    
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // Health check endpoint
        server.createContext("/health", new HealthHandler());
        
        // Validation endpoint - GET with query parameter
        server.createContext("/validate", new ValidateHandler());
        
        // Validation endpoint - POST with JSON body
        server.createContext("/validate/json", new ValidateJsonHandler());
        
        // Root endpoint with API info
        server.createContext("/", new RootHandler());
        
        server.setExecutor(null); // Use default executor
        server.start();
        
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("   HANA SQL Validation Service");
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("Service running on: http://localhost:" + port);
        System.out.println();
        System.out.println("Endpoints:");
        System.out.println("  GET  /health           - Health check");
        System.out.println("  GET  /validate?sql=...  - Validate SQL (URL encoded)");
        System.out.println("  POST /validate/json    - Validate SQL (JSON body)");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  curl 'http://localhost:" + port + "/validate?sql=SELECT%20*%20FROM%20users'");
        System.out.println("  curl -X POST -H 'Content-Type: application/json' \\");
        System.out.println("       -d '{\"sql\":\"SELECT * FROM users\"}' \\");
        System.out.println("       http://localhost:" + port + "/validate/json");
        System.out.println("═══════════════════════════════════════════════════════");
    }
    
    public void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("Service stopped.");
        }
    }
    
    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
    
    private class HealthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "{\"status\":\"ok\"}");
                return;
            }
            
            String response = "{\"status\":\"healthy\",\"service\":\"HANA SQL Validator\"}";
            sendResponse(exchange, 200, response);
        }
    }
    
    private class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "{\"status\":\"ok\"}");
                return;
            }
            
            String response = "{\"service\":\"HANA SQL Validation Service\"," +
                             "\"version\":\"1.0\"," +
                             "\"endpoints\":{" +
                             "\"health\":\"GET /health\"," +
                             "\"validate\":\"GET /validate?sql=<encoded_sql> or POST /validate/json\"" +
                             "}}";
            sendResponse(exchange, 200, response);
        }
    }
    
    private class ValidateHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "{\"status\":\"ok\"}");
                return;
            }
            
            if (!"GET".equals(exchange.getRequestMethod())) {
                String response = String.format(
                    "{\"valid\":false,\"sql\":\"\",\"error\":%s}",
                    escapeJson("Method not allowed. Use GET.")
                );
                sendResponse(exchange, 405, response);
                return;
            }
            
            String query = exchange.getRequestURI().getQuery();
            if (query == null || !query.startsWith("sql=")) {
                String response = String.format(
                    "{\"valid\":false,\"sql\":\"\",\"error\":%s}",
                    escapeJson("Missing 'sql' query parameter. Expected: /validate?sql=<encoded_sql>")
                );
                sendResponse(exchange, 400, response);
                return;
            }
            
            try {
                String encodedSql = query.substring(4);
                String sql;
                try {
                    sql = URLDecoder.decode(encodedSql, StandardCharsets.UTF_8.name());
                } catch (IllegalArgumentException e) {
                    // URL decoding failed - likely due to malformed URL encoding
                    String errorMsg = "Invalid URL encoding in SQL parameter. Please properly encode special characters (e.g., use %40 for @, %27 for single quote, %25 for %). Error: " + e.getMessage();
                    String response = String.format(
                        "{\"valid\":false,\"sql\":\"\",\"error\":%s}",
                        escapeJson(errorMsg)
                    );
                    sendResponse(exchange, 400, response);
                    return;
                }
                
                HANASQLValidator.ValidationResult result = validator.validate(sql);
                
                String errorMsg = result.getErrorMessage();
                // Ensure error message is never empty for invalid SQL
                if (!result.isValid() && (errorMsg == null || errorMsg.trim().isEmpty())) {
                    errorMsg = "SQL validation failed. Please check your SQL syntax.";
                }
                
                String errorTypeStr = result.isValid() ? "null" : 
                    (result.isSemanticError() ? "\"semantic\"" : "\"syntax\"");
                
                String response = String.format(
                    "{\"valid\":%s,\"sql\":%s,\"error\":%s,\"errorType\":%s}",
                    result.isValid(),
                    escapeJson(sql),
                    (result.isValid() || errorMsg == null) ? "null" : escapeJson(errorMsg),
                    errorTypeStr
                );
                
                sendResponse(exchange, 200, response);
            } catch (Exception e) {
                sendResponse(exchange, 500, "{\"valid\":false,\"sql\":\"\",\"error\":\"" + escapeJson("Internal server error: " + e.getMessage()) + "\"}");
            }
        }
    }
    
    private class ValidateJsonHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "{\"status\":\"ok\"}");
                return;
            }
            
            if (!"POST".equals(exchange.getRequestMethod())) {
                String response = String.format(
                    "{\"valid\":false,\"sql\":\"\",\"error\":%s}",
                    escapeJson("Method not allowed. Use POST.")
                );
                sendResponse(exchange, 405, response);
                return;
            }
            
            try {
                // Read request body
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                
                // Simple JSON parsing (for basic use case)
                String sql = extractSqlFromJson(body);
                
                if (sql == null || sql.isEmpty()) {
                    String response = String.format(
                        "{\"valid\":false,\"sql\":\"\",\"error\":%s}",
                        escapeJson("Missing or invalid 'sql' field in JSON body. Expected: {\"sql\":\"SELECT ...\"}")
                    );
                    sendResponse(exchange, 400, response);
                    return;
                }
                
                HANASQLValidator.ValidationResult result = validator.validate(sql);
                
                String errorMsg = result.getErrorMessage();
                // Ensure error message is never empty for invalid SQL
                if (!result.isValid() && (errorMsg == null || errorMsg.trim().isEmpty())) {
                    errorMsg = "SQL validation failed. Please check your SQL syntax.";
                }
                
                String errorTypeStr = result.isValid() ? "null" : 
                    (result.isSemanticError() ? "\"semantic\"" : "\"syntax\"");
                
                String response = String.format(
                    "{\"valid\":%s,\"sql\":%s,\"error\":%s,\"errorType\":%s}",
                    result.isValid(),
                    escapeJson(sql),
                    (result.isValid() || errorMsg == null) ? "null" : escapeJson(errorMsg),
                    errorTypeStr
                );
                
                sendResponse(exchange, 200, response);
            } catch (Exception e) {
                sendResponse(exchange, 500, "{\"valid\":false,\"sql\":\"\",\"error\":\"" + escapeJson("Internal server error: " + e.getMessage()) + "\"}");
            }
        }
        
        private String extractSqlFromJson(String json) {
            // Simple JSON parsing - extract sql field value
            // For production, use a proper JSON library
            try {
                int sqlIndex = json.indexOf("\"sql\"");
                if (sqlIndex == -1) {
                    sqlIndex = json.indexOf("'sql'");
                }
                if (sqlIndex == -1) return null;
                
                int colonIndex = json.indexOf(":", sqlIndex);
                if (colonIndex == -1) return null;
                
                int startQuote = json.indexOf("\"", colonIndex);
                if (startQuote == -1) {
                    startQuote = json.indexOf("'", colonIndex);
                    if (startQuote == -1) return null;
                    int endQuote = json.indexOf("'", startQuote + 1);
                    if (endQuote == -1) return null;
                    return json.substring(startQuote + 1, endQuote);
                } else {
                    int endQuote = json.indexOf("\"", startQuote + 1);
                    if (endQuote == -1) return null;
                    return json.substring(startQuote + 1, endQuote);
                }
            } catch (Exception e) {
                return null;
            }
        }
    }
    
    private String escapeJson(String str) {
        if (str == null) return "null";
        return "\"" + str.replace("\\", "\\\\")
                        .replace("\"", "\\\"")
                        .replace("\n", "\\n")
                        .replace("\r", "\\r")
                        .replace("\t", "\\t") + "\"";
    }
    
    public static void main(String[] args) {
        int port = 8080;
        boolean enableSemantic = true;
        
        // Parse arguments
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--no-semantic") || args[i].equals("-ns")) {
                enableSemantic = false;
            } else {
                try {
                    port = Integer.parseInt(args[i]);
                } catch (NumberFormatException e) {
                    System.err.println("Invalid port number: " + args[i]);
                    System.err.println("Usage: java HANASQLValidationService [port] [--no-semantic|-ns]");
                    System.exit(1);
                }
            }
        }
        
        HANASQLValidationService service = new HANASQLValidationService(port, enableSemantic);
        try {
            service.start();
            System.out.println("HANA SQL Validation Service started on port " + port);
            System.out.println("Semantic validation: " + (enableSemantic ? "ENABLED" : "DISABLED"));
            System.out.println("Endpoints:");
            System.out.println("  GET  /validate?sql=<encoded_sql>");
            System.out.println("  POST /validate/json (body: {\"sql\":\"...\"})");
            System.out.println("  GET  /health");
            System.out.println();
            
            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nShutting down service...");
                service.stop();
            }));
            
            // Keep the service running
            System.out.println("Press Ctrl+C to stop the service...");
            Thread.currentThread().join();
        } catch (Exception e) {
            System.err.println("Failed to start service: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

