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
import javafx.scene.text.TextAlignment;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Dashboard View - Main overview of the application
 */
public class DashboardView {
    
    private VBox view;
    private Label statusLabel;
    
    public DashboardView() {
        createView();
    }
    
    private void createView() {
        view = new VBox(20);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Text title = new Text("Crop Risk & Yield Prediction Dashboard");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setTextAlignment(TextAlignment.CENTER);
        
        // Status section
        VBox statusSection = createStatusSection();
        
        // Quick actions section
        VBox quickActionsSection = createQuickActionsSection();
        
        // Statistics section
        VBox statisticsSection = createStatisticsSection();
        
        // API connection test
        VBox apiTestSection = createAPITestSection();
        
        view.getChildren().addAll(
            title,
            statusSection,
            quickActionsSection,
            statisticsSection,
            apiTestSection
        );
    }
    
    private VBox createStatusSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("dashboard-section");
        
        Text sectionTitle = new Text("System Status");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        statusLabel = new Label("Checking system status...");
        statusLabel.getStyleClass().add("status-label");
        
        Button refreshBtn = new Button("Refresh Status");
        refreshBtn.setOnAction(e -> checkSystemStatus());
        
        section.getChildren().addAll(sectionTitle, statusLabel, refreshBtn);
        return section;
    }
    
    private VBox createQuickActionsSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("dashboard-section");
        
        Text sectionTitle = new Text("Quick Actions");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        HBox buttonContainer = new HBox(15);
        buttonContainer.setAlignment(Pos.CENTER);
        
        Button riskBtn = new Button("Predict Risk");
        riskBtn.getStyleClass().add("quick-action-btn");
        riskBtn.setOnAction(e -> {
            // This would be handled by the main controller
            System.out.println("Navigate to risk prediction");
        });
        
        Button yieldBtn = new Button("Predict Yield");
        yieldBtn.getStyleClass().add("quick-action-btn");
        yieldBtn.setOnAction(e -> {
            System.out.println("Navigate to yield prediction");
        });
        
        Button claimBtn = new Button("Predict Claim");
        claimBtn.getStyleClass().add("quick-action-btn");
        claimBtn.setOnAction(e -> {
            System.out.println("Navigate to claim prediction");
        });
        
        Button chatBtn = new Button("AI Assistant");
        chatBtn.getStyleClass().add("quick-action-btn");
        chatBtn.setOnAction(e -> {
            System.out.println("Navigate to chat");
        });
        
        buttonContainer.getChildren().addAll(riskBtn, yieldBtn, claimBtn, chatBtn);
        section.getChildren().addAll(sectionTitle, buttonContainer);
        
        return section;
    }
    
    private VBox createStatisticsSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("dashboard-section");
        
        Text sectionTitle = new Text("System Statistics");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(10);
        statsGrid.setAlignment(Pos.CENTER);
        
        // Sample statistics (in a real app, these would come from the database)
        statsGrid.add(new Label("Total Users:"), 0, 0);
        statsGrid.add(new Label("8"), 1, 0);
        
        statsGrid.add(new Label("Risk Predictions:"), 0, 1);
        statsGrid.add(new Label("45"), 1, 1);
        
        statsGrid.add(new Label("Yield Predictions:"), 0, 2);
        statsGrid.add(new Label("32"), 1, 2);
        
        statsGrid.add(new Label("Insurance Claims:"), 0, 3);
        statsGrid.add(new Label("18"), 1, 3);
        
        statsGrid.add(new Label("Chat Interactions:"), 0, 4);
        statsGrid.add(new Label("127"), 1, 4);
        
        section.getChildren().addAll(sectionTitle, statsGrid);
        return section;
    }
    
    private VBox createAPITestSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("dashboard-section");
        
        Text sectionTitle = new Text("API Connection Test");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        Button testBtn = new Button("Test API Connection");
        testBtn.setOnAction(e -> testAPIConnection());
        
        Label apiStatusLabel = new Label("API status: Not tested");
        apiStatusLabel.getStyleClass().add("api-status-label");
        
        section.getChildren().addAll(sectionTitle, testBtn, apiStatusLabel);
        return section;
    }
    
    private void checkSystemStatus() {
        // Simulate system status check
        statusLabel.setText("System Status: All systems operational ✓");
        statusLabel.getStyleClass().add("status-success");
    }
    
    private void testAPIConnection() {
        new Thread(() -> {
            try {
                JsonObject response = APIUtils.healthCheck();
                if (response.get("status").getAsString().equals("healthy")) {
                    javafx.application.Platform.runLater(() -> {
                        Label apiStatusLabel = (Label) view.lookup(".api-status-label");
                        if (apiStatusLabel != null) {
                            apiStatusLabel.setText("API status: Connected ✓");
                            apiStatusLabel.getStyleClass().add("api-success");
                        }
                    });
                }
            } catch (IOException e) {
                javafx.application.Platform.runLater(() -> {
                    Label apiStatusLabel = (Label) view.lookup(".api-status-label");
                    if (apiStatusLabel != null) {
                        apiStatusLabel.setText("API status: Connection failed ✗");
                        apiStatusLabel.getStyleClass().add("api-error");
                    }
                });
            }
        }).start();
    }
    
    public VBox getView() {
        return view;
    }
}
