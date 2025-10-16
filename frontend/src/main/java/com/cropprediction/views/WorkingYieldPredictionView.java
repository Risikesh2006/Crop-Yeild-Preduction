package com.cropprediction.views;

import com.cropprediction.utils.SimpleAPIUtils;
import com.cropprediction.utils.JsonParser;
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
 * Working Yield Prediction View with real API integration
 */
public class WorkingYieldPredictionView {
    
    private VBox view;
    private ComboBox<String> cropComboBox;
    private ComboBox<String> soilComboBox;
    private ComboBox<String> seasonComboBox;
    private TextField rainfallField;
    private TextField temperatureField;
    private TextField humidityField;
    private TextField phField;
    private TextField nitrogenField;
    private TextField phosphorusField;
    private TextField potassiumField;
    private TextField yearField;
    private TextField userIdField;
    private TextArea resultArea;
    private Button predictBtn;
    private Button clearBtn;
    private ProgressIndicator progressIndicator;
    
    public WorkingYieldPredictionView() {
        createView();
    }
    
    private void createView() {
        // Create main content
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Text title = new Text("Crop Yield Prediction");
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
        
        // Season
        formGrid.add(new Label("Season:"), 0, 2);
        seasonComboBox = new ComboBox<>();
        seasonComboBox.getItems().addAll("Spring", "Summer", "Fall", "Winter");
        seasonComboBox.setValue("Spring");
        formGrid.add(seasonComboBox, 1, 2);
        
        // Year
        formGrid.add(new Label("Year:"), 0, 3);
        yearField = new TextField("2024");
        formGrid.add(yearField, 1, 3);
        
        // Rainfall
        formGrid.add(new Label("Rainfall (mm):"), 0, 4);
        rainfallField = new TextField("450.5");
        formGrid.add(rainfallField, 1, 4);
        
        // Temperature
        formGrid.add(new Label("Temperature (°C):"), 0, 5);
        temperatureField = new TextField("22.3");
        formGrid.add(temperatureField, 1, 5);
        
        // Humidity
        formGrid.add(new Label("Humidity (%):"), 0, 6);
        humidityField = new TextField("65.2");
        formGrid.add(humidityField, 1, 6);
        
        // pH Level
        formGrid.add(new Label("pH Level:"), 0, 7);
        phField = new TextField("6.8");
        formGrid.add(phField, 1, 7);
        
        // Nitrogen Level
        formGrid.add(new Label("Nitrogen Level (ppm):"), 0, 8);
        nitrogenField = new TextField("45.2");
        formGrid.add(nitrogenField, 1, 8);
        
        // Phosphorus Level
        formGrid.add(new Label("Phosphorus Level (ppm):"), 0, 9);
        phosphorusField = new TextField("12.8");
        formGrid.add(phosphorusField, 1, 9);
        
        // Potassium Level
        formGrid.add(new Label("Potassium Level (ppm):"), 0, 10);
        potassiumField = new TextField("18.5");
        formGrid.add(potassiumField, 1, 10);
        
        // User ID
        formGrid.add(new Label("User ID (optional):"), 0, 11);
        userIdField = new TextField("1");
        formGrid.add(userIdField, 1, 11);
        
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
        
        predictBtn = new Button("Predict Yield");
        predictBtn.getStyleClass().add("primary-button");
        predictBtn.setOnAction(e -> predictYield());
        
        clearBtn = new Button("Clear Form");
        clearBtn.getStyleClass().add("secondary-button");
        clearBtn.setOnAction(e -> clearForm());
        
        container.getChildren().addAll(predictBtn, clearBtn);
        return container;
    }
    
