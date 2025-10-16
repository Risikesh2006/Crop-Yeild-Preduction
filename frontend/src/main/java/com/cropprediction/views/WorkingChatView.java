package com.cropprediction.views;

import com.cropprediction.utils.SimpleAPIUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.concurrent.Task;
import java.util.HashMap;
import java.util.Map;

/**
 * Working Chat View with real AI integration
 */
public class WorkingChatView {
    
    private VBox view;
    private TextArea chatArea;
    private TextField messageField;
    private TextField userIdField;
    private Button sendBtn;
    private Button clearBtn;
    private ProgressIndicator progressIndicator;
    private ScrollPane chatScrollPane;
    
    public WorkingChatView() {
        createView();
    }
    
    private void createView() {
        // Create main content
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Text title = new Text("AI Crop Assistant");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        // Chat area
        VBox chatSection = createChatSection();
        
        // Input section
        VBox inputSection = createInputSection();
        
        // Action buttons
        HBox buttonContainer = createButtonContainer();
        
        mainContent.getChildren().addAll(title, chatSection, inputSection, buttonContainer);
        
        // Wrap in ScrollPane
        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        // Create the main view container
        view = new VBox();
        view.getChildren().add(scrollPane);
    }
    
    private VBox createChatSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(20));
        section.getStyleClass().add("chat-section");
        
        Text sectionTitle = new Text("Chat with AI Assistant");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        chatArea = new TextArea();
        chatArea.setPrefRowCount(15);
        chatArea.setEditable(false);
        chatArea.getStyleClass().add("chat-text-area");
        chatArea.setText("Welcome to the AI Crop Assistant! 🌾\n\n" +
                        "I can help you with:\n" +
                        "• Crop selection and planning\n" +
                        "• Soil analysis and recommendations\n" +
                        "• Weather impact on crops\n" +
                        "• Pest and disease management\n" +
                        "• Irrigation and fertilization advice\n" +
                        "• Market trends and pricing\n" +
                        "• General farming questions\n\n" +
                        "Type your question below and I'll do my best to help!\n" +
                        "========================================\n");
        
        chatScrollPane = new ScrollPane(chatArea);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setFitToHeight(true);
        chatScrollPane.setPrefHeight(400);
        
        section.getChildren().addAll(sectionTitle, chatScrollPane);
        return section;
    }
    
    private VBox createInputSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(20));
        section.getStyleClass().add("input-section");
        
        Text sectionTitle = new Text("Send Message");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        // User ID input
        HBox userIdContainer = new HBox(10);
        userIdContainer.setAlignment(Pos.CENTER_LEFT);
        userIdContainer.getChildren().add(new Label("User ID (optional):"));
        userIdField = new TextField("1");
        userIdField.setPrefWidth(100);
        userIdContainer.getChildren().add(userIdField);
        
        // Message input
        HBox messageContainer = new HBox(10);
        messageContainer.setAlignment(Pos.CENTER_LEFT);
        messageContainer.getChildren().add(new Label("Message:"));
        messageField = new TextField();
        messageField.setPrefWidth(400);
        messageField.setOnAction(e -> sendMessage());
        messageContainer.getChildren().add(messageField);
        
        // Progress indicator
        progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        progressIndicator.setPrefSize(20, 20);
        
        HBox inputContainer = new HBox(10);
        inputContainer.setAlignment(Pos.CENTER_LEFT);
        inputContainer.getChildren().addAll(messageContainer, progressIndicator);
        
        section.getChildren().addAll(sectionTitle, userIdContainer, inputContainer);
        return section;
    }
    
    private HBox createButtonContainer() {
        HBox container = new HBox(15);
        container.setAlignment(Pos.CENTER);
        
        sendBtn = new Button("Send Message");
        sendBtn.getStyleClass().add("primary-button");
        sendBtn.setOnAction(e -> sendMessage());
        
        clearBtn = new Button("Clear Chat");
        clearBtn.getStyleClass().add("secondary-button");
        clearBtn.setOnAction(e -> clearChat());
        
        container.getChildren().addAll(sendBtn, clearBtn);
        return container;
    }
    
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (message.isEmpty()) {
            return;
        }
        
        // Add user message to chat
        appendToChat("You: " + message + "\n");
        messageField.clear();
        
        // Disable button and show progress
        sendBtn.setDisable(true);
        progressIndicator.setVisible(true);
        appendToChat("AI: Thinking...\n");
        
        // Prepare data
        Map<String, Object> data = new HashMap<>();
        data.put("message", message);
        if (!userIdField.getText().isEmpty()) {
            try {
                data.put("user_id", Integer.parseInt(userIdField.getText()));
            } catch (NumberFormatException e) {
                // Use default user ID if invalid
                data.put("user_id", 1);
            }
        }
        
        // Make API call in background thread
        Task<String> chatTask = new Task<String>() {
            @Override
            protected String call() throws Exception {
                return SimpleAPIUtils.sendChatMessage(message, 
                    userIdField.getText().isEmpty() ? 1 : Integer.parseInt(userIdField.getText()));
            }
            
            @Override
            protected void succeeded() {
                String response = getValue();
                displayResponse(response);
                sendBtn.setDisable(false);
                progressIndicator.setVisible(false);
            }
            
            @Override
            protected void failed() {
                Throwable exception = getException();
                appendToChat("AI: Sorry, I encountered an error: " + exception.getMessage() + "\n");
                sendBtn.setDisable(false);
                progressIndicator.setVisible(false);
            }
        };
        
        Thread thread = new Thread(chatTask);
        thread.setDaemon(true);
        thread.start();
    }
    
    private void displayResponse(String response) {
        try {
            // Remove the "Thinking..." message
            String currentText = chatArea.getText();
            if (currentText.endsWith("AI: Thinking...\n")) {
                currentText = currentText.substring(0, currentText.length() - "AI: Thinking...\n".length());
            }
            
            // Parse the response
            String aiResponse = "AI: ";
            if (response.contains("\"response\"")) {
                String responseText = extractValue(response, "response");
                aiResponse += responseText;
            } else if (response.contains("\"error\"")) {
                String error = extractValue(response, "error");
                aiResponse += "Sorry, I encountered an error: " + error;
            } else {
                // If it's a simple string response
                aiResponse += response;
            }
            
            // Add the response to chat
            appendToChat(aiResponse + "\n");
            appendToChat("========================================\n");
            
        } catch (Exception e) {
            appendToChat("AI: Sorry, I had trouble processing that response.\n");
            appendToChat("========================================\n");
        }
    }
    
    private void appendToChat(String text) {
        chatArea.appendText(text);
        // Auto-scroll to bottom
        chatArea.setScrollTop(Double.MAX_VALUE);
    }
    
    private String extractValue(String json, String key) {
        try {
            String searchKey = "\"" + key + "\"";
            int startIndex = json.indexOf(searchKey);
            if (startIndex == -1) return "N/A";
            
            startIndex = json.indexOf(":", startIndex) + 1;
            while (startIndex < json.length() && Character.isWhitespace(json.charAt(startIndex))) {
                startIndex++;
            }
            
            int endIndex = startIndex;
            if (json.charAt(startIndex) == '"') {
                startIndex++;
                endIndex = json.indexOf('"', startIndex);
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
    
    private void clearChat() {
        chatArea.setText("Welcome to the AI Crop Assistant! 🌾\n\n" +
                        "I can help you with:\n" +
                        "• Crop selection and planning\n" +
                        "• Soil analysis and recommendations\n" +
                        "• Weather impact on crops\n" +
                        "• Pest and disease management\n" +
                        "• Irrigation and fertilization advice\n" +
                        "• Market trends and pricing\n" +
                        "• General farming questions\n\n" +
                        "Type your question below and I'll do my best to help!\n" +
                        "========================================\n");
    }
    
    public VBox getView() {
        return view;
    }
}
