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
 * Insurance Claim Prediction View
 */
public class InsurancePredictionView {
    
    private VBox view;
    private ComboBox<String> cropComboBox;
    private ComboBox<String> regionComboBox;
    private ComboBox<String> weatherComboBox;
    private ComboBox<String> soilComboBox;
    private TextField cropLossField;
    private TextField claimAmountField;
    private TextField historicalClaimsField;
    private TextField userIdField;
    private TextArea resultArea;
    private Button predictBtn;
    private Button clearBtn;
    
    public InsurancePredictionView() {
        createView();
    }
    
    private void createView() {
        view = new VBox(20);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Text title = new Text("Insurance Claim Prediction");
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
        
        Text sectionTitle = new Text("Claim Information");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(10);
        formGrid.setAlignment(Pos.CENTER);
        
        // Crop type
        formGrid.add(new Label("Crop Type:"), 0, 0);
        cropComboBox = new ComboBox<>();
        cropComboBox.getItems().addAll("Wheat", "Corn", "Soybean", "Rice", "Potato", "Tomato", "Cotton", "Sugar_Cane", "Barley", "Oats");
        cropComboBox.setValue("Wheat");
        formGrid.add(cropComboBox, 1, 0);
        
        // Crop loss percentage
        formGrid.add(new Label("Crop Loss (%):"), 0, 1);
        cropLossField = new TextField("15.5");
        formGrid.add(cropLossField, 1, 1);
        
        // Region
        formGrid.add(new Label("Region:"), 0, 2);
        regionComboBox = new ComboBox<>();
        regionComboBox.getItems().addAll("California", "Texas", "Iowa", "Kansas", "Nebraska", "Illinois", "Minnesota", "Indiana", "Louisiana", "Idaho", "Florida", "Georgia", "North_Dakota", "Wisconsin", "Montana", "Ohio", "Michigan", "Arkansas", "Maine", "Alabama", "South_Carolina", "Utah", "Oregon", "Tennessee", "North_Carolina", "Mississippi", "New_York", "New_Jersey", "Hawaii", "Alaska", "Vermont");
        regionComboBox.setValue("California");
        formGrid.add(regionComboBox, 1, 2);
        
        // Claim amount
        formGrid.add(new Label("Claim Amount ($):"), 0, 3);
        claimAmountField = new TextField("2500.00");
        formGrid.add(claimAmountField, 1, 3);
        
        // Historical claims
        formGrid.add(new Label("Historical Claims:"), 0, 4);
        historicalClaimsField = new TextField("0");
        formGrid.add(historicalClaimsField, 1, 4);
        
        // Weather condition
        formGrid.add(new Label("Weather Condition:"), 0, 5);
        weatherComboBox = new ComboBox<>();
        weatherComboBox.getItems().addAll("Normal", "Drought", "Flood", "Hurricane", "Storm");
        weatherComboBox.setValue("Normal");
        formGrid.add(weatherComboBox, 1, 5);
        
        // Soil condition
        formGrid.add(new Label("Soil Condition:"), 0, 6);
        soilComboBox = new ComboBox<>();
        soilComboBox.getItems().addAll("Good", "Fair", "Poor");
        soilComboBox.setValue("Good");
        formGrid.add(soilComboBox, 1, 6);
        
        // User ID
        formGrid.add(new Label("User ID (optional):"), 0, 7);
        userIdField = new TextField("1");
        formGrid.add(userIdField, 1, 7);
        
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
        
        section.getChildren().addAll(sectionTitle, resultArea);
        return section;
    }
    
    private HBox createButtonContainer() {
        HBox container = new HBox(15);
        container.setAlignment(Pos.CENTER);
        
        predictBtn = new Button("Predict Claim");
        predictBtn.getStyleClass().add("primary-button");
        predictBtn.setOnAction(e -> predictClaim());
        
        clearBtn = new Button("Clear Form");
        clearBtn.getStyleClass().add("secondary-button");
        clearBtn.setOnAction(e -> clearForm());
        
        container.getChildren().addAll(predictBtn, clearBtn);
        return container;
    }
    
