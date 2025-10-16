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

/**
 * Simple API utility class for making HTTP requests without external dependencies
 */
public class SimpleAPIUtils {
    
    private static final String BASE_URL = "http://127.0.0.1:5000";
    
    /**
     * Make a GET request to the specified endpoint
     */
    public static String get(String endpoint) throws IOException {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Accept", "application/json");
        
        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            return response.toString();
        } else {
            throw new IOException("HTTP error code: " + responseCode);
        }
    }
    
    /**
     * Make a POST request to the specified endpoint with JSON data
     */
    public static String post(String endpoint, String jsonData) throws IOException {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        connection.setDoOutput(true);
        
        // Send JSON data
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = jsonData.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
        
        int responseCode = connection.getResponseCode();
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
            throw new IOException("HTTP error code: " + responseCode + ", Response: " + response.toString());
        }
    }
    
    /**
     * Predict crop risk
     */
    public static String predictRisk(Map<String, Object> data) throws IOException {
        String jsonData = mapToJson(data);
        return post("/predict_risk", jsonData);
    }
    
    /**
     * Predict crop yield
     */
    public static String predictYield(Map<String, Object> data) throws IOException {
        String jsonData = mapToJson(data);
        return post("/predict_yield", jsonData);
    }
    
    /**
     * Predict insurance claim
     */
    public static String predictClaim(Map<String, Object> data) throws IOException {
        String jsonData = mapToJson(data);
        return post("/predict_claim", jsonData);
    }
    
    /**
     * Send chat message
     */
    public static String sendChatMessage(String message, Integer userId) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("message", message);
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
        String jsonData = mapToJson(userData);
        return post("/users", jsonData);
    }
    
    /**
     * Get user predictions
     */
    public static String getUserPredictions(int userId) throws IOException {
        return get("/predictions/" + userId);
    }
    
    /**
     * Get user chat history
     */
    public static String getUserChatHistory(int userId) throws IOException {
        return get("/chat_history/" + userId);
    }
    
    /**
     * Check API health
     */
    public static String healthCheck() throws IOException {
        return get("/health");
    }
    
    /**
     * Convert Map to JSON string (simple implementation)
     */
    private static String mapToJson(Map<String, Object> map) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":");
            Object value = entry.getValue();
            if (value instanceof String) {
                json.append("\"").append(value).append("\"");
            } else {
                json.append(value);
            }
            first = false;
        }
        json.append("}");
        return json.toString();
    }
    
    /**
     * Parse simple JSON response (basic implementation)
     */
    public static Map<String, String> parseSimpleJson(String json) {
        Map<String, String> result = new HashMap<>();
        if (json == null || json.trim().isEmpty()) {
            return result;
        }
        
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
        
        return result;
    }
}
