package com.cropprediction.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Enhanced API utility class with better error handling and async support
 */
public class EnhancedAPIUtils {
    
    private static final String BASE_URL = "http://127.0.0.1:5000";
    private static final int CONNECTION_TIMEOUT = 10000; // 10 seconds
    private static final int READ_TIMEOUT = 30000; // 30 seconds
    
    /**
     * Make a GET request to the specified endpoint with enhanced error handling
     */
    public static String get(String endpoint) throws IOException {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        // Configure connection
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "CropPredictionApp/1.0");
        connection.setConnectTimeout(CONNECTION_TIMEOUT);
        connection.setReadTimeout(READ_TIMEOUT);
        
        int responseCode = connection.getResponseCode();
        
        // Read response
        BufferedReader reader;
        if (responseCode >= 200 && responseCode < 300) {
            reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        } else {
            reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
        }
        
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        
        if (responseCode >= 200 && responseCode < 300) {
            return response.toString();
        } else {
            throw new IOException("HTTP " + responseCode + ": " + response.toString());
        }
    }
    
    /**
     * Make a POST request to the specified endpoint with enhanced error handling
     */
    public static String post(String endpoint, String jsonData) throws IOException {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        // Configure connection
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "CropPredictionApp/1.0");
        connection.setDoOutput(true);
        connection.setConnectTimeout(CONNECTION_TIMEOUT);
        connection.setReadTimeout(READ_TIMEOUT);
        
        // Send JSON data
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = jsonData.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
            os.flush();
        }
        
        int responseCode = connection.getResponseCode();
        
        // Read response
        BufferedReader reader;
        if (responseCode >= 200 && responseCode < 300) {
            reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        } else {
            reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
        }
        
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        
        if (responseCode >= 200 && responseCode < 300) {
            return response.toString();
        } else {
            throw new IOException("HTTP " + responseCode + ": " + response.toString());
        }
    }
    
    /**
     * Predict crop risk with enhanced data validation
     */
    public static String predictRisk(Map<String, Object> data) throws IOException {
        // Validate required fields
        validateRiskData(data);
        String jsonData = mapToJson(data);
        return post("/predict_risk", jsonData);
    }
    
    /**
     * Predict crop yield with enhanced data validation
     */
    public static String predictYield(Map<String, Object> data) throws IOException {
        // Validate required fields
        validateYieldData(data);
        String jsonData = mapToJson(data);
        return post("/predict_yield", jsonData);
    }
    
    /**
     * Predict insurance claim with enhanced data validation
     */
    public static String predictClaim(Map<String, Object> data) throws IOException {
        // Validate required fields
        validateClaimData(data);
        String jsonData = mapToJson(data);
        return post("/predict_claim", jsonData);
    }
    
    /**
     * Send chat message with enhanced error handling
     */
    public static String sendChatMessage(String message, Integer userId) throws IOException {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("message", message.trim());
        if (userId != null) {
            data.put("user_id", userId);
        }
        String jsonData = mapToJson(data);
        return post("/chat", jsonData);
    }
    
    /**
     * Get all users
     */
    public static String getUsers() throws IOException {
        return get("/users");
    }
    
    /**
     * Create a new user
     */
    public static String createUser(Map<String, Object> userData) throws IOException {
        validateUserData(userData);
        String jsonData = mapToJson(userData);
        return post("/users", jsonData);
    }
    
    /**
     * Check API health with timeout
     */
    public static String healthCheck() throws IOException {
        return get("/health");
    }
    
    /**
     * Validate risk prediction data
     */
    private static void validateRiskData(Map<String, Object> data) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null");
        }
        
        String[] requiredFields = {"crop_name", "soil_type", "rainfall", "temperature", "humidity", "ph_level"};
        for (String field : requiredFields) {
            if (!data.containsKey(field) || data.get(field) == null) {
                throw new IllegalArgumentException("Required field missing: " + field);
            }
        }
        
        // Validate numeric ranges
        validateNumericRange(data, "rainfall", 0, 2000);
        validateNumericRange(data, "temperature", -50, 60);
        validateNumericRange(data, "humidity", 0, 100);
        validateNumericRange(data, "ph_level", 0, 14);
    }
    
    /**
     * Validate yield prediction data
     */
    private static void validateYieldData(Map<String, Object> data) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null");
        }
        
        String[] requiredFields = {"crop_name", "soil_type", "rainfall", "temperature", "humidity", "ph_level"};
        for (String field : requiredFields) {
            if (!data.containsKey(field) || data.get(field) == null) {
                throw new IllegalArgumentException("Required field missing: " + field);
            }
        }
        
        // Validate numeric ranges
        validateNumericRange(data, "rainfall", 0, 2000);
        validateNumericRange(data, "temperature", -50, 60);
        validateNumericRange(data, "humidity", 0, 100);
        validateNumericRange(data, "ph_level", 0, 14);
    }
    
    /**
     * Validate claim prediction data
     */
    private static void validateClaimData(Map<String, Object> data) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null");
        }
        
        String[] requiredFields = {"crop_type", "crop_loss_percentage", "claim_amount"};
        for (String field : requiredFields) {
            if (!data.containsKey(field) || data.get(field) == null) {
                throw new IllegalArgumentException("Required field missing: " + field);
            }
        }
        
        // Validate numeric ranges
        validateNumericRange(data, "crop_loss_percentage", 0, 100);
        validateNumericRange(data, "claim_amount", 0, 1000000);
    }
    
    /**
     * Validate user data
     */
    private static void validateUserData(Map<String, Object> data) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null");
        }
        
        String[] requiredFields = {"name", "email", "location", "crop_type"};
        for (String field : requiredFields) {
            if (!data.containsKey(field) || data.get(field) == null) {
                throw new IllegalArgumentException("Required field missing: " + field);
            }
        }
    }
    
    /**
     * Validate numeric range
     */
    private static void validateNumericRange(Map<String, Object> data, String field, double min, double max) {
        Object value = data.get(field);
        if (value instanceof Number) {
            double numValue = ((Number) value).doubleValue();
            if (numValue < min || numValue > max) {
                throw new IllegalArgumentException(field + " must be between " + min + " and " + max);
            }
        }
    }
    
    /**
     * Convert Map to JSON string with enhanced formatting
     */
    private static String mapToJson(Map<String, Object> map) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(escapeJson(entry.getKey())).append("\":");
            Object value = entry.getValue();
            if (value instanceof String) {
                json.append("\"").append(escapeJson((String) value)).append("\"");
            } else if (value instanceof Number) {
                json.append(value);
            } else if (value instanceof Boolean) {
                json.append(value);
            } else if (value == null) {
                json.append("null");
            } else {
                json.append("\"").append(escapeJson(value.toString())).append("\"");
            }
            first = false;
        }
        json.append("}");
        return json.toString();
    }
    
    /**
     * Escape JSON string
     */
    private static String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                 .replace("\"", "\\\"")
                 .replace("\b", "\\b")
                 .replace("\f", "\\f")
                 .replace("\n", "\\n")
                 .replace("\r", "\\r")
                 .replace("\t", "\\t");
    }
    
    /**
     * Parse JSON response with enhanced error handling
     */
    public static Map<String, String> parseJsonResponse(String json) {
        Map<String, String> result = new HashMap<>();
        if (json == null || json.trim().isEmpty()) {
            return result;
        }
        
        try {
            // Remove outer braces
            json = json.trim();
            if (json.startsWith("{") && json.endsWith("}")) {
                json = json.substring(1, json.length() - 1);
            }
            
            // Split by comma and parse key-value pairs
            String[] pairs = json.split(",");
            for (String pair : pairs) {
                String[] keyValue = pair.split(":", 2);
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim().replaceAll("\"", "");
                    String value = keyValue[1].trim().replaceAll("\"", "");
                    result.put(key, value);
                }
            }
        } catch (Exception e) {
            System.err.println("Error parsing JSON: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * Extract value from JSON string with better error handling
     */
    public static String extractJsonValue(String json, String key) {
        try {
            String searchKey = "\"" + key + "\"";
            int startIndex = json.indexOf(searchKey);
            if (startIndex == -1) return "N/A";
            
            startIndex = json.indexOf(":", startIndex) + 1;
            while (startIndex < json.length() && Character.isWhitespace(json.charAt(startIndex))) {
                startIndex++;
            }
            
            int endIndex = startIndex;
            if (startIndex < json.length() && json.charAt(startIndex) == '"') {
                startIndex++;
                endIndex = json.indexOf('"', startIndex);
                if (endIndex == -1) endIndex = json.length();
            } else {
                while (endIndex < json.length() && json.charAt(endIndex) != ',' && json.charAt(endIndex) != '}') {
                    endIndex++;
                }
            }
            
            return json.substring(startIndex, endIndex).trim();
        } catch (Exception e) {
            return "N/A";
        }
    }
}
