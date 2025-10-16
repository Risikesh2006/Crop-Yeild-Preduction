"""
Model Utilities for Loading and Using Trained Models
"""

import joblib
import numpy as np
import pandas as pd
from typing import Dict, List, Any, Tuple

class ModelPredictor:
    def __init__(self):
        self.models = {}
        self.encoders = {}
        self.scalers = {}
        self.feature_columns = {}
        self.load_models()
        
    def load_models(self):
        """Load all trained models and utilities"""
        try:
            # Load models
            self.models['risk'] = joblib.load('models/crop_risk_model.joblib')
            self.models['yield'] = joblib.load('models/yield_model.joblib')
            self.models['insurance'] = joblib.load('models/insurance_model.joblib')
            
            # Load encoders
            self.encoders = joblib.load('models/encoders.joblib')
            
            # Load scalers
            self.scalers = joblib.load('models/scalers.joblib')
            
            # Load feature columns
            self.feature_columns = joblib.load('models/feature_columns.joblib')
            
            print("All models loaded successfully!")
            
        except FileNotFoundError as e:
            print(f"Error loading models: {e}")
            print("Please run train_models.py first to train and save the models.")
            raise
            
    def predict_crop_risk(self, input_data: Dict[str, Any]) -> Dict[str, Any]:
        """
        Predict crop risk level
        
        Args:
            input_data: Dictionary containing crop prediction parameters
            
        Returns:
            Dictionary with risk prediction results
        """
        try:
            # Prepare input data
            crop_name = input_data['crop_name']
            soil_type = input_data['soil_type']
            rainfall = float(input_data['rainfall'])
            temperature = float(input_data['temperature'])
            humidity = float(input_data['humidity'])
            ph_level = float(input_data['ph_level'])
            pest_pressure = float(input_data.get('pest_pressure', 0.5))
            disease_risk = float(input_data.get('disease_risk', 0.5))
            drought_risk = float(input_data.get('drought_risk', 0.5))
            flood_risk = float(input_data.get('flood_risk', 0.5))
            
            # Encode categorical variables
            crop_encoded = self.encoders['crop_risk'].transform([crop_name])[0]
            soil_encoded = self.encoders['soil_risk'].transform([soil_type])[0]
            
            # Prepare feature vector
            features = np.array([[
                crop_encoded, soil_encoded, rainfall, temperature, humidity, 
                ph_level, pest_pressure, disease_risk, drought_risk, flood_risk
            ]])
            
            # Make prediction
            risk_encoded = self.models['risk'].predict(features)[0]
            risk_probabilities = self.models['risk'].predict_proba(features)[0]
            
            # Decode risk level
            risk_level = self.encoders['risk_level'].inverse_transform([risk_encoded])[0]
            
            # Get confidence score
            confidence = max(risk_probabilities)
            
            return {
                'risk_level': risk_level,
                'confidence': float(confidence),
                'probabilities': {
                    'Low': float(risk_probabilities[2]),
                    'Medium': float(risk_probabilities[3]),
                    'High': float(risk_probabilities[1]),
                    'Critical': float(risk_probabilities[0])
                }
            }
            
        except Exception as e:
            return {'error': f"Error in risk prediction: {str(e)}"}
            
    def predict_yield(self, input_data: Dict[str, Any]) -> Dict[str, Any]:
        """
        Predict crop yield
        
        Args:
            input_data: Dictionary containing yield prediction parameters
            
        Returns:
            Dictionary with yield prediction results
        """
        try:
            # Prepare input data
            crop_name = input_data['crop_name']
            soil_type = input_data['soil_type']
            rainfall = float(input_data['rainfall'])
            temperature = float(input_data['temperature'])
            humidity = float(input_data['humidity'])
            ph_level = float(input_data['ph_level'])
            nitrogen_level = float(input_data['nitrogen_level'])
            phosphorus_level = float(input_data['phosphorus_level'])
            potassium_level = float(input_data['potassium_level'])
            season = input_data.get('season', 'Summer')
            year = int(input_data.get('year', 2024))
            
            # Encode categorical variables
            crop_encoded = self.encoders['crop_yield'].transform([crop_name])[0]
            soil_encoded = self.encoders['soil_yield'].transform([soil_type])[0]
            season_encoded = self.encoders['season'].transform([season])[0]
            
            # Prepare feature vector
            features = np.array([[
                crop_encoded, soil_encoded, rainfall, temperature, humidity, 
                ph_level, nitrogen_level, phosphorus_level, potassium_level, 
                season_encoded, year
            ]])
            
            # Scale features
            features_scaled = self.scalers['yield'].transform(features)
            
            # Make prediction
            predicted_yield = self.models['yield'].predict(features_scaled)[0]
            
            # Calculate confidence interval (simplified)
            std_dev = 0.2 * predicted_yield  # 20% standard deviation
            lower_bound = max(0, predicted_yield - std_dev)
            upper_bound = predicted_yield + std_dev
            
            return {
                'predicted_yield': float(predicted_yield),
                'yield_range': [float(lower_bound), float(upper_bound)],
                'confidence': 0.8  # Simplified confidence score
            }
            
        except Exception as e:
            return {'error': f"Error in yield prediction: {str(e)}"}
            
    def predict_insurance_claim(self, input_data: Dict[str, Any]) -> Dict[str, Any]:
        """
        Predict insurance claim approval
        
        Args:
            input_data: Dictionary containing insurance claim parameters
            
        Returns:
            Dictionary with claim prediction results
        """
        try:
            # Prepare input data
            crop_type = input_data['crop_type']
            crop_loss_percentage = float(input_data['crop_loss_percentage'])
            region = input_data['region']
            claim_amount = float(input_data['claim_amount'])
            historical_claims = int(input_data.get('historical_claims', 0))
            weather_condition = input_data['weather_condition']
            soil_condition = input_data['soil_condition']
            
            # Encode categorical variables
            crop_encoded = self.encoders['crop_insurance'].transform([crop_type])[0]
            region_encoded = self.encoders['region'].transform([region])[0]
            weather_encoded = self.encoders['weather'].transform([weather_condition])[0]
            soil_encoded = self.encoders['soil_insurance'].transform([soil_condition])[0]
            
            # Prepare feature vector
            features = np.array([[
                crop_encoded, crop_loss_percentage, region_encoded, 
                claim_amount, historical_claims, weather_encoded, soil_encoded
            ]])
            
            # Make prediction
            status_encoded = self.models['insurance'].predict(features)[0]
            status_probabilities = self.models['insurance'].predict_proba(features)[0]
            
            # Decode status
            claim_status = self.encoders['claim_status'].inverse_transform([status_encoded])[0]
            
            # Get confidence score
            confidence = max(status_probabilities)
            
            # Determine likely approval
            approved_prob = status_probabilities[0]  # Assuming 0 is 'Approved'
            likely_approval = 'Likely_Approved' if approved_prob > 0.5 else 'Likely_Rejected'
            
            return {
                'prediction': likely_approval,
                'claim_status': claim_status,
                'probability': float(approved_prob),
                'confidence': float(confidence),
                'probabilities': {
                    'Approved': float(status_probabilities[0]),
                    'Pending': float(status_probabilities[1]),
                    'Rejected': float(status_probabilities[2])
                }
            }
            
        except Exception as e:
            return {'error': f"Error in insurance prediction: {str(e)}"}

# Global model predictor instance
model_predictor = None

def get_model_predictor():
    """Get or create global model predictor instance"""
    global model_predictor
    if model_predictor is None:
        model_predictor = ModelPredictor()
    return model_predictor
