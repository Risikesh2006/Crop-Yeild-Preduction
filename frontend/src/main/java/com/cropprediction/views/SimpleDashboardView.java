package com.cropprediction.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/**
 * Simple Dashboard View without external dependencies
 */
public class SimpleDashboardView {
    
    private VBox view;
    
    public SimpleDashboardView() {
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
        
        // Information section
        VBox infoSection = createInfoSection();
        
        view.getChildren().addAll(
            title,
            statusSection,
            quickActionsSection,
            infoSection
        );
    }
    
    private VBox createStatusSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("dashboard-section");
        
        Text sectionTitle = new Text("System Status");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        Label statusLabel = new Label("System Status: All systems operational ✓");
        statusLabel.getStyleClass().add("status-label");
        
        Label apiStatusLabel = new Label("Backend API: http://127.0.0.1:5000");
        apiStatusLabel.getStyleClass().add("status-label");
        
        section.getChildren().addAll(sectionTitle, statusLabel, apiStatusLabel);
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
        riskBtn.setOnAction(e -> showMessage("Risk Prediction", "Risk prediction feature will be available soon!"));
        
        Button yieldBtn = new Button("Predict Yield");
        yieldBtn.getStyleClass().add("quick-action-btn");
        yieldBtn.setOnAction(e -> showMessage("Yield Prediction", "Yield prediction feature will be available soon!"));
        
        Button claimBtn = new Button("Predict Claim");
        claimBtn.getStyleClass().add("quick-action-btn");
        claimBtn.setOnAction(e -> showMessage("Claim Prediction", "Insurance claim prediction feature will be available soon!"));
        
        Button chatBtn = new Button("AI Assistant");
        chatBtn.getStyleClass().add("quick-action-btn");
        chatBtn.setOnAction(e -> showMessage("AI Assistant", "AI chatbot feature will be available soon!"));
        
        buttonContainer.getChildren().addAll(riskBtn, yieldBtn, claimBtn, chatBtn);
        section.getChildren().addAll(sectionTitle, buttonContainer);
        
        return section;
    }
    
    private VBox createInfoSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("dashboard-section");
        
        Text sectionTitle = new Text("Application Information");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        TextArea infoArea = new TextArea();
        infoArea.setPrefRowCount(8);
        infoArea.setEditable(false);
        infoArea.getStyleClass().add("info-text-area");
        
        StringBuilder info = new StringBuilder();
        info.append("Crop Risk & Yield Prediction System\n");
        info.append("Version: 1.0.0\n");
        info.append("Build Date: ").append(java.time.LocalDate.now()).append("\n\n");
        
        info.append("Features:\n");
        info.append("• Crop Risk Prediction using ML models\n");
        info.append("• Yield Prediction with confidence intervals\n");
        info.append("• Insurance Claim Approval Prediction\n");
        info.append("• AI Chatbot with Gemini API integration\n");
        info.append("• MySQL Database integration\n");
        info.append("• Modern JavaFX UI\n\n");
        
        info.append("Technologies Used:\n");
        info.append("• Frontend: JavaFX 17\n");
        info.append("• Backend: Python Flask\n");
        info.append("• Database: MySQL 8.0\n");
        info.append("• ML: scikit-learn\n");
        info.append("• AI: Google Gemini API\n");
        
        infoArea.setText(info.toString());
        
        section.getChildren().addAll(sectionTitle, infoArea);
        return section;
    }
    
    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public VBox getView() {
        return view;
    }
}
