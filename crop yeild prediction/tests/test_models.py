"""
Test suite for ML models
Tests model loading, prediction accuracy, and edge cases
"""

import pytest
import sys
import os
import numpy as np
import pandas as pd
from sklearn.metrics import accuracy_score, mean_squared_error

# Add parent directory to path to import model utilities
sys.path.append('..')
from models.model_utils import ModelPredictor

class TestModelLoading:
    """Test model loading and initialization"""
    
    def test_model_predictor_initialization(self):
        """Test ModelPredictor initialization"""
        try:
            predictor = ModelPredictor()
            assert predictor is not None
            assert hasattr(predictor, 'models')
            assert hasattr(predictor, 'encoders')
            assert hasattr(predictor, 'scalers')
        except FileNotFoundError:
            pytest.skip("Models not found. Run train_models.py first.")
    
    def test_models_loaded(self):
        """Test that all required models are loaded"""
        try:
            predictor = ModelPredictor()
            assert 'risk' in predictor.models
            assert 'yield' in predictor.models
            assert 'insurance' in predictor.models
        except FileNotFoundError:
            pytest.skip("Models not found. Run train_models.py first.")
    
    def test_encoders_loaded(self):
        """Test that all required encoders are loaded"""
        try:
            predictor = ModelPredictor()
            required_encoders = [
                'crop_risk', 'soil_risk', 'risk_level',
                'crop_yield', 'soil_yield', 'season',
                'crop_insurance', 'region', 'weather', 'soil_insurance', 'claim_status'
            ]
            for encoder in required_encoders:
                assert encoder in predictor.encoders
        except FileNotFoundError:
            pytest.skip("Models not found. Run train_models.py first.")

class TestRiskPrediction:
    """Test crop risk prediction functionality"""
    
    @pytest.fixture
    def predictor(self):
        try:
            return ModelPredictor()
        except FileNotFoundError:
            pytest.skip("Models not found. Run train_models.py first.")
    
    def test_risk_prediction_valid_input(self, predictor):
        """Test risk prediction with valid input"""
        input_data = {
            'crop_name': 'Wheat',
            'soil_type': 'Loamy',
            'rainfall': 450.5,
            'temperature': 22.3,
            'humidity': 65.2,
            'ph_level': 6.8,
            'pest_pressure': 0.2,
            'disease_risk': 0.1,
            'drought_risk': 0.1,
            'flood_risk': 0.1
        }
        
        result = predictor.predict_crop_risk(input_data)
        
        assert 'error' not in result
        assert 'risk_level' in result
        assert 'confidence' in result
        assert 'probabilities' in result
        assert result['risk_level'] in ['Low', 'Medium', 'High', 'Critical']
        assert 0 <= result['confidence'] <= 1
    
    def test_risk_prediction_edge_cases(self, predictor):
        """Test risk prediction with edge case values"""
        edge_cases = [
            {
                'crop_name': 'Wheat',
                'soil_type': 'Loamy',
                'rainfall': 0.0,
                'temperature': -10.0,
                'humidity': 0.0,
                'ph_level': 1.0,
                'pest_pressure': 1.0,
                'disease_risk': 1.0,
                'drought_risk': 1.0,
                'flood_risk': 1.0
            },
            {
                'crop_name': 'Wheat',
                'soil_type': 'Loamy',
                'rainfall': 2000.0,
                'temperature': 50.0,
                'humidity': 100.0,
                'ph_level': 14.0,
                'pest_pressure': 0.0,
                'disease_risk': 0.0,
                'drought_risk': 0.0,
                'flood_risk': 0.0
            }
        ]
        
        for input_data in edge_cases:
            result = predictor.predict_crop_risk(input_data)
            assert 'error' not in result
            assert 'risk_level' in result
    
    def test_risk_prediction_invalid_crop(self, predictor):
        """Test risk prediction with invalid crop name"""
        input_data = {
            'crop_name': 'InvalidCrop',
            'soil_type': 'Loamy',
            'rainfall': 450.5,
            'temperature': 22.3,
            'humidity': 65.2,
            'ph_level': 6.8,
            'pest_pressure': 0.2,
            'disease_risk': 0.1,
            'drought_risk': 0.1,
            'flood_risk': 0.1
        }
        
        result = predictor.predict_crop_risk(input_data)
        assert 'error' in result

