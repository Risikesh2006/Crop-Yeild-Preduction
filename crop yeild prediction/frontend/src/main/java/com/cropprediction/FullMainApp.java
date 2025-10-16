package com.cropprediction;

import com.cropprediction.views.WorkingRiskPredictionView;
import com.cropprediction.views.WorkingYieldPredictionView;
import com.cropprediction.views.WorkingChatView;
import com.cropprediction.views.WorkingInsuranceView;
import com.cropprediction.utils.SimpleAPIUtils;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.concurrent.Task;

import java.io.IOException;

/**
 * Full Main Application Class for Crop Risk and Yield Prediction
 * Complete integration with all backend endpoints
 */
public class FullMainApp extends Application {
    
    private static Stage primaryStage;
    private VBox mainContainer;
    private VBox contentArea;
    private Label statusLabel;
    private WorkingRiskPredictionView riskView;
    private WorkingYieldPredictionView yieldView;
    private WorkingChatView chatView;
    private WorkingInsuranceView insuranceView;
    private VBox dashboardView;
    
    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        
        // Initialize views
        initializeViews();
        
        // Create main UI
        mainContainer = createMainUI();
        
        Scene scene = new Scene(mainContainer, 1400, 900);
        
        // Apply CSS styling
        try {
            scene.getStylesheets().add(getClass().getResource("/css/improved_styles.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("Could not load CSS: " + e.getMessage());
        }
        
        // Configure stage
        stage.setTitle("Crop Risk & Yield Prediction System - Full Version");
        stage.setScene(scene);
        stage.setMinWidth(1200);
        stage.setMinHeight(800);
        
        // Show the stage
        stage.show();
        
        // Center the window
        stage.centerOnScreen();
        
        // Test backend connection
        testBackendConnection();
    }
    
    private void initializeViews() {
        riskView = new WorkingRiskPredictionView();
        yieldView = new WorkingYieldPredictionView();
        chatView = new WorkingChatView();
        insuranceView = new WorkingInsuranceView();
        dashboardView = createDashboardView();
    }
    
    private VBox createMainUI() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));
        
        // Header
        HBox header = createHeader();
        
        // Navigation
        HBox navigation = createNavigation();
        
        // Content area
        contentArea = new VBox();
        contentArea.setPadding(new Insets(20));
        contentArea.getStyleClass().add("content-area");
        
        // Status bar
        HBox statusBar = createStatusBar();
        
        // Show dashboard by default
        showDashboard();
        
        container.getChildren().addAll(header, navigation, contentArea, statusBar);
        return container;
    }
    
    private HBox createHeader() {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(15));
        header.getStyleClass().add("header");
        
        Text title = new Text("🌾 Crop Risk & Yield Prediction System");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setFill(javafx.scene.paint.Color.WHITE);
        
        header.getChildren().add(title);
        return header;
    }
    
    private HBox createNavigation() {
        HBox navigation = new HBox(10);
        navigation.setAlignment(Pos.CENTER);
        navigation.setPadding(new Insets(10));
        navigation.getStyleClass().add("navigation");
        
        Button dashboardBtn = createNavButton("🏠 Dashboard", "dashboard");
        Button riskBtn = createNavButton("⚠️ Risk Prediction", "risk");
        Button yieldBtn = createNavButton("📈 Yield Prediction", "yield");
        Button insuranceBtn = createNavButton("🛡️ Insurance Claims", "insurance");
        Button chatBtn = createNavButton("🤖 AI Assistant", "chat");
        
        navigation.getChildren().addAll(dashboardBtn, riskBtn, yieldBtn, insuranceBtn, chatBtn);
        return navigation;
    }
    
    private Button createNavButton(String text, String viewType) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");
        button.setOnAction(e -> switchView(viewType));
        return button;
    }
    
    private HBox createStatusBar() {
        HBox statusBar = new HBox(10);
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setPadding(new Insets(5, 15, 5, 15));
        statusBar.getStyleClass().add("status-bar");
        
        statusLabel = new Label("Ready");
        statusBar.getChildren().add(statusLabel);
        
        return statusBar;
    }
    
    private VBox createDashboardView() {
        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(20));
        dashboard.setAlignment(Pos.TOP_CENTER);
        
        // Welcome section
        Text welcomeTitle = new Text("Welcome to the Crop Prediction System");
        welcomeTitle.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        welcomeTitle.setFill(javafx.scene.paint.Color.valueOf("#2c3e50"));
        
        Text subtitle = new Text("Advanced AI-powered crop risk and yield prediction with real-time insights");
        subtitle.setFont(Font.font("Arial", 18));
        subtitle.setFill(javafx.scene.paint.Color.valueOf("#7f8c8d"));
        
        // System status section
        VBox statusSection = createSystemStatusSection();
        
        // Quick actions section
        VBox actionsSection = createQuickActionsSection();
        
        // Features overview
        VBox featuresSection = createFeaturesSection();
        
        dashboard.getChildren().addAll(welcomeTitle, subtitle, statusSection, actionsSection, featuresSection);
        return dashboard;
    }
    
    private VBox createSystemStatusSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(20));
        section.getStyleClass().add("dashboard-section");
        
        Text sectionTitle = new Text("System Status");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        HBox statusContainer = new HBox(20);
        statusContainer.setAlignment(Pos.CENTER);
        
        // Backend status
        VBox backendStatus = new VBox(5);
        backendStatus.setAlignment(Pos.CENTER);
        Label backendLabel = new Label("Backend API");
        backendLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label backendValue = new Label("Checking...");
        backendValue.getStyleClass().add("status-value");
        backendStatus.getChildren().addAll(backendLabel, backendValue);
        
        // Database status
        VBox dbStatus = new VBox(5);
        dbStatus.setAlignment(Pos.CENTER);
        Label dbLabel = new Label("Database");
        dbLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label dbValue = new Label("Ready");
        dbValue.getStyleClass().add("status-value");
        dbStatus.getChildren().addAll(dbLabel, dbValue);
        
        // ML Models status
        VBox mlStatus = new VBox(5);
        mlStatus.setAlignment(Pos.CENTER);
        Label mlLabel = new Label("ML Models");
        mlLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label mlValue = new Label("Loaded");
        mlValue.getStyleClass().add("status-value");
        mlStatus.getChildren().addAll(mlLabel, mlValue);
        
        statusContainer.getChildren().addAll(backendStatus, dbStatus, mlStatus);
        section.getChildren().addAll(sectionTitle, statusContainer);
        
        return section;
    }
    
    private VBox createQuickActionsSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(20));
        section.getStyleClass().add("dashboard-section");
        
        Text sectionTitle = new Text("Quick Actions");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        HBox actionsContainer = new HBox(15);
        actionsContainer.setAlignment(Pos.CENTER);
        
        Button testApiBtn = new Button("Test API Connection");
        testApiBtn.getStyleClass().add("primary-button");
        testApiBtn.setOnAction(e -> testBackendConnection());
        
        Button openBrowserBtn = new Button("Open Backend in Browser");
        openBrowserBtn.getStyleClass().add("secondary-button");
        openBrowserBtn.setOnAction(e -> openBackendInBrowser());
        
        Button refreshBtn = new Button("Refresh Status");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> testBackendConnection());
        
        actionsContainer.getChildren().addAll(testApiBtn, openBrowserBtn, refreshBtn);
        section.getChildren().addAll(sectionTitle, actionsContainer);
        
        return section;
    }
    
    private VBox createFeaturesSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(20));
        section.getStyleClass().add("dashboard-section");
        
        Text sectionTitle = new Text("Available Features");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        GridPane featuresGrid = new GridPane();
        featuresGrid.setHgap(20);
        featuresGrid.setVgap(15);
        featuresGrid.setAlignment(Pos.CENTER);
        
        // Feature 1
        VBox feature1 = createFeatureBox("⚠️ Risk Prediction", "Predict crop risks based on environmental factors");
        featuresGrid.add(feature1, 0, 0);
        
        // Feature 2
        VBox feature2 = createFeatureBox("📈 Yield Prediction", "Estimate crop yields with confidence intervals");
        featuresGrid.add(feature2, 1, 0);
        
        // Feature 3
        VBox feature3 = createFeatureBox("🛡️ Insurance Claims", "Predict insurance claim approval likelihood");
        featuresGrid.add(feature3, 2, 0);
        
        // Feature 4
        VBox feature4 = createFeatureBox("🤖 AI Assistant", "Get expert advice from AI chatbot");
        featuresGrid.add(feature4, 0, 1);
        
        // Feature 5
        VBox feature5 = createFeatureBox("📊 Real-time Data", "Live monitoring and analysis");
        featuresGrid.add(feature5, 1, 1);
        
        // Feature 6
        VBox feature6 = createFeatureBox("💾 Data Management", "Store and manage prediction history");
        featuresGrid.add(feature6, 2, 1);
        
        section.getChildren().addAll(sectionTitle, featuresGrid);
        return section;
    }
    
    private VBox createFeatureBox(String title, String description) {
        VBox box = new VBox(5);
        box.setPadding(new Insets(15));
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("feature-box");
        
        Text titleText = new Text(title);
        titleText.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        titleText.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        
        Text descText = new Text(description);
        descText.setFont(Font.font("Arial", 12));
        descText.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        descText.setWrappingWidth(200);
        
        box.getChildren().addAll(titleText, descText);
        return box;
    }
    
    private void switchView(String viewType) {
        contentArea.getChildren().clear();
        
        switch (viewType) {
            case "dashboard":
                showDashboard();
                break;
            case "risk":
                contentArea.getChildren().add(riskView.getView());
                updateStatus("Risk Prediction View");
                break;
            case "yield":
                contentArea.getChildren().add(yieldView.getView());
                updateStatus("Yield Prediction View");
                break;
            case "insurance":
                contentArea.getChildren().add(insuranceView.getView());
                updateStatus("Insurance Claim Prediction View");
                break;
            case "chat":
                contentArea.getChildren().add(chatView.getView());
                updateStatus("AI Assistant Chat");
                break;
        }
    }
    
    private void showDashboard() {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(dashboardView);
        updateStatus("Dashboard View");
    }
    
    private void updateStatus(String message) {
        statusLabel.setText(message);
    }
    
    private void testBackendConnection() {
        updateStatus("Testing backend connection...");
        
        Task<String> connectionTask = new Task<String>() {
            @Override
            protected String call() throws Exception {
                return SimpleAPIUtils.healthCheck();
            }
            
            @Override
            protected void succeeded() {
                String response = getValue();
                updateStatus("Backend connected successfully");
                showMessage("Backend Status", "✅ Backend API is running and responding!\n\nResponse: " + response);
            }
            
            @Override
            protected void failed() {
                updateStatus("Backend connection failed");
                showMessage("Backend Status", "❌ Backend API is not responding.\n\nPlease ensure the backend is running:\npython test_backend_simple.py");
            }
        };
        
        Thread thread = new Thread(connectionTask);
        thread.setDaemon(true);
        thread.start();
    }
    
    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
