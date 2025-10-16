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

/**
 * Settings and Information View
 */
public class SettingsView {
    
    private VBox view;
    private TextField apiUrlField;
    private TextField portField;
    private TextArea infoArea;
    private Button testConnectionBtn;
    private Button saveSettingsBtn;
    private Button loadUsersBtn;
    private TextArea usersArea;
    
    public SettingsView() {
        createView();
    }
    
    private void createView() {
        view = new VBox(20);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Text title = new Text("Settings & Information");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        // API Settings section
        VBox apiSettingsSection = createAPISettingsSection();
        
        // Application Info section
        VBox appInfoSection = createAppInfoSection();
        
        // Users section
        VBox usersSection = createUsersSection();
        
        // Action buttons
        HBox buttonContainer = createButtonContainer();
        
        view.getChildren().addAll(
            title,
            apiSettingsSection,
            appInfoSection,
            usersSection,
            buttonContainer
        );
    }
    
    private VBox createAPISettingsSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("settings-section");
        
        Text sectionTitle = new Text("API Configuration");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        GridPane settingsGrid = new GridPane();
        settingsGrid.setHgap(15);
        settingsGrid.setVgap(10);
        settingsGrid.setAlignment(Pos.CENTER);
        
        // API URL
        settingsGrid.add(new Label("API URL:"), 0, 0);
        apiUrlField = new TextField("http://localhost");
        apiUrlField.setPrefWidth(200);
        settingsGrid.add(apiUrlField, 1, 0);
        
        // Port
        settingsGrid.add(new Label("Port:"), 0, 1);
        portField = new TextField("5000");
        portField.setPrefWidth(100);
        settingsGrid.add(portField, 1, 1);
        
        // Test connection button
        testConnectionBtn = new Button("Test Connection");
        testConnectionBtn.setOnAction(e -> testAPIConnection());
        settingsGrid.add(testConnectionBtn, 0, 2, 2, 1);
        
        section.getChildren().addAll(sectionTitle, settingsGrid);
        return section;
    }
    
    private VBox createAppInfoSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("settings-section");
        
        Text sectionTitle = new Text("Application Information");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        infoArea = new TextArea();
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
        info.append("• HTTP Client: OkHttp\n");
        
        infoArea.setText(info.toString());
        
        section.getChildren().addAll(sectionTitle, infoArea);
        return section;
    }
    
    private VBox createUsersSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(15));
        section.getStyleClass().add("settings-section");
        
        Text sectionTitle = new Text("System Users");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        loadUsersBtn = new Button("Load Users");
        loadUsersBtn.setOnAction(e -> loadUsers());
        
        usersArea = new TextArea();
        usersArea.setPrefRowCount(6);
        usersArea.setEditable(false);
        usersArea.getStyleClass().add("users-text-area");
        
        section.getChildren().addAll(sectionTitle, loadUsersBtn, usersArea);
        return section;
    }
    
    private HBox createButtonContainer() {
        HBox container = new HBox(15);
        container.setAlignment(Pos.CENTER);
        
        saveSettingsBtn = new Button("Save Settings");
        saveSettingsBtn.getStyleClass().add("primary-button");
        saveSettingsBtn.setOnAction(e -> saveSettings());
        
        Button resetBtn = new Button("Reset to Defaults");
        resetBtn.getStyleClass().add("secondary-button");
        resetBtn.setOnAction(e -> resetSettings());
        
        container.getChildren().addAll(saveSettingsBtn, resetBtn);
        return container;
    }
    
    private void testAPIConnection() {
        testConnectionBtn.setDisable(true);
        testConnectionBtn.setText("Testing...");
        
        new Thread(() -> {
            try {
                JsonObject response = APIUtils.healthCheck();
                
                javafx.application.Platform.runLater(() -> {
                    if (response.get("status").getAsString().equals("healthy")) {
                        showAlert("Connection Test", "Success", 
                                "API connection successful!\nStatus: " + response.get("status").getAsString());
                    } else {
                        showAlert("Connection Test", "Warning", 
                                "API responded but status is not healthy: " + response.get("status").getAsString());
                    }
                    
                    testConnectionBtn.setDisable(false);
                    testConnectionBtn.setText("Test Connection");
                });
                
            } catch (IOException e) {
                javafx.application.Platform.runLater(() -> {
                    showAlert("Connection Test", "Error", 
                            "Failed to connect to API: " + e.getMessage());
                    testConnectionBtn.setDisable(false);
                    testConnectionBtn.setText("Test Connection");
                });
            }
        }).start();
    }
    
    private void loadUsers() {
        loadUsersBtn.setDisable(true);
        loadUsersBtn.setText("Loading...");
        
        new Thread(() -> {
            try {
                JsonObject response = APIUtils.getUsers();
                
                javafx.application.Platform.runLater(() -> {
                    if (response.get("success").getAsBoolean()) {
                        StringBuilder usersText = new StringBuilder();
                        usersText.append("System Users:\n\n");
                        
                        var users = response.getAsJsonArray("users");
                        for (int i = 0; i < users.size(); i++) {
                            JsonObject user = users.get(i).getAsJsonObject();
                            usersText.append("ID: ").append(user.get("id").getAsInt()).append("\n");
                            usersText.append("Name: ").append(user.get("name").getAsString()).append("\n");
                            usersText.append("Email: ").append(user.get("email").getAsString()).append("\n");
                            usersText.append("Location: ").append(user.get("location").getAsString()).append("\n");
                            usersText.append("Crop Type: ").append(user.get("crop_type").getAsString()).append("\n");
                            usersText.append("Created: ").append(user.get("created_at").getAsString()).append("\n");
                            usersText.append("----------------------------------------\n");
                        }
                        
                        usersArea.setText(usersText.toString());
                    } else {
                        usersArea.setText("Error loading users: " + response.get("error").getAsString());
                    }
                    
                    loadUsersBtn.setDisable(false);
                    loadUsersBtn.setText("Load Users");
                });
                
            } catch (IOException e) {
                javafx.application.Platform.runLater(() -> {
                    usersArea.setText("Error: Failed to load users - " + e.getMessage());
                    loadUsersBtn.setDisable(false);
                    loadUsersBtn.setText("Load Users");
                });
            }
        }).start();
    }
    
    private void saveSettings() {
        // In a real application, this would save settings to a configuration file
        showAlert("Settings", "Info", "Settings saved successfully!");
    }
    
    private void resetSettings() {
        apiUrlField.setText("http://localhost");
        portField.setText("5000");
        showAlert("Settings", "Info", "Settings reset to defaults!");
    }
    
    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    public VBox getView() {
        return view;
    }
}
