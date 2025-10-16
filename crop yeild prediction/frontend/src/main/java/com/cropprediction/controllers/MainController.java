package com.cropprediction.controllers;

import com.cropprediction.utils.APIUtils;
import com.cropprediction.views.*;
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
 * Main Controller for the application
 * Handles navigation between different views
 */
public class MainController implements Initializable {
    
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
    
    private DashboardView dashboardView;
    private RiskPredictionView riskView;
    private YieldPredictionView yieldView;
    private InsurancePredictionView insuranceView;
    private ChatView chatView;
    private SettingsView settingsView;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeViews();
        setupNavigation();
        showDashboard();
        updateStatus("Application started successfully");
    }
    
    private void initializeViews() {
        dashboardView = new DashboardView();
        riskView = new RiskPredictionView();
        yieldView = new YieldPredictionView();
        insuranceView = new InsurancePredictionView();
        chatView = new ChatView();
        settingsView = new SettingsView();
    }
    
    private void setupNavigation() {
        // Set button styles and event handlers
        homeBtn.setOnAction(e -> showDashboard());
        riskBtn.setOnAction(e -> showRiskPrediction());
        yieldBtn.setOnAction(e -> showYieldPrediction());
        insuranceBtn.setOnAction(e -> showInsurancePrediction());
        chatBtn.setOnAction(e -> showChat());
        settingsBtn.setOnAction(e -> showSettings());
        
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
    
    @FXML
    private void showRiskPrediction() {
        mainContainer.setCenter(riskView.getView());
        setActiveButton(riskBtn);
        updateStatus("Crop Risk Prediction loaded");
    }
    
    @FXML
    private void showYieldPrediction() {
        mainContainer.setCenter(yieldView.getView());
        setActiveButton(yieldBtn);
        updateStatus("Yield Prediction loaded");
    }
    
    @FXML
    private void showInsurancePrediction() {
        mainContainer.setCenter(insuranceView.getView());
        setActiveButton(insuranceBtn);
        updateStatus("Insurance Claim Prediction loaded");
    }
    
    @FXML
    private void showChat() {
        mainContainer.setCenter(chatView.getView());
        setActiveButton(chatBtn);
        updateStatus("AI Chatbot loaded");
    }
    
    @FXML
    private void showSettings() {
        mainContainer.setCenter(settingsView.getView());
        setActiveButton(settingsBtn);
        updateStatus("Settings loaded");
    }
    
    private void updateStatus(String message) {
        statusLabel.setText(message);
    }
}
