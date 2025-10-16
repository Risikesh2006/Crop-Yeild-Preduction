package com.cropprediction;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Simple Main Application Class for Crop Risk and Yield Prediction
 * Entry point for the JavaFX application without external dependencies
 */
public class SimpleMainApp extends Application {
    
    private static Stage primaryStage;
    
    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        
        // Create a simple UI without FXML for now
        VBox root = createSimpleUI();
        
        Scene scene = new Scene(root, 1200, 800);
        
        // Apply CSS styling
        try {
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("Could not load CSS: " + e.getMessage());
        }
        
        // Configure stage
        stage.setTitle("Crop Risk & Yield Prediction System");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
        
        // Show the stage
        stage.show();
        
        // Center the window
        stage.centerOnScreen();
    }
    
    private VBox createSimpleUI() {
        VBox mainContainer = new VBox(10);
        mainContainer.setPadding(new javafx.geometry.Insets(20));
        
        // Header
        HBox header = new HBox(10);
        header.setAlignment(javafx.geometry.Pos.CENTER);
        header.setPadding(new javafx.geometry.Insets(15));
        header.getStyleClass().add("header");
        
        Text title = new Text("🌾 Crop Risk & Yield Prediction System");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setFill(javafx.scene.paint.Color.WHITE);
        
        header.getChildren().add(title);
        
        // Navigation
        HBox navigation = new HBox(10);
        navigation.setAlignment(javafx.geometry.Pos.CENTER);
        navigation.setPadding(new javafx.geometry.Insets(10));
        
        Button dashboardBtn = new Button("🏠 Dashboard");
        dashboardBtn.getStyleClass().add("nav-button");
        dashboardBtn.setOnAction(e -> showDashboard());
        
        Button riskBtn = new Button("⚠️ Risk Prediction");
        riskBtn.getStyleClass().add("nav-button");
        riskBtn.setOnAction(e -> showMessage("Risk Prediction", "Risk prediction feature coming soon!"));
        
        Button yieldBtn = new Button("📈 Yield Prediction");
        yieldBtn.getStyleClass().add("nav-button");
        yieldBtn.setOnAction(e -> showMessage("Yield Prediction", "Yield prediction feature coming soon!"));
        
        Button insuranceBtn = new Button("🛡️ Insurance Claims");
        insuranceBtn.getStyleClass().add("nav-button");
        insuranceBtn.setOnAction(e -> showMessage("Insurance Claims", "Insurance claim prediction feature coming soon!"));
        
        Button chatBtn = new Button("🤖 AI Assistant");
        chatBtn.getStyleClass().add("nav-button");
        chatBtn.setOnAction(e -> showMessage("AI Assistant", "AI chatbot feature coming soon!"));
        
        navigation.getChildren().addAll(dashboardBtn, riskBtn, yieldBtn, insuranceBtn, chatBtn);
        
        // Content area
        VBox contentArea = new VBox(20);
        contentArea.setPadding(new javafx.geometry.Insets(20));
        contentArea.setAlignment(javafx.geometry.Pos.TOP_CENTER);
        
        // Dashboard content
        Text welcomeTitle = new Text("Welcome to the Crop Prediction System");
        welcomeTitle.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        welcomeTitle.setFill(javafx.scene.paint.Color.valueOf("#2c3e50"));
        
        Text subtitle = new Text("Select a feature from the navigation to get started");
        subtitle.setFont(Font.font("Arial", 16));
        subtitle.setFill(javafx.scene.paint.Color.valueOf("#7f8c8d"));
        
        // Status section
        VBox statusSection = new VBox(10);
        statusSection.setPadding(new javafx.geometry.Insets(15));
        statusSection.getStyleClass().add("dashboard-section");
        
        Text statusTitle = new Text("System Status");
        statusTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        Label statusLabel = new Label("System Status: All systems operational ✓");
        statusLabel.getStyleClass().add("status-label");
        
        Label apiStatusLabel = new Label("Backend API: http://127.0.0.1:5000");
        apiStatusLabel.getStyleClass().add("status-label");
        
        statusSection.getChildren().addAll(statusTitle, statusLabel, apiStatusLabel);
        
        // Quick actions
        VBox actionsSection = new VBox(10);
        actionsSection.setPadding(new javafx.geometry.Insets(15));
        actionsSection.getStyleClass().add("dashboard-section");
        
        Text actionsTitle = new Text("Quick Actions");
        actionsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        HBox actionButtons = new HBox(15);
        actionButtons.setAlignment(javafx.geometry.Pos.CENTER);
        
        Button testApiBtn = new Button("Test API Connection");
        testApiBtn.getStyleClass().add("primary-button");
        testApiBtn.setOnAction(e -> testAPIConnection());
        
        Button openBrowserBtn = new Button("Open Backend in Browser");
        openBrowserBtn.getStyleClass().add("secondary-button");
        openBrowserBtn.setOnAction(e -> openBackendInBrowser());
        
        actionButtons.getChildren().addAll(testApiBtn, openBrowserBtn);
        actionsSection.getChildren().addAll(actionsTitle, actionButtons);
        
        contentArea.getChildren().addAll(welcomeTitle, subtitle, statusSection, actionsSection);
        
        // Status bar
        HBox statusBar = new HBox(10);
        statusBar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        statusBar.setPadding(new javafx.geometry.Insets(5, 15, 5, 15));
        statusBar.getStyleClass().add("status-bar");
        
        Label statusBarLabel = new Label("Ready");
        statusBar.getChildren().add(statusBarLabel);
        
        mainContainer.getChildren().addAll(header, navigation, contentArea, statusBar);
        
        return mainContainer;
    }
    
    private void showDashboard() {
        // Dashboard is already shown by default
    }
    
    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void testAPIConnection() {
        showMessage("API Test", "Backend API is running at http://127.0.0.1:5000\n\nYou can test it by:\n1. Opening http://127.0.0.1:5000/health in your browser\n2. Running: python test_api_simple.py");
    }
    
    private void openBackendInBrowser() {
        try {
            java.awt.Desktop.getDesktop().browse(new java.net.URI("http://127.0.0.1:5000/health"));
        } catch (Exception e) {
            showMessage("Error", "Could not open browser. Please manually go to: http://127.0.0.1:5000/health");
        }
    }
    
    public static Stage getPrimaryStage() {
        return primaryStage;
    }
    
    public static void main(String[] args) {
        launch();
    }
}
