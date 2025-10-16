-- Sample Data for Crop Prediction Database
USE crop_prediction_db;

-- Insert sample users
INSERT INTO users (name, email, location, crop_type) VALUES
('John Smith', 'john.smith@email.com', 'California, USA', 'Wheat'),
('Maria Garcia', 'maria.garcia@email.com', 'Texas, USA', 'Corn'),
('Ahmed Hassan', 'ahmed.hassan@email.com', 'Iowa, USA', 'Soybean'),
('Sarah Johnson', 'sarah.johnson@email.com', 'Kansas, USA', 'Wheat'),
('Carlos Rodriguez', 'carlos.rodriguez@email.com', 'Nebraska, USA', 'Corn'),
('Lisa Chen', 'lisa.chen@email.com', 'Illinois, USA', 'Soybean'),
('Michael Brown', 'michael.brown@email.com', 'Minnesota, USA', 'Wheat'),
('Jennifer Davis', 'jennifer.davis@email.com', 'Indiana, USA', 'Corn');

-- Insert sample crop data
INSERT INTO crop_data (crop_name, soil_type, rainfall, temperature, humidity, ph_level, nitrogen_level, phosphorus_level, potassium_level, yield, season, year) VALUES
-- Wheat data
('Wheat', 'Loamy', 450.5, 22.3, 65.2, 6.8, 45.2, 12.8, 18.5, 3.2, 'Spring', 2023),
('Wheat', 'Clay', 380.2, 24.1, 58.7, 7.2, 38.9, 15.2, 22.1, 2.8, 'Spring', 2023),
('Wheat', 'Sandy', 520.8, 20.5, 72.3, 6.5, 52.1, 10.5, 16.8, 3.5, 'Spring', 2023),
('Wheat', 'Loamy', 410.3, 23.8, 61.4, 6.9, 41.7, 13.6, 19.2, 3.0, 'Spring', 2022),
('Wheat', 'Clay', 360.7, 25.2, 55.9, 7.1, 35.8, 16.1, 23.4, 2.6, 'Spring', 2022),

-- Corn data
('Corn', 'Loamy', 580.2, 26.5, 68.9, 6.7, 48.3, 14.2, 20.7, 8.5, 'Summer', 2023),
('Corn', 'Clay', 520.8, 28.1, 62.4, 7.0, 42.6, 17.8, 25.1, 7.8, 'Summer', 2023),
('Corn', 'Sandy', 650.5, 24.8, 75.2, 6.4, 55.7, 12.1, 18.9, 9.2, 'Summer', 2023),
('Corn', 'Loamy', 540.1, 27.3, 66.7, 6.8, 45.9, 15.3, 21.8, 8.1, 'Summer', 2022),
('Corn', 'Clay', 480.6, 29.5, 59.8, 7.2, 39.2, 18.5, 26.7, 7.3, 'Summer', 2022),

-- Soybean data
('Soybean', 'Loamy', 420.8, 24.2, 70.5, 6.6, 35.4, 11.8, 17.2, 2.8, 'Summer', 2023),
('Soybean', 'Clay', 380.5, 26.1, 64.8, 6.9, 31.7, 13.5, 19.6, 2.5, 'Summer', 2023),
('Soybean', 'Sandy', 480.2, 22.8, 76.1, 6.3, 38.9, 10.2, 15.8, 3.1, 'Summer', 2023),
('Soybean', 'Loamy', 400.7, 25.4, 68.9, 6.7, 33.2, 12.4, 18.1, 2.7, 'Summer', 2022),
('Soybean', 'Clay', 350.9, 27.8, 61.2, 7.0, 28.5, 14.7, 21.3, 2.2, 'Summer', 2022);

-- Insert sample crop risk data
INSERT INTO crop_risk_data (crop_name, soil_type, rainfall, temperature, humidity, ph_level, pest_pressure, disease_risk, drought_risk, flood_risk, risk_level) VALUES
-- Low risk scenarios
('Wheat', 'Loamy', 450.5, 22.3, 65.2, 6.8, 0.2, 0.1, 0.1, 0.1, 'Low'),
('Corn', 'Loamy', 580.2, 26.5, 68.9, 6.7, 0.3, 0.2, 0.1, 0.2, 'Low'),
('Soybean', 'Loamy', 420.8, 24.2, 70.5, 6.6, 0.2, 0.1, 0.1, 0.1, 'Low'),

-- Medium risk scenarios
('Wheat', 'Clay', 380.2, 24.1, 58.7, 7.2, 0.5, 0.4, 0.3, 0.2, 'Medium'),
('Corn', 'Clay', 520.8, 28.1, 62.4, 7.0, 0.6, 0.5, 0.4, 0.3, 'Medium'),
('Soybean', 'Clay', 380.5, 26.1, 64.8, 6.9, 0.4, 0.3, 0.3, 0.2, 'Medium'),

