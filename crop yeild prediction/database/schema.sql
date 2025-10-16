-- Crop Prediction Database Schema
-- Create database and tables for the application

CREATE DATABASE IF NOT EXISTS crop_prediction_db;
USE crop_prediction_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    location VARCHAR(100) NOT NULL,
    crop_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Crop data table for historical records
CREATE TABLE IF NOT EXISTS crop_data (
    id INT AUTO_INCREMENT PRIMARY KEY,
    crop_name VARCHAR(50) NOT NULL,
    soil_type VARCHAR(30) NOT NULL,
    rainfall FLOAT NOT NULL,
    temperature FLOAT NOT NULL,
    humidity FLOAT NOT NULL,
    ph_level FLOAT NOT NULL,
    nitrogen_level FLOAT NOT NULL,
    phosphorus_level FLOAT NOT NULL,
    potassium_level FLOAT NOT NULL,
    yield FLOAT NOT NULL,
    season VARCHAR(20) NOT NULL,
    year INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Crop risk data table
CREATE TABLE IF NOT EXISTS crop_risk_data (
    id INT AUTO_INCREMENT PRIMARY KEY,
    crop_name VARCHAR(50) NOT NULL,
    soil_type VARCHAR(30) NOT NULL,
    rainfall FLOAT NOT NULL,
    temperature FLOAT NOT NULL,
    humidity FLOAT NOT NULL,
    ph_level FLOAT NOT NULL,
    pest_pressure FLOAT NOT NULL,
    disease_risk FLOAT NOT NULL,
    drought_risk FLOAT NOT NULL,
    flood_risk FLOAT NOT NULL,
    risk_level ENUM('Low', 'Medium', 'High', 'Critical') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insurance claims table
CREATE TABLE IF NOT EXISTS insurance_claims (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    crop_type VARCHAR(50) NOT NULL,
    crop_loss_percentage FLOAT NOT NULL,
    region VARCHAR(100) NOT NULL,
    claim_amount DECIMAL(10,2) NOT NULL,
    historical_claims INT DEFAULT 0,
    weather_condition VARCHAR(50) NOT NULL,
    soil_condition VARCHAR(50) NOT NULL,
    claim_status ENUM('Pending', 'Approved', 'Rejected') DEFAULT 'Pending',
    prediction_result ENUM('Likely_Approved', 'Likely_Rejected') DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Chat history table for chatbot
CREATE TABLE IF NOT EXISTS chat_history (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    message TEXT NOT NULL,
    response TEXT NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Prediction history table
CREATE TABLE IF NOT EXISTS prediction_history (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    prediction_type ENUM('risk', 'yield', 'claim') NOT NULL,
    input_data JSON NOT NULL,
    prediction_result JSON NOT NULL,
    confidence_score FLOAT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Create indexes for better performance
CREATE INDEX idx_crop_data_crop_name ON crop_data(crop_name);
CREATE INDEX idx_crop_data_year ON crop_data(year);
CREATE INDEX idx_insurance_claims_user_id ON insurance_claims(user_id);
CREATE INDEX idx_insurance_claims_status ON insurance_claims(claim_status);
CREATE INDEX idx_chat_history_user_id ON chat_history(user_id);
CREATE INDEX idx_prediction_history_user_id ON prediction_history(user_id);
CREATE INDEX idx_prediction_history_type ON prediction_history(prediction_type);
