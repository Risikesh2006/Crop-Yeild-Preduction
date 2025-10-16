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
import java.util.HashMap;
import java.util.Map;

/**
 * Crop Risk Prediction View
 */
public class RiskPredictionView {
    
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
    private Button predictBtn;
    private Button clearBtn;
    
    public RiskPredictionView() {
        createView();
    }
    
    private void createView() {
        view = new VBox(20);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Text title = new Text("Crop Risk Prediction");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        // Input form
        VBox formSection = createFormSection();
        
        // Result section
        VBox resultSection = createResultSection();
        
        // Action buttons
        HBox buttonContainer = createButtonContainer();
        
        view.getChildren().addAll(title, formSection, resultSection, buttonContainer);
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
        formGrid.add(rainfallField, 1, 2);
        
        // Temperature
        formGrid.add(new Label("Temperature (°C):"), 0, 3);
        temperatureField = new TextField("22.3");
        formGrid.add(temperatureField, 1, 3);
        
        // Humidity
        formGrid.add(new Label("Humidity (%):"), 0, 4);
        humidityField = new TextField("65.2");
        formGrid.add(humidityField, 1, 4);
        
        // pH Level
        formGrid.add(new Label("pH Level:"), 0, 5);
        phField = new TextField("6.8");
        formGrid.add(phField, 1, 5);
        
        // Pest Pressure
        formGrid.add(new Label("Pest Pressure (0-1):"), 0, 6);
        pestPressureField = new TextField("0.2");
        formGrid.add(pestPressureField, 1, 6);
        
        // Disease Risk
        formGrid.add(new Label("Disease Risk (0-1):"), 0, 7);
        diseaseRiskField = new TextField("0.1");
        formGrid.add(diseaseRiskField, 1, 7);
        
        // Drought Risk
        formGrid.add(new Label("Drought Risk (0-1):"), 0, 8);
        droughtRiskField = new TextField("0.1");
        formGrid.add(droughtRiskField, 1, 8);
        
        // Flood Risk
        formGrid.add(new Label("Flood Risk (0-1):"), 0, 9);
        floodRiskField = new TextField("0.1");
        formGrid.add(floodRiskField, 1, 9);
        
        // User ID
        formGrid.add(new Label("User ID (optional):"), 0, 10);
        userIdField = new TextField("1");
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
        resultArea.setPrefRowCount(8);
        resultArea.setEditable(false);
        resultArea.getStyleClass().add("result-text-area");
        
        section.getChildren().addAll(sectionTitle, resultArea);
        return section;
    }
    
    private HBox createButtonContainer() {
        HBox container = new HBox(15);
        container.setAlignment(Pos.CENTER);
        
        predictBtn = new Button("Predict Risk");
        predictBtn.getStyleClass().add("primary-button");
        predictBtn.setOnAction(e -> predictRisk());
        
        clearBtn = new Button("Clear Form");
        clearBtn.getStyleClass().add("secondary-button");
        clearBtn.setOnAction(e -> clearForm());
        
        container.getChildren().addAll(predictBtn, clearBtn);
        return container;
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
            
            // Disable button during prediction
            predictBtn.setDisable(true);
            predictBtn.setText("Predicting...");
            
            // Make API call in background thread
            new Thread(() -> {
                try {
                    JsonObject response = APIUtils.predictRisk(data);
                    
                    javafx.application.Platform.runLater(() -> {
                        if (response.get("success").getAsBoolean()) {
                            displayResults(response.getAsJsonObject("prediction"));
                        } else {
                            resultArea.setText("Error: " + response.get("error").getAsString());
                        }
                        
                        predictBtn.setDisable(false);
                        predictBtn.setText("Predict Risk");
                    });
                    
                } catch (IOException e) {
                    javafx.application.Platform.runLater(() -> {
                        resultArea.setText("Error: Failed to connect to API - " + e.getMessage());
                        predictBtn.setDisable(false);
                        predictBtn.setText("Predict Risk");
                    });
                }
            }).start();
            
        } catch (NumberFormatException e) {
            resultArea.setText("Error: Please enter valid numeric values for all fields.");
        }
    }
    
    private boolean validateInputs() {
        try {
            Double.parseDouble(rainfallField.getText());
            Double.parseDouble(temperatureField.getText());
            Double.parseDouble(humidityField.getText());
            Double.parseDouble(phField.getText());
            Double.parseDouble(pestPressureField.getText());
            Double.parseDouble(diseaseRiskField.getText());
            Double.parseDouble(droughtRiskField.getText());
            Double.parseDouble(floodRiskField.getText());
            
            if (!userIdField.getText().isEmpty()) {
                Integer.parseInt(userIdField.getText());
            }
            
            return true;
        } catch (NumberFormatException e) {
            resultArea.setText("Error: Please enter valid numeric values for all fields.");
            return false;
        }
    }
    
    private void displayResults(JsonObject prediction) {
        StringBuilder result = new StringBuilder();
        result.append("=== CROP RISK PREDICTION RESULTS ===\n\n");
        
        result.append("Risk Level: ").append(prediction.get("risk_level").getAsString()).append("\n");
        result.append("Confidence: ").append(String.format("%.2f%%", prediction.get("confidence").getAsDouble() * 100)).append("\n\n");
        
        result.append("Risk Probabilities:\n");
        JsonObject probabilities = prediction.getAsJsonObject("probabilities");
        result.append("  • Low Risk: ").append(String.format("%.2f%%", probabilities.get("Low").getAsDouble() * 100)).append("\n");
        result.append("  • Medium Risk: ").append(String.format("%.2f%%", probabilities.get("Medium").getAsDouble() * 100)).append("\n");
        result.append("  • High Risk: ").append(String.format("%.2f%%", probabilities.get("High").getAsDouble() * 100)).append("\n");
        result.append("  • Critical Risk: ").append(String.format("%.2f%%", probabilities.get("Critical").getAsDouble() * 100)).append("\n");
        
        resultArea.setText(result.toString());
    }
    
    private void clearForm() {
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
    }
    
    public VBox getView() {
        return view;
    }
}