-- High risk scenarios
('Wheat', 'Sandy', 320.8, 26.5, 45.2, 8.1, 0.7, 0.6, 0.8, 0.1, 'High'),
('Corn', 'Sandy', 420.5, 30.2, 50.8, 7.8, 0.8, 0.7, 0.7, 0.2, 'High'),
('Soybean', 'Sandy', 300.2, 28.8, 48.1, 7.9, 0.6, 0.5, 0.8, 0.1, 'High'),

-- Critical risk scenarios
('Wheat', 'Sandy', 250.1, 32.1, 35.8, 8.5, 0.9, 0.8, 0.9, 0.1, 'Critical'),
('Corn', 'Sandy', 300.8, 34.5, 40.2, 8.2, 0.9, 0.8, 0.9, 0.2, 'Critical'),
('Soybean', 'Sandy', 280.5, 32.8, 38.9, 8.3, 0.8, 0.7, 0.9, 0.1, 'Critical');

-- Insert sample insurance claims
INSERT INTO insurance_claims (user_id, crop_type, crop_loss_percentage, region, claim_amount, historical_claims, weather_condition, soil_condition, claim_status, prediction_result) VALUES
(1, 'Wheat', 15.5, 'California', 2500.00, 0, 'Normal', 'Good', 'Approved', 'Likely_Approved'),
(2, 'Corn', 25.8, 'Texas', 4500.00, 1, 'Drought', 'Poor', 'Approved', 'Likely_Approved'),
(3, 'Soybean', 8.2, 'Iowa', 1200.00, 0, 'Normal', 'Good', 'Approved', 'Likely_Approved'),
(4, 'Wheat', 45.2, 'Kansas', 6800.00, 2, 'Flood', 'Poor', 'Pending', 'Likely_Approved'),
(5, 'Corn', 12.3, 'Nebraska', 2200.00, 0, 'Normal', 'Good', 'Approved', 'Likely_Approved'),
(6, 'Soybean', 35.7, 'Illinois', 4200.00, 1, 'Drought', 'Fair', 'Pending', 'Likely_Approved'),
(7, 'Wheat', 5.8, 'Minnesota', 800.00, 0, 'Normal', 'Good', 'Rejected', 'Likely_Rejected'),
(8, 'Corn', 18.9, 'Indiana', 3200.00, 0, 'Normal', 'Good', 'Approved', 'Likely_Approved');

-- Insert sample chat history
INSERT INTO chat_history (user_id, message, response) VALUES
(1, 'What is the best time to plant wheat?', 'The best time to plant wheat is typically in the fall (September to November) for winter wheat or early spring (March to April) for spring wheat, depending on your region and climate.'),
(2, 'How can I prevent corn diseases?', 'To prevent corn diseases, practice crop rotation, use disease-resistant varieties, ensure proper spacing for air circulation, and apply fungicides when necessary.'),
(3, 'What soil pH is ideal for soybeans?', 'Soybeans grow best in soil with a pH between 6.0 and 7.0. If your soil pH is too low or too high, consider adding lime or sulfur to adjust it.'),
(1, 'How much water does wheat need?', 'Wheat typically needs about 12-15 inches of water during its growing season. This can come from rainfall or irrigation, but avoid overwatering as it can lead to disease.'),
(2, 'When should I harvest corn?', 'Corn is ready for harvest when the kernels are firm and the husks are dry and brown. This usually occurs 20-25 days after the silks appear, typically in late summer or early fall.');

-- Insert sample prediction history
INSERT INTO prediction_history (user_id, prediction_type, input_data, prediction_result, confidence_score) VALUES
(1, 'risk', '{"crop_name": "Wheat", "soil_type": "Loamy", "rainfall": 450.5, "temperature": 22.3, "humidity": 65.2, "ph_level": 6.8}', '{"risk_level": "Low", "pest_risk": 0.2, "disease_risk": 0.1, "drought_risk": 0.1}', 0.85),
(2, 'yield', '{"crop_name": "Corn", "soil_type": "Loamy", "rainfall": 580.2, "temperature": 26.5, "humidity": 68.9, "ph_level": 6.7, "nitrogen": 48.3, "phosphorus": 14.2, "potassium": 20.7}', '{"predicted_yield": 8.5, "yield_range": [7.8, 9.2]}', 0.78),
(3, 'claim', '{"crop_type": "Soybean", "crop_loss_percentage": 8.2, "region": "Iowa", "historical_claims": 0, "weather_condition": "Normal", "soil_condition": "Good"}', '{"prediction": "Likely_Approved", "probability": 0.82}', 0.82);
