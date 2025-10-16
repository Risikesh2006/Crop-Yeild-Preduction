package com.cropprediction.views;

import com.cropprediction.utils.SimpleAPIUtils;
import com.cropprediction.utils.JsonParser;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.concurrent.Task;
import java.util.HashMap;
import java.util.Map;

/**
 * Working Risk Prediction View with real API integration
 */
public class WorkingRiskPredictionView {
    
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
    private ProgressIndicator progressIndicator;
    
    public WorkingRiskPredictionView() {
        createView();
    }
    
    private void createView() {
        // Create main content
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Text title = new Text("Crop Risk Prediction");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        // Input form
        VBox formSection = createFormSection();
        
        // Result section
        VBox resultSection = createResultSection();
        
        // Action buttons
        HBox buttonContainer = createButtonContainer();
        
        mainContent.getChildren().addAll(title, formSection, resultSection, buttonContainer);
        
        // Wrap in ScrollPane
        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        // Create the main view container
        view = new VBox();
        view.getChildren().add(scrollPane);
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
        
        // Progress indicator
        progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        
        HBox resultContainer = new HBox(10);
        resultContainer.getChildren().addAll(resultArea, progressIndicator);
        
        section.getChildren().addAll(sectionTitle, resultContainer);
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
            
            // Disable button and show progress
            predictBtn.setDisable(true);
            progressIndicator.setVisible(true);
            resultArea.setText("Predicting crop risk... Please wait.");
            
            // Make API call in background thread
            Task<String> predictionTask = new Task<String>() {
                @Override
                protected String call() throws Exception {
                    return SimpleAPIUtils.predictRisk(data);
                }
                
                @Override
                protected void succeeded() {
                    String response = getValue();
                    displayResults(response);
                    predictBtn.setDisable(false);
                    progressIndicator.setVisible(false);
                }
                
                @Override
                protected void failed() {
                    Throwable exception = getException();
                    resultArea.setText("Error: " + exception.getMessage());
                    predictBtn.setDisable(false);
                    progressIndicator.setVisible(false);
                }
            };
            
            Thread thread = new Thread(predictionTask);
            thread.setDaemon(true);
            thread.start();
            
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
    
    private void displayResults(String response) {
        try {
            // Parse the JSON response using improved parser
            StringBuilder result = new StringBuilder();
            result.append("=== CROP RISK PREDICTION RESULTS ===\n\n");
            
            // Use improved JSON parser to check for success
            if (JsonParser.isSuccess(response)) {
                result.append("✅ Prediction successful!\n\n");
                
                // Extract risk level from nested prediction object
                String riskLevel = JsonParser.extractValue(response, "prediction.risk_level");
                if (!"N/A".equals(riskLevel)) {
                    result.append("Risk Level: ").append(riskLevel).append("\n");
                }
                
                // Extract confidence from nested prediction object
                String confidence = JsonParser.extractValue(response, "prediction.confidence");
                if (!"N/A".equals(confidence)) {
                    try {
                        double conf = Double.parseDouble(confidence);
                        result.append("Confidence: ").append(String.format("%.2f%%", conf * 100)).append("\n");
                    } catch (NumberFormatException e) {
                        result.append("Confidence: ").append(confidence).append("\n");
                    }
                }
                
                result.append("\n=== RECOMMENDATIONS ===\n");
                if (riskLevel.contains("Low")) {
                    result.append("• Low risk conditions detected\n");
                    result.append("• Continue current farming practices\n");
                    result.append("• Monitor conditions regularly\n");
                    result.append("• Maintain soil health\n");
                } else if (riskLevel.contains("Medium")) {
                    result.append("• Medium risk conditions detected\n");
                    result.append("• Increase monitoring frequency\n");
                    result.append("• Consider preventive measures\n");
                    result.append("• Review irrigation schedule\n");
                } else if (riskLevel.contains("High")) {
                    result.append("• High risk conditions detected\n");
                    result.append("• Implement immediate protective measures\n");
                    result.append("• Consider crop insurance\n");
                    result.append("• Consult agricultural experts\n");
                } else if (riskLevel.contains("Critical")) {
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
                String error = JsonParser.extractError(response);
                result.append("Error: ").append(error).append("\n");
                
                result.append("\n=== TROUBLESHOOTING ===\n");
                result.append("• Check your internet connection\n");
                result.append("• Verify backend server is running\n");
                result.append("• Ensure all required fields are filled\n");
                result.append("• Try again in a few moments\n");
            }
            
            resultArea.setText(result.toString());
            
        } catch (Exception e) {
            resultArea.setText("Error parsing response: " + e.getMessage() + "\n\nRaw response:\n" + response);
        }
    }
    
    private String extractValue(String json, String key) {
        try {
            String searchKey = "\"" + key + "\"";
            int startIndex = json.indexOf(searchKey);
            if (startIndex == -1) return "N/A";
            
            startIndex = json.indexOf(":", startIndex) + 1;
            while (startIndex < json.length() && Character.isWhitespace(json.charAt(startIndex))) {
                startIndex++;
            }
            
            int endIndex = startIndex;
            if (json.charAt(startIndex) == '"') {
                startIndex++;
                endIndex = json.indexOf('"', startIndex);
            } else {
                while (endIndex < json.length() && json.charAt(endIndex) != ',' && json.charAt(endIndex) != '}') {
                    endIndex++;
                }
            }
            
            return json.substring(startIndex, endIndex).trim();
        } catch (Exception e) {
            return "N/A";
        }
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
