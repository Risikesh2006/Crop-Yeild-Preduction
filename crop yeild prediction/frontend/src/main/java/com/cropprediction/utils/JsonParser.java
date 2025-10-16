package com.cropprediction.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simple JSON parser for extracting values from JSON strings
 */
public class JsonParser {
    
    /**
     * Extract a value from JSON string by key
     */
    public static String extractValue(String json, String key) {
        if (json == null || key == null) {
            return "N/A";
        }
        
        try {
            // Handle nested objects like "prediction": {"risk_level": "Medium"}
            if (key.contains(".")) {
                String[] parts = key.split("\\.");
                String currentJson = json;
                
                for (int i = 0; i < parts.length - 1; i++) {
                    currentJson = extractObject(currentJson, parts[i]);
                    if (currentJson == null) return "N/A";
                }
                
                return extractSimpleValue(currentJson, parts[parts.length - 1]);
            } else {
                return extractSimpleValue(json, key);
            }
        } catch (Exception e) {
            return "N/A";
        }
    }
    
    /**
     * Extract a simple value from JSON
     */
    private static String extractSimpleValue(String json, String key) {
        try {
            // Pattern to match "key": "value" or "key": value
            String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*([^,}]+)";
            Pattern p = Pattern.compile(pattern);
            Matcher m = p.matcher(json);
            
            if (m.find()) {
                String value = m.group(1).trim();
                
                // Remove quotes if present
                if (value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }
                
                return value;
            }
            
            return "N/A";
        } catch (Exception e) {
            return "N/A";
        }
    }
    
    /**
     * Extract a nested object from JSON
     */
    private static String extractObject(String json, String key) {
        try {
            String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*\\{";
            Pattern p = Pattern.compile(pattern);
            Matcher m = p.matcher(json);
            
            if (m.find()) {
                int startIndex = m.end() - 1; // Start from the opening brace
                int braceCount = 0;
                int endIndex = startIndex;
                
                for (int i = startIndex; i < json.length(); i++) {
                    char c = json.charAt(i);
                    if (c == '{') {
                        braceCount++;
                    } else if (c == '}') {
                        braceCount--;
                        if (braceCount == 0) {
                            endIndex = i + 1;
                            break;
                        }
                    }
                }
                
                return json.substring(startIndex, endIndex);
            }
            
            return null;
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Check if JSON contains a key
     */
    public static boolean containsKey(String json, String key) {
        return json != null && json.contains("\"" + key + "\"");
    }
    
    /**
     * Check if JSON indicates success
     */
    public static boolean isSuccess(String json) {
        if (json == null) return false;
        
        // Check for "success": true
        if (json.contains("\"success\":true") || json.contains("\"success\": true")) {
            return true;
        }
        
        // Check for presence of prediction data
        if (json.contains("\"prediction\"") || json.contains("\"risk_level\"") || 
            json.contains("\"predicted_yield\"") || json.contains("\"response\"")) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Extract error message from JSON
     */
    public static String extractError(String json) {
        String error = extractValue(json, "error");
        if (!"N/A".equals(error)) {
            return error;
        }
        
        // Check for common error patterns
        if (json.contains("HTTP error code")) {
            return "Network error occurred";
        }
        
        if (json.contains("Connection refused")) {
            return "Cannot connect to backend server";
        }
        
        return "Unknown error occurred";
    }
    
    /**
     * Parse JSON response into a map of key-value pairs
     */
    public static Map<String, String> parseToMap(String json) {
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
            
            // Split by comma, but be careful with nested objects
            String[] pairs = splitJsonPairs(json);
            for (String pair : pairs) {
                String[] keyValue = pair.split(":", 2);
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim().replaceAll("\"", "");
                    String value = keyValue[1].trim();
                    
                    // Remove quotes from value if present
                    if (value.startsWith("\"") && value.endsWith("\"")) {
                        value = value.substring(1, value.length() - 1);
                    }
                    
                    result.put(key, value);
                }
            }
        } catch (Exception e) {
            // If parsing fails, return empty map
        }
        
        return result;
    }
    
    /**
     * Split JSON string into key-value pairs, handling nested objects
     */
    private static String[] splitJsonPairs(String json) {
        java.util.List<String> pairs = new java.util.ArrayList<>();
        int braceCount = 0;
        int start = 0;
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') {
                braceCount++;
            } else if (c == '}') {
                braceCount--;
            } else if (c == ',' && braceCount == 0) {
                pairs.add(json.substring(start, i).trim());
                start = i + 1;
            }
        }
        
        // Add the last pair
        if (start < json.length()) {
            pairs.add(json.substring(start).trim());
        }
        
        return pairs.toArray(new String[0]);
    }
}
