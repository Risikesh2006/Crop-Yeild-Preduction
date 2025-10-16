"""
Machine Learning Model Training Script
Trains and saves models for crop risk prediction, yield prediction, and insurance claim prediction
"""

import pandas as pd
import numpy as np
from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestClassifier, RandomForestRegressor
from sklearn.preprocessing import LabelEncoder, StandardScaler
from sklearn.metrics import accuracy_score, classification_report, mean_squared_error, r2_score
import joblib
import os
from dotenv import load_dotenv

# Load environment variables
load_dotenv()

class ModelTrainer:
    def __init__(self):
        self.models = {}
        self.encoders = {}
        self.scalers = {}
        
    def load_data(self):
        """Load all datasets"""
        print("Loading datasets...")
        
        # Load crop risk data
        self.risk_data = pd.read_csv('data/crop_risk_data.csv')
        print(f"Crop Risk Data: {self.risk_data.shape}")
        
        # Load yield data
        self.yield_data = pd.read_csv('data/yield_data.csv')
        print(f"Yield Data: {self.yield_data.shape}")
        
        # Load insurance data
        self.insurance_data = pd.read_csv('data/insurance_data.csv')
        print(f"Insurance Data: {self.insurance_data.shape}")
        
    def prepare_risk_data(self):
        """Prepare crop risk prediction data"""
        print("Preparing crop risk data...")
        
        # Encode categorical variables
        le_crop = LabelEncoder()
        le_soil = LabelEncoder()
        le_risk = LabelEncoder()
        
        self.risk_data['crop_encoded'] = le_crop.fit_transform(self.risk_data['crop_name'])
        self.risk_data['soil_encoded'] = le_soil.fit_transform(self.risk_data['soil_type'])
        self.risk_data['risk_encoded'] = le_risk.fit_transform(self.risk_data['risk_level'])
        
        # Store encoders
        self.encoders['crop_risk'] = le_crop
        self.encoders['soil_risk'] = le_soil
        self.encoders['risk_level'] = le_risk
        
        # Features for risk prediction
        feature_columns = ['crop_encoded', 'soil_encoded', 'rainfall', 'temperature', 
                          'humidity', 'ph_level', 'pest_pressure', 'disease_risk', 
                          'drought_risk', 'flood_risk']
        
        X = self.risk_data[feature_columns]
        y = self.risk_data['risk_encoded']
        
        return X, y, feature_columns
        
    def prepare_yield_data(self):
        """Prepare yield prediction data"""
        print("Preparing yield data...")
        
        # Encode categorical variables
        le_crop = LabelEncoder()
        le_soil = LabelEncoder()
        le_season = LabelEncoder()
        
        self.yield_data['crop_encoded'] = le_crop.fit_transform(self.yield_data['crop_name'])
        self.yield_data['soil_encoded'] = le_soil.fit_transform(self.yield_data['soil_type'])
        self.yield_data['season_encoded'] = le_season.fit_transform(self.yield_data['season'])
        
        # Store encoders
        self.encoders['crop_yield'] = le_crop
        self.encoders['soil_yield'] = le_soil
        self.encoders['season'] = le_season
        
        # Features for yield prediction
        feature_columns = ['crop_encoded', 'soil_encoded', 'rainfall', 'temperature', 
                          'humidity', 'ph_level', 'nitrogen_level', 'phosphorus_level', 
                          'potassium_level', 'season_encoded', 'year']
        
        X = self.yield_data[feature_columns]
        y = self.yield_data['yield']
        
        return X, y, feature_columns
        
    def prepare_insurance_data(self):
        """Prepare insurance claim prediction data"""
        print("Preparing insurance data...")
        
        # Encode categorical variables
        le_crop = LabelEncoder()
        le_region = LabelEncoder()
        le_weather = LabelEncoder()
        le_soil = LabelEncoder()
        le_status = LabelEncoder()
        
        self.insurance_data['crop_encoded'] = le_crop.fit_transform(self.insurance_data['crop_type'])
        self.insurance_data['region_encoded'] = le_region.fit_transform(self.insurance_data['region'])
        self.insurance_data['weather_encoded'] = le_weather.fit_transform(self.insurance_data['weather_condition'])
        self.insurance_data['soil_encoded'] = le_soil.fit_transform(self.insurance_data['soil_condition'])
        self.insurance_data['status_encoded'] = le_status.fit_transform(self.insurance_data['claim_status'])
        
        # Store encoders
        self.encoders['crop_insurance'] = le_crop
        self.encoders['region'] = le_region
        self.encoders['weather'] = le_weather
        self.encoders['soil_insurance'] = le_soil
        self.encoders['claim_status'] = le_status
        
        # Features for insurance prediction
        feature_columns = ['crop_encoded', 'crop_loss_percentage', 'region_encoded', 
                          'claim_amount', 'historical_claims', 'weather_encoded', 'soil_encoded']
        
        X = self.insurance_data[feature_columns]
        y = self.insurance_data['status_encoded']
        
        return X, y, feature_columns
        
    def train_risk_model(self):
        """Train crop risk prediction model"""
        print("Training crop risk prediction model...")
        
        X, y, feature_columns = self.prepare_risk_data()
        
        # Split data
        X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)
        
        # Train model
        model = RandomForestClassifier(n_estimators=100, random_state=42)
        model.fit(X_train, y_train)
        
        # Evaluate model
        y_pred = model.predict(X_test)
        accuracy = accuracy_score(y_test, y_pred)
        
        print(f"Risk Model Accuracy: {accuracy:.4f}")
        print("Classification Report:")
        print(classification_report(y_test, y_pred, 
                                  target_names=['Critical', 'High', 'Low', 'Medium']))
        
        # Store model and feature columns
        self.models['risk'] = model
        self.models['risk_features'] = feature_columns
        
        return model, feature_columns
        
    def train_yield_model(self):
        """Train yield prediction model"""
        print("Training yield prediction model...")
        
        X, y, feature_columns = self.prepare_yield_data()
        
        # Split data
        X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)
        
        # Scale features for regression
        scaler = StandardScaler()
        X_train_scaled = scaler.fit_transform(X_train)
        X_test_scaled = scaler.transform(X_test)
        
        # Store scaler
        self.scalers['yield'] = scaler
        
        # Train model
        model = RandomForestRegressor(n_estimators=100, random_state=42)
        model.fit(X_train_scaled, y_train)
        
        # Evaluate model
        y_pred = model.predict(X_test_scaled)
        mse = mean_squared_error(y_test, y_pred)
        r2 = r2_score(y_test, y_pred)
        
        print(f"Yield Model MSE: {mse:.4f}")
        print(f"Yield Model R²: {r2:.4f}")
        
        # Store model and feature columns
        self.models['yield'] = model
        self.models['yield_features'] = feature_columns
        
        return model, feature_columns
        
    def train_insurance_model(self):
        """Train insurance claim prediction model"""
        print("Training insurance claim prediction model...")
        
        X, y, feature_columns = self.prepare_insurance_data()
        
        # Split data
        X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)
        
        # Train model
        model = RandomForestClassifier(n_estimators=100, random_state=42)
        model.fit(X_train, y_train)
        
        # Evaluate model
        y_pred = model.predict(X_test)
        accuracy = accuracy_score(y_test, y_pred)
        
        print(f"Insurance Model Accuracy: {accuracy:.4f}")
        print("Classification Report:")
        print(classification_report(y_test, y_pred, 
                                  target_names=['Approved', 'Pending', 'Rejected']))
        
        # Store model and feature columns
        self.models['insurance'] = model
        self.models['insurance_features'] = feature_columns
        
        return model, feature_columns
        
    def save_models(self):
        """Save all trained models and encoders"""
        print("Saving models and encoders...")
        
        # Create models directory if it doesn't exist
        os.makedirs('models', exist_ok=True)
        
        # Save models
        joblib.dump(self.models['risk'], 'models/crop_risk_model.joblib')
        joblib.dump(self.models['yield'], 'models/yield_model.joblib')
        joblib.dump(self.models['insurance'], 'models/insurance_model.joblib')
        
        # Save encoders
        joblib.dump(self.encoders, 'models/encoders.joblib')
        
        # Save scalers
        joblib.dump(self.scalers, 'models/scalers.joblib')
        
        # Save feature columns
        joblib.dump({
            'risk_features': self.models['risk_features'],
            'yield_features': self.models['yield_features'],
            'insurance_features': self.models['insurance_features']
        }, 'models/feature_columns.joblib')
        
        print("Models saved successfully!")
        
    def train_all_models(self):
        """Train all models"""
        print("Starting model training...")
        
        # Load data
        self.load_data()
        
        # Train models
        self.train_risk_model()
        self.train_yield_model()
        self.train_insurance_model()
        
        # Save models
        self.save_models()
        
        print("All models trained and saved successfully!")

def main():
    """Main function to train all models"""
    trainer = ModelTrainer()
    trainer.train_all_models()

if __name__ == "__main__":
    main()
