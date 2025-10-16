package com.cropprediction.controllers;

import com.cropprediction.views.SimpleDashboardView;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Simple Main Controller for the application without external dependencies
 */
public class SimpleMainController implements Initializable {
    
    @FXML private BorderPane mainContainer;
    @FXML private HBox navigationBar;
    @FXML private VBox sidebar;
    @FXML private Button homeBtn;
    @FXML private Button riskBtn;
    @FXML private Button yieldBtn;
    @FXML private Button insuranceBtn;
    @FXML private Button chatBtn;
    @FXML private Button settingsBtn;
    @FXML private Label statusLabel;
    
    private SimpleDashboardView dashboardView;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeViews();
        setupNavigation();
        showDashboard();
        updateStatus("Application started successfully");
    }
    
    private void initializeViews() {
        dashboardView = new SimpleDashboardView();
    }
    
    private void setupNavigation() {
        // Set button styles and event handlers
        homeBtn.setOnAction(e -> showDashboard());
        riskBtn.setOnAction(e -> showMessage("Risk Prediction", "Risk prediction feature coming soon!"));
        yieldBtn.setOnAction(e -> showMessage("Yield Prediction", "Yield prediction feature coming soon!"));
        insuranceBtn.setOnAction(e -> showMessage("Insurance Claims", "Insurance claim prediction feature coming soon!"));
        chatBtn.setOnAction(e -> showMessage("AI Chatbot", "AI chatbot feature coming soon!"));
        settingsBtn.setOnAction(e -> showMessage("Settings", "Settings feature coming soon!"));
        
        // Set initial active button
        setActiveButton(homeBtn);
    }
    
    private void setActiveButton(Button activeButton) {
        // Reset all buttons
        homeBtn.getStyleClass().remove("active");
        riskBtn.getStyleClass().remove("active");
        yieldBtn.getStyleClass().remove("active");
        insuranceBtn.getStyleClass().remove("active");
        chatBtn.getStyleClass().remove("active");
        settingsBtn.getStyleClass().remove("active");
        
        // Set active button
        activeButton.getStyleClass().add("active");
    }
    
    @FXML
    private void showDashboard() {
        mainContainer.setCenter(dashboardView.getView());
        setActiveButton(homeBtn);
        updateStatus("Dashboard loaded");
    }
    
    private void showMessage(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void updateStatus(String message) {
        statusLabel.setText(message);
    }
}
