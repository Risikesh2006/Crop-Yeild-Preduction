package com.cropprediction.views;

import com.cropprediction.utils.APIUtils;
import com.google.gson.JsonObject;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.io.IOException;

/**
 * AI Chatbot View with Gemini Integration
 */
public class ChatView {
    
    private VBox view;
    private TextArea chatArea;
    private TextField messageField;
    private Button sendBtn;
    private Button clearBtn;
    private TextField userIdField;
    private ScrollPane chatScrollPane;
    
    public ChatView() {
        createView();
    }
    
    private void createView() {
        view = new VBox(15);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Text title = new Text("AI Agricultural Assistant");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        // User ID input
        HBox userInputContainer = createUserInputContainer();
        
        // Chat area
        VBox chatSection = createChatSection();
        
        // Message input area
        HBox messageInputContainer = createMessageInputContainer();
        
        // Action buttons
        HBox buttonContainer = createButtonContainer();
        
        view.getChildren().addAll(
            title,
            userInputContainer,
            chatSection,
            messageInputContainer,
            buttonContainer
        );
    }
    
    private HBox createUserInputContainer() {
        HBox container = new HBox(10);
        container.setAlignment(Pos.CENTER);
        
        Label userIdLabel = new Label("User ID (optional):");
        userIdField = new TextField("1");
        userIdField.setPrefWidth(100);
        
        container.getChildren().addAll(userIdLabel, userIdField);
        return container;
    }
    
    private VBox createChatSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("chat-section");
        
        Text sectionTitle = new Text("Chat with AI Assistant");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        // Chat area
        chatArea = new TextArea();
        chatArea.setPrefRowCount(15);
        chatArea.setEditable(false);
        chatArea.getStyleClass().add("chat-text-area");
        chatArea.setWrapText(true);
        
        // Add welcome message
        chatArea.setText("Welcome to the AI Agricultural Assistant!\n\n" +
                        "I can help you with:\n" +
                        "• Crop management advice\n" +
                        "• Soil health recommendations\n" +
                        "• Weather impact on crops\n" +
                        "• Pest and disease control\n" +
                        "• Irrigation and fertilization\n" +
                        "• Harvest timing\n\n" +
                        "Ask me anything about agriculture!\n\n" +
                        "=====================================\n");
        
        // Scroll pane for chat area
        chatScrollPane = new ScrollPane(chatArea);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setFitToHeight(true);
        chatScrollPane.setPrefHeight(400);
        
        section.getChildren().addAll(sectionTitle, chatScrollPane);
        return section;
    }
    
    private HBox createMessageInputContainer() {
        HBox container = new HBox(10);
        container.setAlignment(Pos.CENTER);
        
        Label messageLabel = new Label("Your message:");
        messageField = new TextField();
        messageField.setPrefWidth(400);
        messageField.setPromptText("Ask about agriculture, crops, soil, weather, etc.");
        
        // Handle Enter key press
        messageField.setOnAction(e -> sendMessage());
        
        container.getChildren().addAll(messageLabel, messageField);
        return container;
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
        
        // Disable send button
        sendBtn.setDisable(true);
        sendBtn.setText("Sending...");
        
        // Get user ID
        Integer userId = null;
        try {
            if (!userIdField.getText().isEmpty()) {
                userId = Integer.parseInt(userIdField.getText());
            }
        } catch (NumberFormatException e) {
            // Invalid user ID, continue without it
        }
        
        // Send message to API in background thread
        new Thread(() -> {
            try {
                JsonObject response = APIUtils.sendChatMessage(message, userId);
                
                javafx.application.Platform.runLater(() -> {
                    if (response.get("success").getAsBoolean()) {
                        String aiResponse = response.get("response").getAsString();
                        appendToChat("AI Assistant: " + aiResponse + "\n\n");
                        appendToChat("=====================================\n");
                    } else {
                        appendToChat("Error: " + response.get("error").getAsString() + "\n\n");
                    }
                    
                    sendBtn.setDisable(false);
                    sendBtn.setText("Send Message");
                });
                
            } catch (IOException e) {
                javafx.application.Platform.runLater(() -> {
                    appendToChat("Error: Failed to connect to AI service - " + e.getMessage() + "\n\n");
                    sendBtn.setDisable(false);
                    sendBtn.setText("Send Message");
                });
            }
        }).start();
    }
    
    private void appendToChat(String text) {
        chatArea.appendText(text);
        
        // Auto-scroll to bottom
        chatArea.setScrollTop(Double.MAX_VALUE);
    }
    
    private void clearChat() {
        chatArea.clear();
        chatArea.setText("Welcome to the AI Agricultural Assistant!\n\n" +
                        "I can help you with:\n" +
                        "• Crop management advice\n" +
                        "• Soil health recommendations\n" +
                        "• Weather impact on crops\n" +
                        "• Pest and disease control\n" +
                        "• Irrigation and fertilization\n" +
                        "• Harvest timing\n\n" +
                        "Ask me anything about agriculture!\n\n" +
                        "=====================================\n");
    }
    
    public VBox getView() {
        return view;
    }
}
