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
 * Working Insurance Claim Prediction View with real API integration
 */
public class WorkingInsuranceView {
    
    private VBox view;
    private ComboBox<String> cropComboBox;
    private ComboBox<String> regionComboBox;
    private ComboBox<String> weatherComboBox;
    private ComboBox<String> soilComboBox;
    private TextField lossPercentageField;
    private TextField claimAmountField;
    private TextField historicalClaimsField;
    private TextField userIdField;
    private TextArea resultArea;
    private Button predictBtn;
    private Button clearBtn;
    private ProgressIndicator progressIndicator;
    
    public WorkingInsuranceView() {
        createView();
    }
    
    private void createView() {
        // Create main content
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Text title = new Text("Insurance Claim Prediction");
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
        
        // Region
        formGrid.add(new Label("Region:"), 0, 1);
        regionComboBox = new ComboBox<>();
        regionComboBox.getItems().addAll("California", "Texas", "Iowa", "Nebraska", "Illinois", "Minnesota", "Kansas", "North_Dakota", "Indiana", "Ohio");
        regionComboBox.setValue("California");
        formGrid.add(regionComboBox, 1, 1);
        
        // Weather condition
        formGrid.add(new Label("Weather Condition:"), 0, 2);
        weatherComboBox = new ComboBox<>();
        weatherComboBox.getItems().addAll("Normal", "Drought", "Flood", "Storm", "Heat_Wave", "Cold_Snap");
        weatherComboBox.setValue("Normal");
        formGrid.add(weatherComboBox, 1, 2);
        
        // Soil condition
        formGrid.add(new Label("Soil Condition:"), 0, 3);
        soilComboBox = new ComboBox<>();
        soilComboBox.getItems().addAll("Good", "Fair", "Poor", "Excellent");
        soilComboBox.setValue("Good");
        formGrid.add(soilComboBox, 1, 3);
        
        // Crop loss percentage
        formGrid.add(new Label("Crop Loss %:"), 0, 4);
        lossPercentageField = new TextField("15.5");
        formGrid.add(lossPercentageField, 1, 4);
        
        // Claim amount
        formGrid.add(new Label("Claim Amount ($):"), 0, 5);
        claimAmountField = new TextField("2500.00");
        formGrid.add(claimAmountField, 1, 5);
        
        // Historical claims
        formGrid.add(new Label("Historical Claims Count:"), 0, 6);
        historicalClaimsField = new TextField("0");
        formGrid.add(historicalClaimsField, 1, 6);
        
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
        
        predictBtn = new Button("Predict Claim Approval");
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
            data.put("region", regionComboBox.getValue());
            data.put("weather_condition", weatherComboBox.getValue());
            data.put("soil_condition", soilComboBox.getValue());
            data.put("crop_loss_percentage", Double.parseDouble(lossPercentageField.getText()));
            data.put("claim_amount", Double.parseDouble(claimAmountField.getText()));
            data.put("historical_claims", Integer.parseInt(historicalClaimsField.getText()));
            
            if (!userIdField.getText().isEmpty()) {
                data.put("user_id", Integer.parseInt(userIdField.getText()));
            }
            
            // Disable button and show progress
            predictBtn.setDisable(true);
            progressIndicator.setVisible(true);
            resultArea.setText("Predicting insurance claim approval... Please wait.");
            
            // Make API call in background thread
            Task<String> predictionTask = new Task<String>() {
                @Override
                protected String call() throws Exception {
                    return SimpleAPIUtils.predictClaim(data);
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
            Double.parseDouble(lossPercentageField.getText());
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
    
    private void displayResults(String response) {
        try {
            StringBuilder result = new StringBuilder();
            result.append("=== INSURANCE CLAIM PREDICTION RESULTS ===\n\n");

            if (JsonParser.isSuccess(response)) {
                result.append("✅ Prediction successful!\n\n");

                String claimPrediction = JsonParser.extractValue(response, "prediction.prediction");
                if (!"N/A".equals(claimPrediction)) {
                    result.append("Claim Status: ").append(claimPrediction).append("\n");
                }

                String probabilityStr = JsonParser.extractValue(response, "prediction.probability");
                if (!"N/A".equals(probabilityStr)) {
                    try {
                        double prob = Double.parseDouble(probabilityStr);
                        result.append("Approval Probability: ").append(String.format("%.2f%%", prob * 100)).append("\n");
                    } catch (NumberFormatException e) {
                        result.append("Approval Probability: ").append(probabilityStr).append("\n");
                    }
                }

                result.append("\nRecommendations:\n");
                String normalized = claimPrediction == null ? "" : claimPrediction.toLowerCase();
                if (normalized.contains("accepted")) {
                    result.append("• Claim is likely to be approved\n");
                    result.append("• Submit all required documentation\n");
                    result.append("• Follow up with insurance company\n");
                    result.append("• Keep records of all communications\n");
                } else if (normalized.contains("rejected")) {
                    result.append("• Claim may face challenges\n");
                    result.append("• Review claim details and documentation\n");
                    result.append("• Consider additional evidence or expert opinions\n");
                    result.append("• Prepare for potential appeal process\n");
                } else {
                    result.append("• Review all claim information\n");
                    result.append("• Ensure all documentation is complete\n");
                    result.append("• Consider consulting with insurance expert\n");
                    result.append("• Prepare for both approval and rejection scenarios\n");
                }

                result.append("\nGeneral Tips:\n");
                result.append("• Document all crop damage with photos\n");
                result.append("• Keep detailed weather and farming records\n");
                result.append("• Submit claims within required timeframes\n");
                result.append("• Maintain good communication with adjusters\n");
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
        regionComboBox.setValue("California");
        weatherComboBox.setValue("Normal");
        soilComboBox.setValue("Good");
        lossPercentageField.setText("15.5");
        claimAmountField.setText("2500.00");
        historicalClaimsField.setText("0");
        userIdField.setText("1");
        resultArea.clear();
    }
    
    public VBox getView() {
        return view;
    }
}
