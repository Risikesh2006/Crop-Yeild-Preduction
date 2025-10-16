package com.cropprediction.views;

import com.cropprediction.utils.EnhancedAPIUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.concurrent.Task;
import javafx.scene.paint.Color;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Enhanced Risk Prediction View with complete data flow demonstration
 */
public class EnhancedRiskPredictionView {
    
    private VBox view;
    private ComboBox<String> cropComboBox;
    private ComboBox<String> soilComboBox;
    private TextField rainfallField;
    private TextField temperatureField;
    private TextField humidityField;
    private TextField phField;
    private TextField pestPressureField;
    private TextField diseaseRiskField;
    private TextField droughtRiskField;
    private TextField floodRiskField;
    private TextField userIdField;
    private TextArea resultArea;
    private TextArea requestLogArea;
    private Button predictBtn;
    private Button clearBtn;
    private Button testConnectionBtn;
    private ProgressIndicator progressIndicator;
    private Label statusLabel;
    private Label timestampLabel;
    
    public EnhancedRiskPredictionView() {
        createView();
    }
    
    private void createView() {
        view = new VBox(20);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Text title = new Text("Enhanced Crop Risk Prediction");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setFill(Color.valueOf("#2c3e50"));
        
        // Status section
        VBox statusSection = createStatusSection();
        
        // Input form
        VBox formSection = createFormSection();
        
        // Result section
        VBox resultSection = createResultSection();
        
        // Request log section
        VBox logSection = createLogSection();
        
        // Action buttons
        HBox buttonContainer = createButtonContainer();
        
        view.getChildren().addAll(title, statusSection, formSection, resultSection, logSection, buttonContainer);
    }
    
    private VBox createStatusSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("status-section");
        
        HBox statusContainer = new HBox(20);
        statusContainer.setAlignment(Pos.CENTER);
        
        statusLabel = new Label("Ready");
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        statusLabel.setTextFill(Color.GREEN);
        
        timestampLabel = new Label("Last updated: Never");
        timestampLabel.setFont(Font.font("Arial", 12));
        timestampLabel.setTextFill(Color.GRAY);
        
        statusContainer.getChildren().addAll(statusLabel, timestampLabel);
        section.getChildren().add(statusContainer);
        