class TestYieldPrediction:
    """Test yield prediction functionality"""
    
    @pytest.fixture
    def predictor(self):
        try:
            return ModelPredictor()
        except FileNotFoundError:
            pytest.skip("Models not found. Run train_models.py first.")
    
    def test_yield_prediction_valid_input(self, predictor):
        """Test yield prediction with valid input"""
        input_data = {
            'crop_name': 'Wheat',
            'soil_type': 'Loamy',
            'rainfall': 450.5,
            'temperature': 22.3,
            'humidity': 65.2,
            'ph_level': 6.8,
            'nitrogen_level': 45.2,
            'phosphorus_level': 12.8,
            'potassium_level': 18.5,
            'season': 'Spring',
            'year': 2024
        }
        
        result = predictor.predict_yield(input_data)
        
        assert 'error' not in result
        assert 'predicted_yield' in result
        assert 'yield_range' in result
        assert 'confidence' in result
        assert result['predicted_yield'] > 0
        assert len(result['yield_range']) == 2
        assert result['yield_range'][0] <= result['predicted_yield'] <= result['yield_range'][1]
    
    def test_yield_prediction_edge_cases(self, predictor):
        """Test yield prediction with edge case values"""
        edge_cases = [
            {
                'crop_name': 'Wheat',
                'soil_type': 'Loamy',
                'rainfall': 0.0,
                'temperature': -10.0,
                'humidity': 0.0,
                'ph_level': 1.0,
                'nitrogen_level': 0.0,
                'phosphorus_level': 0.0,
                'potassium_level': 0.0,
                'season': 'Spring',
                'year': 1900
            },
            {
                'crop_name': 'Wheat',
                'soil_type': 'Loamy',
                'rainfall': 2000.0,
                'temperature': 50.0,
                'humidity': 100.0,
                'ph_level': 14.0,
                'nitrogen_level': 100.0,
                'phosphorus_level': 100.0,
                'potassium_level': 100.0,
                'season': 'Summer',
                'year': 2100
            }
        ]
        
        for input_data in edge_cases:
            result = predictor.predict_yield(input_data)
            assert 'error' not in result
            assert 'predicted_yield' in result

class TestInsurancePrediction:
    """Test insurance claim prediction functionality"""
    
    @pytest.fixture
    def predictor(self):
        try:
            return ModelPredictor()
        except FileNotFoundError:
            pytest.skip("Models not found. Run train_models.py first.")
    
    def test_insurance_prediction_valid_input(self, predictor):
        """Test insurance prediction with valid input"""
        input_data = {
            'crop_type': 'Wheat',
            'crop_loss_percentage': 15.5,
            'region': 'California',
            'claim_amount': 2500.00,
            'historical_claims': 0,
            'weather_condition': 'Normal',
            'soil_condition': 'Good'
        }
        
        result = predictor.predict_insurance_claim(input_data)
        
        assert 'error' not in result
        assert 'prediction' in result
        assert 'claim_status' in result
        assert 'probability' in result
        assert 'confidence' in result
        assert result['prediction'] in ['Likely_Approved', 'Likely_Rejected']
        assert 0 <= result['probability'] <= 1
        assert 0 <= result['confidence'] <= 1
    
    def test_insurance_prediction_edge_cases(self, predictor):
        """Test insurance prediction with edge case values"""
        edge_cases = [
            {
                'crop_type': 'Wheat',
                'crop_loss_percentage': 0.0,
                'region': 'California',
                'claim_amount': 0.0,
                'historical_claims': 0,
                'weather_condition': 'Normal',
                'soil_condition': 'Good'
            },
            {
                'crop_type': 'Wheat',
                'crop_loss_percentage': 100.0,
                'region': 'California',
                'claim_amount': 100000.0,
                'historical_claims': 10,
                'weather_condition': 'Hurricane',
                'soil_condition': 'Poor'
            }
        ]
        
        for input_data in edge_cases:
            result = predictor.predict_insurance_claim(input_data)
            assert 'error' not in result
            assert 'prediction' in result