    private void predictYield() {
        try {
            // Validate inputs
            if (!validateInputs()) {
                return;
            }
            
            // Prepare data
            Map<String, Object> data = new HashMap<>();
            data.put("crop_name", cropComboBox.getValue());
            data.put("soil_type", soilComboBox.getValue());
            data.put("season", seasonComboBox.getValue());
            data.put("year", Integer.parseInt(yearField.getText()));
            data.put("rainfall", Double.parseDouble(rainfallField.getText()));
            data.put("temperature", Double.parseDouble(temperatureField.getText()));
            data.put("humidity", Double.parseDouble(humidityField.getText()));
            data.put("ph_level", Double.parseDouble(phField.getText()));
            data.put("nitrogen_level", Double.parseDouble(nitrogenField.getText()));
            data.put("phosphorus_level", Double.parseDouble(phosphorusField.getText()));
            data.put("potassium_level", Double.parseDouble(potassiumField.getText()));
            
            if (!userIdField.getText().isEmpty()) {
                data.put("user_id", Integer.parseInt(userIdField.getText()));
            }
            
            // Disable button and show progress
            predictBtn.setDisable(true);
            progressIndicator.setVisible(true);
            resultArea.setText("Predicting crop yield... Please wait.");
            
            // Make API call in background thread
            Task<String> predictionTask = new Task<String>() {
                @Override
                protected String call() throws Exception {
                    return SimpleAPIUtils.predictYield(data);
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
            Integer.parseInt(yearField.getText());
            Double.parseDouble(rainfallField.getText());
            Double.parseDouble(temperatureField.getText());
            Double.parseDouble(humidityField.getText());
            Double.parseDouble(phField.getText());
            Double.parseDouble(nitrogenField.getText());
            Double.parseDouble(phosphorusField.getText());
            Double.parseDouble(potassiumField.getText());
            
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
            StringBuilder result = new StringBuilder();
            result.append("=== CROP YIELD PREDICTION RESULTS ===\n\n");

            if (JsonParser.isSuccess(response)) {
                result.append("✅ Prediction successful!\n\n");

                String yieldStr = JsonParser.extractValue(response, "prediction.predicted_yield");
                if (!"N/A".equals(yieldStr)) {
                    try {
                        double yieldValue = Double.parseDouble(yieldStr);
                        result.append("Predicted Yield: ").append(String.format("%.2f tons/hectare", yieldValue)).append("\n");
                    } catch (NumberFormatException e) {
                        result.append("Predicted Yield: ").append(yieldStr).append(" tons/hectare\n");
                    }
                }

                String confidenceStr = JsonParser.extractValue(response, "prediction.confidence");
                if (!"N/A".equals(confidenceStr)) {
                    try {
                        double conf = Double.parseDouble(confidenceStr);
                        result.append("Confidence: ").append(String.format("%.2f%%", conf * 100)).append("\n");
                    } catch (NumberFormatException e) {
                        result.append("Confidence: ").append(confidenceStr).append("\n");
                    }
                }

                result.append("\nRecommendations:\n");
                try {
                    double predictedYield = Double.parseDouble(yieldStr);
                    if (predictedYield < 2.0) {
                        result.append("• Consider improving soil fertility\n");
                        result.append("• Check irrigation and water management\n");
                        result.append("• Review pest and disease control measures\n");
                        result.append("• Consider soil testing and nutrient analysis\n");
                    } else if (predictedYield > 5.0) {
                        result.append("• Excellent conditions for high yield\n");
                        result.append("• Maintain current practices\n");
                        result.append("• Consider expanding production\n");
                        result.append("• Monitor for potential over-fertilization\n");
                    } else {
                        result.append("• Good yield potential\n");
                        result.append("• Monitor soil nutrients regularly\n");
                        result.append("• Optimize irrigation schedule\n");
                        result.append("• Consider precision agriculture techniques\n");
                    }
                } catch (Exception e) {
                    result.append("• Review all input parameters\n");
                    result.append("• Consider soil testing\n");
                    result.append("• Monitor weather conditions\n");
                }
            } else {
                result.append("❌ Prediction failed\n");
                String error = JsonParser.extractError(response);
                result.append("Error: ").append(error).append("\n");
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
        seasonComboBox.setValue("Spring");
        yearField.setText("2024");
        rainfallField.setText("450.5");
        temperatureField.setText("22.3");
        humidityField.setText("65.2");
        phField.setText("6.8");
        nitrogenField.setText("45.2");
        phosphorusField.setText("12.8");
        potassiumField.setText("18.5");
        userIdField.setText("1");
        resultArea.clear();
    }
    
    public VBox getView() {
        return view;
    }
}