        return section;
    }
    
    private VBox createFormSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(20));
        section.getStyleClass().add("form-section");
        
        Text sectionTitle = new Text("Input Parameters");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(10);
        formGrid.setAlignment(Pos.CENTER);
        
        // Crop selection
        formGrid.add(new Label("Crop Type:"), 0, 0);
        cropComboBox = new ComboBox<>();
        cropComboBox.getItems().addAll("Wheat", "Corn", "Soybean", "Rice", "Potato", "Tomato", "Cotton", "Sugar_Cane", "Barley", "Oats");
        cropComboBox.setValue("Wheat");
        formGrid.add(cropComboBox, 1, 0);
        
        // Soil type
        formGrid.add(new Label("Soil Type:"), 0, 1);
        soilComboBox = new ComboBox<>();
        soilComboBox.getItems().addAll("Loamy", "Clay", "Sandy");
        soilComboBox.setValue("Loamy");
        formGrid.add(soilComboBox, 1, 1);
        
        // Rainfall
        formGrid.add(new Label("Rainfall (mm):"), 0, 2);
        rainfallField = new TextField("450.5");
        rainfallField.setPromptText("0-2000");
        formGrid.add(rainfallField, 1, 2);
        
        // Temperature
        formGrid.add(new Label("Temperature (°C):"), 0, 3);
        temperatureField = new TextField("22.3");
        temperatureField.setPromptText("-50 to 60");
        formGrid.add(temperatureField, 1, 3);
        
        // Humidity
        formGrid.add(new Label("Humidity (%):"), 0, 4);
        humidityField = new TextField("65.2");
        humidityField.setPromptText("0-100");
        formGrid.add(humidityField, 1, 4);
        
        // pH Level
        formGrid.add(new Label("pH Level:"), 0, 5);
        phField = new TextField("6.8");
        phField.setPromptText("0-14");
        formGrid.add(phField, 1, 5);
        
        // Pest Pressure
        formGrid.add(new Label("Pest Pressure (0-1):"), 0, 6);
        pestPressureField = new TextField("0.2");
        pestPressureField.setPromptText("0-1");
        formGrid.add(pestPressureField, 1, 6);
        
        // Disease Risk
        formGrid.add(new Label("Disease Risk (0-1):"), 0, 7);
        diseaseRiskField = new TextField("0.1");
        diseaseRiskField.setPromptText("0-1");
        formGrid.add(diseaseRiskField, 1, 7);
        
        // Drought Risk
        formGrid.add(new Label("Drought Risk (0-1):"), 0, 8);
        droughtRiskField = new TextField("0.1");
        droughtRiskField.setPromptText("0-1");
        formGrid.add(droughtRiskField, 1, 8);
        
        // Flood Risk
        formGrid.add(new Label("Flood Risk (0-1):"), 0, 9);
        floodRiskField = new TextField("0.1");
        floodRiskField.setPromptText("0-1");
        formGrid.add(floodRiskField, 1, 9);
        
        // User ID
        formGrid.add(new Label("User ID (optional):"), 0, 10);
        userIdField = new TextField("1");
        userIdField.setPromptText("Optional");
        formGrid.add(userIdField, 1, 10);
        
        section.getChildren().addAll(sectionTitle, formGrid);
        return section;
    }
    
    private VBox createResultSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(20));
        section.getStyleClass().add("result-section");
        
        Text sectionTitle = new Text("Prediction Results");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        resultArea = new TextArea();
        resultArea.setPrefRowCount(10);
        resultArea.setEditable(false);
        resultArea.getStyleClass().add("result-text-area");
        
        // Progress indicator
        progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        progressIndicator.setPrefSize(30, 30);
        
        HBox resultContainer = new HBox(10);
        resultContainer.getChildren().addAll(resultArea, progressIndicator);
        
        section.getChildren().addAll(sectionTitle, resultContainer);
        return section;
    }
    
    private VBox createLogSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(20));
        section.getStyleClass().add("log-section");
        
        Text sectionTitle = new Text("Request/Response Log");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        requestLogArea = new TextArea();
        requestLogArea.setPrefRowCount(6);
        requestLogArea.setEditable(false);
        requestLogArea.getStyleClass().add("log-text-area");
        requestLogArea.setText("Request/Response log will appear here...\n");
        
        section.getChildren().addAll(sectionTitle, requestLogArea);
        return section;
    }
    
    private HBox createButtonContainer() {
        HBox container = new HBox(15);
        container.setAlignment(Pos.CENTER);
        
        testConnectionBtn = new Button("Test Connection");
        testConnectionBtn.getStyleClass().add("secondary-button");
        testConnectionBtn.setOnAction(e -> testConnection());
        
        predictBtn = new Button("Predict Risk");
        predictBtn.getStyleClass().add("primary-button");
        predictBtn.setOnAction(e -> predictRisk());
        
        clearBtn = new Button("Clear All");
        clearBtn.getStyleClass().add("secondary-button");
        clearBtn.setOnAction(e -> clearAll());
        
        container.getChildren().addAll(testConnectionBtn, predictBtn, clearBtn);
        return container;
    }
    
    private void testConnection() {
        updateStatus("Testing connection...", Color.ORANGE);
        logMessage("Testing backend connection...");
        
        Task<String> connectionTask = new Task<String>() {
            @Override
            protected String call() throws Exception {
                return EnhancedAPIUtils.healthCheck();
            }
            
            @Override
            protected void succeeded() {
                String response = getValue();
                updateStatus("Connection successful", Color.GREEN);
                logMessage("✅ Connection successful");
                logMessage("Response: " + response);
                showAlert("Connection Test", "✅ Backend connection successful!\n\nResponse: " + response);
            }
            
            @Override
            protected void failed() {
                Throwable exception = getException();
                updateStatus("Connection failed", Color.RED);
                logMessage("❌ Connection failed: " + exception.getMessage());
                showAlert("Connection Test", "❌ Backend connection failed!\n\nError: " + exception.getMessage());
            }
        };
        
        Thread thread = new Thread(connectionTask);
        thread.setDaemon(true);
        thread.start();
    }
    
    private void predictRisk() {
        try {
            // Validate inputs
            if (!validateInputs()) {
                return;
            }
            
            // Prepare data
            Map<String, Object> data = new HashMap<>();
            data.put("crop_name", cropComboBox.getValue());
            data.put("soil_type", soilComboBox.getValue());
            data.put("rainfall", Double.parseDouble(rainfallField.getText()));
            data.put("temperature", Double.parseDouble(temperatureField.getText()));
            data.put("humidity", Double.parseDouble(humidityField.getText()));
            data.put("ph_level", Double.parseDouble(phField.getText()));
            data.put("pest_pressure", Double.parseDouble(pestPressureField.getText()));
            data.put("disease_risk", Double.parseDouble(diseaseRiskField.getText()));
            data.put("drought_risk", Double.parseDouble(droughtRiskField.getText()));
            data.put("flood_risk", Double.parseDouble(floodRiskField.getText()));
            
            if (!userIdField.getText().isEmpty()) {
                data.put("user_id", Integer.parseInt(userIdField.getText()));
            }
            
            // Log request data
            logMessage("=== SENDING REQUEST ===");
            logMessage("Endpoint: POST /predict_risk");
            logMessage("Data: " + data.toString());
            
            // Disable button and show progress
            predictBtn.setDisable(true);
            progressIndicator.setVisible(true);
            updateStatus("Predicting...", Color.ORANGE);
            resultArea.setText("Predicting crop risk... Please wait.");
            
            // Make API call in background thread
            Task<String> predictionTask = new Task<String>() {
                @Override
                protected String call() throws Exception {
                    return EnhancedAPIUtils.predictRisk(data);
                }
                
                @Override
                protected void succeeded() {
                    String response = getValue();
                    logMessage("=== RECEIVED RESPONSE ===");
                    logMessage("Response: " + response);
                    displayResults(response);
                    predictBtn.setDisable(false);
                    progressIndicator.setVisible(false);
                    updateStatus("Prediction complete", Color.GREEN);
                }
                
                @Override
                protected void failed() {
                    Throwable exception = getException();
                    logMessage("=== ERROR OCCURRED ===");
                    logMessage("Error: " + exception.getMessage());
                    resultArea.setText("Error: " + exception.getMessage());
                    predictBtn.setDisable(false);
                    progressIndicator.setVisible(false);
                    updateStatus("Prediction failed", Color.RED);
                }
            };
            
            Thread thread = new Thread(predictionTask);
            thread.setDaemon(true);
            thread.start();
            
        } catch (NumberFormatException e) {
            resultArea.setText("Error: Please enter valid numeric values for all fields.");
            updateStatus("Validation error", Color.RED);
        } catch (Exception e) {
            resultArea.setText("Error: " + e.getMessage());
            updateStatus("Error", Color.RED);
        }
    }
    
    private boolean validateInputs() {
        try {
            // Validate numeric fields
            double rainfall = Double.parseDouble(rainfallField.getText());
            double temperature = Double.parseDouble(temperatureField.getText());
            double humidity = Double.parseDouble(humidityField.getText());
            double ph = Double.parseDouble(phField.getText());
            double pestPressure = Double.parseDouble(pestPressureField.getText());
            double diseaseRisk = Double.parseDouble(diseaseRiskField.getText());
            double droughtRisk = Double.parseDouble(droughtRiskField.getText());
            double floodRisk = Double.parseDouble(floodRiskField.getText());
            
            // Range validation
            if (rainfall < 0 || rainfall > 2000) {
                showAlert("Validation Error", "Rainfall must be between 0 and 2000 mm");
                return false;
            }
            if (temperature < -50 || temperature > 60) {
                showAlert("Validation Error", "Temperature must be between -50 and 60°C");
                return false;
            }
            if (humidity < 0 || humidity > 100) {
                showAlert("Validation Error", "Humidity must be between 0 and 100%");
                return false;
            }
            if (ph < 0 || ph > 14) {
                showAlert("Validation Error", "pH level must be between 0 and 14");
                return false;
            }
            if (pestPressure < 0 || pestPressure > 1) {
                showAlert("Validation Error", "Pest pressure must be between 0 and 1");
                return false;
            }
            if (diseaseRisk < 0 || diseaseRisk > 1) {
                showAlert("Validation Error", "Disease risk must be between 0 and 1");
                return false;
            }
            if (droughtRisk < 0 || droughtRisk > 1) {
                showAlert("Validation Error", "Drought risk must be between 0 and 1");
                return false;
            }
            if (floodRisk < 0 || floodRisk > 1) {
                showAlert("Validation Error", "Flood risk must be between 0 and 1");
                return false;
            }
            
            if (!userIdField.getText().isEmpty()) {
                Integer.parseInt(userIdField.getText());
            }
            
            return true;
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter valid numeric values for all fields.");
            return false;
        }
    }
    
    private void displayResults(String response) {
        try {
            StringBuilder result = new StringBuilder();
            result.append("=== CROP RISK PREDICTION RESULTS ===\n");
            result.append("Timestamp: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");
            
            if (response.contains("\"success\":true") || response.contains("risk_level")) {
                result.append("✅ Prediction successful!\n\n");
                
                // Extract risk level
                String riskLevel = EnhancedAPIUtils.extractJsonValue(response, "risk_level");
                if (!"N/A".equals(riskLevel)) {
                    result.append("Risk Level: ").append(riskLevel).append("\n");
                }
                
                // Extract confidence
                String confidence = EnhancedAPIUtils.extractJsonValue(response, "confidence");
                if (!"N/A".equals(confidence)) {
                    try {
                        double conf = Double.parseDouble(confidence);
                        result.append("Confidence: ").append(String.format("%.2f%%", conf * 100)).append("\n");
                    } catch (NumberFormatException e) {
                        result.append("Confidence: ").append(confidence).append("\n");
                    }
                }
                
                result.append("\n=== RECOMMENDATIONS ===\n");
                if (response.contains("Low")) {
                    result.append("• Low risk conditions detected\n");
                    result.append("• Continue current farming practices\n");
                    result.append("• Monitor conditions regularly\n");
                    result.append("• Maintain soil health\n");
                } else if (response.contains("Medium")) {
                    result.append("• Medium risk conditions detected\n");
                    result.append("• Increase monitoring frequency\n");
                    result.append("• Consider preventive measures\n");
                    result.append("• Review irrigation schedule\n");
                } else if (response.contains("High")) {
                    result.append("• High risk conditions detected\n");
                    result.append("• Implement immediate protective measures\n");
                    result.append("• Consider crop insurance\n");
                    result.append("• Consult agricultural experts\n");
                } else if (response.contains("Critical")) {
                    result.append("• Critical risk conditions detected\n");
                    result.append("• Take immediate action\n");
                    result.append("• Consider alternative crops or timing\n");
                    result.append("• Emergency response required\n");
                }
                
                result.append("\n=== NEXT STEPS ===\n");
                result.append("• Document this prediction\n");
                result.append("• Set up monitoring alerts\n");
                result.append("• Review insurance coverage\n");
                result.append("• Plan mitigation strategies\n");
                
            } else {
                result.append("❌ Prediction failed\n");
                String error = EnhancedAPIUtils.extractJsonValue(response, "error");
                if (!"N/A".equals(error)) {
                    result.append("Error: ").append(error).append("\n");
                }
            }
            
            resultArea.setText(result.toString());
            
        } catch (Exception e) {
            resultArea.setText("Error parsing response: " + e.getMessage() + "\n\nRaw response:\n" + response);
        }
    }
    
    private void updateStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setTextFill(color);
        timestampLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }
    
    private void logMessage(String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        requestLogArea.appendText("[" + timestamp + "] " + message + "\n");
        requestLogArea.setScrollTop(Double.MAX_VALUE);
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void clearAll() {
        cropComboBox.setValue("Wheat");
        soilComboBox.setValue("Loamy");
        rainfallField.setText("450.5");
        temperatureField.setText("22.3");
        humidityField.setText("65.2");
        phField.setText("6.8");
        pestPressureField.setText("0.2");
        diseaseRiskField.setText("0.1");
        droughtRiskField.setText("0.1");
        floodRiskField.setText("0.1");
        userIdField.setText("1");
        resultArea.clear();
        requestLogArea.clear();
        requestLogArea.setText("Request/Response log will appear here...\n");
        updateStatus("Ready", Color.GREEN);
    }
    
    public VBox getView() {
        return view;
    }
}