class TestModelAccuracy:
    """Test model accuracy with sample data"""
    
    def test_risk_model_accuracy(self):
        """Test risk model accuracy with sample data"""
        try:
            predictor = ModelPredictor()
            
            # Load sample data
            sample_data = pd.read_csv('../data/crop_risk_data.csv')
            
            correct_predictions = 0
            total_predictions = 0
            
            for _, row in sample_data.head(10).iterrows():  # Test with first 10 samples
                input_data = {
                    'crop_name': row['crop_name'],
                    'soil_type': row['soil_type'],
                    'rainfall': row['rainfall'],
                    'temperature': row['temperature'],
                    'humidity': row['humidity'],
                    'ph_level': row['ph_level'],
                    'pest_pressure': row['pest_pressure'],
                    'disease_risk': row['disease_risk'],
                    'drought_risk': row['drought_risk'],
                    'flood_risk': row['flood_risk']
                }
                
                result = predictor.predict_crop_risk(input_data)
                if 'error' not in result:
                    # Check if prediction is reasonable (not exact match due to model training)
                    predicted_risk = result['risk_level']
                    actual_risk = row['risk_level']
                    
                    # Risk levels are ordinal, so we check if prediction is in reasonable range
                    risk_levels = ['Low', 'Medium', 'High', 'Critical']
                    predicted_idx = risk_levels.index(predicted_risk)
                    actual_idx = risk_levels.index(actual_risk)
                    
                    # Allow prediction to be within 1 level of actual
                    if abs(predicted_idx - actual_idx) <= 1:
                        correct_predictions += 1
                    total_predictions += 1
            
            if total_predictions > 0:
                accuracy = correct_predictions / total_predictions
                assert accuracy >= 0.5  # At least 50% accuracy for reasonable predictions
                
        except FileNotFoundError:
            pytest.skip("Models or data not found. Run train_models.py first.")
    
    def test_yield_model_reasonableness(self):
        """Test yield model produces reasonable predictions"""
        try:
            predictor = ModelPredictor()
            
            # Load sample data
            sample_data = pd.read_csv('../data/yield_data.csv')
            
            for _, row in sample_data.head(5).iterrows():  # Test with first 5 samples
                input_data = {
                    'crop_name': row['crop_name'],
                    'soil_type': row['soil_type'],
                    'rainfall': row['rainfall'],
                    'temperature': row['temperature'],
                    'humidity': row['humidity'],
                    'ph_level': row['ph_level'],
                    'nitrogen_level': row['nitrogen_level'],
                    'phosphorus_level': row['phosphorus_level'],
                    'potassium_level': row['potassium_level'],
                    'season': row['season'],
                    'year': row['year']
                }
                
                result = predictor.predict_yield(input_data)
                if 'error' not in result:
                    predicted_yield = result['predicted_yield']
                    actual_yield = row['yield']
                    
                    # Check if prediction is within reasonable range (within 50% of actual)
                    if actual_yield > 0:
                        relative_error = abs(predicted_yield - actual_yield) / actual_yield
                        assert relative_error <= 0.5  # Within 50% of actual yield
                    
                    # Check if prediction is positive
                    assert predicted_yield > 0
                    
        except FileNotFoundError:
            pytest.skip("Models or data not found. Run train_models.py first.")

if __name__ == "__main__":
    pytest.main([__file__, "-v"])