    private void predictClaim() {
        try {
            // Validate inputs
            if (!validateInputs()) {
                return;
            }
            
            // Prepare data
            Map<String, Object> data = new HashMap<>();
            data.put("crop_type", cropComboBox.getValue());
            data.put("crop_loss_percentage", Double.parseDouble(cropLossField.getText()));
            data.put("region", regionComboBox.getValue());
            data.put("claim_amount", Double.parseDouble(claimAmountField.getText()));
            data.put("historical_claims", Integer.parseInt(historicalClaimsField.getText()));
            data.put("weather_condition", weatherComboBox.getValue());
            data.put("soil_condition", soilComboBox.getValue());
            
            if (!userIdField.getText().isEmpty()) {
                data.put("user_id", Integer.parseInt(userIdField.getText()));
            }
            
            // Disable button during prediction
            predictBtn.setDisable(true);
            predictBtn.setText("Predicting...");
            
            // Make API call in background thread
            new Thread(() -> {
                try {
                    JsonObject response = APIUtils.predictClaim(data);
                    
                    javafx.application.Platform.runLater(() -> {
                        if (response.get("success").getAsBoolean()) {
                            displayResults(response.getAsJsonObject("prediction"));
                        } else {
                            resultArea.setText("Error: " + response.get("error").getAsString());
                        }
                        
                        predictBtn.setDisable(false);
                        predictBtn.setText("Predict Claim");
                    });
                    
                } catch (IOException e) {
                    javafx.application.Platform.runLater(() -> {
                        resultArea.setText("Error: Failed to connect to API - " + e.getMessage());
                        predictBtn.setDisable(false);
                        predictBtn.setText("Predict Claim");
                    });
                }
            }).start();
            
        } catch (NumberFormatException e) {
            resultArea.setText("Error: Please enter valid numeric values for all fields.");
        }
    }
    
    private boolean validateInputs() {
        try {
            Double.parseDouble(cropLossField.getText());
            Double.parseDouble(claimAmountField.getText());
            Integer.parseInt(historicalClaimsField.getText());
            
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
        result.append("=== INSURANCE CLAIM PREDICTION RESULTS ===\n\n");
        
        String predictionResult = prediction.get("prediction").getAsString();
        String claimStatus = prediction.get("claim_status").getAsString();
        double probability = prediction.get("probability").getAsDouble();
        double confidence = prediction.get("confidence").getAsDouble();
        
        result.append("Prediction: ").append(predictionResult).append("\n");
        result.append("Claim Status: ").append(claimStatus).append("\n");
        result.append("Approval Probability: ").append(String.format("%.2f%%", probability * 100)).append("\n");
        result.append("Confidence: ").append(String.format("%.2f%%", confidence * 100)).append("\n\n");
        
        result.append("Status Probabilities:\n");
        JsonObject probabilities = prediction.getAsJsonObject("probabilities");
        result.append("  • Approved: ").append(String.format("%.2f%%", probabilities.get("Approved").getAsDouble() * 100)).append("\n");
        result.append("  • Pending: ").append(String.format("%.2f%%", probabilities.get("Pending").getAsDouble() * 100)).append("\n");
        result.append("  • Rejected: ").append(String.format("%.2f%%", probabilities.get("Rejected").getAsDouble() * 100)).append("\n\n");
        
        result.append("Recommendations:\n");
        if (probability > 0.7) {
            result.append("  • High probability of approval\n");
            result.append("  • Submit claim with confidence\n");
            result.append("  • Ensure all documentation is complete\n");
        } else if (probability > 0.4) {
            result.append("  • Moderate probability of approval\n");
            result.append("  • Review claim details carefully\n");
            result.append("  • Consider additional supporting evidence\n");
        } else {
            result.append("  • Low probability of approval\n");
            result.append("  • Review claim criteria and requirements\n");
            result.append("  • Consider consulting with insurance agent\n");
        }
        
        resultArea.setText(result.toString());
    }
    
    private void clearForm() {
        cropComboBox.setValue("Wheat");
        cropLossField.setText("15.5");
        regionComboBox.setValue("California");
        claimAmountField.setText("2500.00");
        historicalClaimsField.setText("0");
        weatherComboBox.setValue("Normal");
        soilComboBox.setValue("Good");
        userIdField.setText("1");
        resultArea.clear();
    }
    
    public VBox getView() {
        return view;
    }
}
