package com.cropprediction.utils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for making API calls to the backend
 */
public class APIUtils {
    
    private static final String BASE_URL = "http://localhost:5000";
    private static final OkHttpClient client;
    private static final Gson gson = new Gson();
    
    static {
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
    }
    
    /**
     * Make a GET request to the specified endpoint
     */
    public static JsonObject get(String endpoint) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .get()
                .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            
            String responseBody = response.body().string();
            return JsonParser.parseString(responseBody).getAsJsonObject();
        }
    }
    
    /**
     * Make a POST request to the specified endpoint with JSON data
     */
    public static JsonObject post(String endpoint, Object data) throws IOException {
        String json = gson.toJson(data);
        
        RequestBody body = RequestBody.create(
                json, MediaType.get("application/json; charset=utf-8"));
        
        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .post(body)
                .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            
            String responseBody = response.body().string();
            return JsonParser.parseString(responseBody).getAsJsonObject();
        }
    }
    
    /**
     * Predict crop risk
     */
    public static JsonObject predictRisk(Map<String, Object> data) throws IOException {
        return post("/predict_risk", data);
    }
    
    /**
     * Predict crop yield
     */
    public static JsonObject predictYield(Map<String, Object> data) throws IOException {
        return post("/predict_yield", data);
    }
    
    /**
     * Predict insurance claim
     */
    public static JsonObject predictClaim(Map<String, Object> data) throws IOException {
        return post("/predict_claim", data);
    }
    
    /**
     * Send chat message
     */
    public static JsonObject sendChatMessage(String message, Integer userId) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        if (userId != null) {
            data.addProperty("user_id", userId);
        }
        return post("/chat", data);
    }
    
    /**
     * Get all users
     */
    public static JsonObject getUsers() throws IOException {
        return get("/users");
    }
    
    /**
     * Create a new user
     */
    public static JsonObject createUser(Map<String, Object> userData) throws IOException {
        return post("/users", userData);
    }
    
    /**
     * Get user predictions
     */
    public static JsonObject getUserPredictions(int userId) throws IOException {
        return get("/predictions/" + userId);
    }
    
    /**
     * Get user chat history
     */
    public static JsonObject getUserChatHistory(int userId) throws IOException {
        return get("/chat_history/" + userId);
    }
    
    /**
     * Check API health
     */
    public static JsonObject healthCheck() throws IOException {
        return get("/health");
    }
}
