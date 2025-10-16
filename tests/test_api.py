"""
Test suite for the Crop Prediction API
Tests all endpoints and functionality
"""

import pytest
import requests
import json
import os
from dotenv import load_dotenv

# Load environment variables
load_dotenv()

BASE_URL = f"http://localhost:{os.getenv('PORT', 5000)}"

class TestAPI:
    """Test class for API endpoints"""
    
    def test_health_check(self):
        """Test health check endpoint"""
        response = requests.get(f"{BASE_URL}/health")
        assert response.status_code == 200
        data = response.json()
        assert data['status'] == 'healthy'
        assert 'timestamp' in data
    
    def test_predict_risk_success(self):
        """Test successful risk prediction"""
        payload = {
            "crop_name": "Wheat",
            "soil_type": "Loamy",
            "rainfall": 450.5,
            "temperature": 22.3,
            "humidity": 65.2,
            "ph_level": 6.8,
            "pest_pressure": 0.2,
            "disease_risk": 0.1,
            "drought_risk": 0.1,
            "flood_risk": 0.1,
            "user_id": 1
        }
        
        response = requests.post(f"{BASE_URL}/predict_risk", json=payload)
        assert response.status_code == 200
        data = response.json()
        assert data['success'] == True
        assert 'prediction' in data
        assert 'risk_level' in data['prediction']
        assert 'confidence' in data['prediction']
    
    def test_predict_risk_missing_fields(self):
        """Test risk prediction with missing required fields"""
        payload = {
            "crop_name": "Wheat",
            "soil_type": "Loamy"
            # Missing required fields
        }
        
        response = requests.post(f"{BASE_URL}/predict_risk", json=payload)
        assert response.status_code == 400
        data = response.json()
        assert 'error' in data
    
    def test_predict_yield_success(self):
        """Test successful yield prediction"""
        payload = {
            "crop_name": "Wheat",
            "soil_type": "Loamy",
            "rainfall": 450.5,
            "temperature": 22.3,
            "humidity": 65.2,
            "ph_level": 6.8,
            "nitrogen_level": 45.2,
            "phosphorus_level": 12.8,
            "potassium_level": 18.5,
            "season": "Spring",
            "year": 2024,
            "user_id": 1
        }
        
        response = requests.post(f"{BASE_URL}/predict_yield", json=payload)
        assert response.status_code == 200
        data = response.json()
        assert data['success'] == True
        assert 'prediction' in data
        assert 'predicted_yield' in data['prediction']
        assert 'yield_range' in data['prediction']
    
    def test_predict_yield_missing_fields(self):
        """Test yield prediction with missing required fields"""
        payload = {
            "crop_name": "Wheat",
            "soil_type": "Loamy"
            # Missing required fields
        }
        
        response = requests.post(f"{BASE_URL}/predict_yield", json=payload)
        assert response.status_code == 400
        data = response.json()
        assert 'error' in data
    
    def test_predict_claim_success(self):
        """Test successful insurance claim prediction"""
        payload = {
            "crop_type": "Wheat",
            "crop_loss_percentage": 15.5,
            "region": "California",
            "claim_amount": 2500.00,
            "historical_claims": 0,
            "weather_condition": "Normal",
            "soil_condition": "Good",
            "user_id": 1
        }
        
        response = requests.post(f"{BASE_URL}/predict_claim", json=payload)
        assert response.status_code == 200
        data = response.json()
        assert data['success'] == True
        assert 'prediction' in data
        assert 'prediction' in data['prediction']
        assert 'probability' in data['prediction']
    
    def test_predict_claim_missing_fields(self):
        """Test claim prediction with missing required fields"""
        payload = {
            "crop_type": "Wheat",
            "crop_loss_percentage": 15.5
            # Missing required fields
        }
        
        response = requests.post(f"{BASE_URL}/predict_claim", json=payload)
        assert response.status_code == 400
        data = response.json()
        assert 'error' in data
    
    def test_chat_success(self):
        """Test successful chat interaction"""
        payload = {
            "message": "What is the best time to plant wheat?",
            "user_id": 1
        }
        
        response = requests.post(f"{BASE_URL}/chat", json=payload)
        assert response.status_code == 200
        data = response.json()
        assert data['success'] == True
        assert 'response' in data
        assert len(data['response']) > 0
    
    def test_chat_missing_message(self):
        """Test chat with missing message"""
        payload = {
            "user_id": 1
            # Missing message field
        }
        
        response = requests.post(f"{BASE_URL}/chat", json=payload)
        assert response.status_code == 400
        data = response.json()
        assert 'error' in data
    
    def test_get_users(self):
        """Test getting all users"""
        response = requests.get(f"{BASE_URL}/users")
        assert response.status_code == 200
        data = response.json()
        assert data['success'] == True
        assert 'users' in data
        assert isinstance(data['users'], list)
    
    def test_create_user(self):
        """Test creating a new user"""
        payload = {
            "name": "Test User",
            "email": "test@example.com",
            "location": "Test Location",
            "crop_type": "Wheat"
        }
        
        response = requests.post(f"{BASE_URL}/users", json=payload)
        assert response.status_code == 200
        data = response.json()
        assert data['success'] == True
        assert 'user_id' in data
        assert data['user_id'] > 0
    
    def test_create_user_missing_fields(self):
        """Test creating user with missing required fields"""
        payload = {
            "name": "Test User"
            # Missing required fields
        }
        
        response = requests.post(f"{BASE_URL}/users", json=payload)
        assert response.status_code == 400
        data = response.json()
        assert 'error' in data
    
    def test_get_user_predictions(self):
        """Test getting user predictions"""
        response = requests.get(f"{BASE_URL}/predictions/1")
        assert response.status_code == 200
        data = response.json()
        assert data['success'] == True
        assert 'predictions' in data
        assert isinstance(data['predictions'], list)
    
    def test_get_user_chat_history(self):
        """Test getting user chat history"""
        response = requests.get(f"{BASE_URL}/chat_history/1")
        assert response.status_code == 200
        data = response.json()
        assert data['success'] == True
        assert 'chat_history' in data
        assert isinstance(data['chat_history'], list)
    
    def test_invalid_endpoint(self):
        """Test invalid endpoint returns 404"""
        response = requests.get(f"{BASE_URL}/invalid_endpoint")
        assert response.status_code == 404
        data = response.json()
        assert 'error' in data

class TestDataValidation:
    """Test data validation and edge cases"""
    
    def test_risk_prediction_edge_cases(self):
        """Test risk prediction with edge case values"""
        edge_cases = [
            {
                "crop_name": "Wheat",
                "soil_type": "Loamy",
                "rainfall": 0.0,  # Minimum rainfall
                "temperature": -10.0,  # Very low temperature
                "humidity": 0.0,  # Minimum humidity
                "ph_level": 1.0,  # Very acidic
                "pest_pressure": 1.0,  # Maximum pest pressure
                "disease_risk": 1.0,  # Maximum disease risk
                "drought_risk": 1.0,  # Maximum drought risk
                "flood_risk": 1.0,  # Maximum flood risk
                "user_id": 1
            },
            {
                "crop_name": "Wheat",
                "soil_type": "Loamy",
                "rainfall": 2000.0,  # Very high rainfall
                "temperature": 50.0,  # Very high temperature
                "humidity": 100.0,  # Maximum humidity
                "ph_level": 14.0,  # Very alkaline
                "pest_pressure": 0.0,  # No pest pressure
                "disease_risk": 0.0,  # No disease risk
                "drought_risk": 0.0,  # No drought risk
                "flood_risk": 0.0,  # No flood risk
                "user_id": 1
            }
        ]
        
        for payload in edge_cases:
            response = requests.post(f"{BASE_URL}/predict_risk", json=payload)
            assert response.status_code == 200
            data = response.json()
            assert data['success'] == True
            assert 'prediction' in data
    
    def test_yield_prediction_edge_cases(self):
        """Test yield prediction with edge case values"""
        edge_cases = [
            {
                "crop_name": "Wheat",
                "soil_type": "Loamy",
                "rainfall": 0.0,
                "temperature": -10.0,
                "humidity": 0.0,
                "ph_level": 1.0,
                "nitrogen_level": 0.0,
                "phosphorus_level": 0.0,
                "potassium_level": 0.0,
                "season": "Spring",
                "year": 1900,  # Very old year
                "user_id": 1
            },
            {
                "crop_name": "Wheat",
                "soil_type": "Loamy",
                "rainfall": 2000.0,
                "temperature": 50.0,
                "humidity": 100.0,
                "ph_level": 14.0,
                "nitrogen_level": 100.0,
                "phosphorus_level": 100.0,
                "potassium_level": 100.0,
                "season": "Summer",
                "year": 2100,  # Future year
                "user_id": 1
            }
        ]
        
        for payload in edge_cases:
            response = requests.post(f"{BASE_URL}/predict_yield", json=payload)
            assert response.status_code == 200
            data = response.json()
            assert data['success'] == True
            assert 'prediction' in data

class TestPerformance:
    """Test API performance and load handling"""
    
    def test_concurrent_requests(self):
        """Test handling of concurrent requests"""
        import threading
        import time
        
        results = []
        
        def make_request():
            payload = {
                "crop_name": "Wheat",
                "soil_type": "Loamy",
                "rainfall": 450.5,
                "temperature": 22.3,
                "humidity": 65.2,
                "ph_level": 6.8,
                "user_id": 1
            }
            response = requests.post(f"{BASE_URL}/predict_risk", json=payload)
            results.append(response.status_code == 200)
        
        # Create 10 concurrent requests
        threads = []
        for _ in range(10):
            thread = threading.Thread(target=make_request)
            threads.append(thread)
            thread.start()
        
        # Wait for all threads to complete
        for thread in threads:
            thread.join()
        
        # All requests should succeed
        assert all(results)
        assert len(results) == 10
    
    def test_response_time(self):
        """Test API response time"""
        import time
        
        payload = {
            "crop_name": "Wheat",
            "soil_type": "Loamy",
            "rainfall": 450.5,
            "temperature": 22.3,
            "humidity": 65.2,
            "ph_level": 6.8,
            "user_id": 1
        }
        
        start_time = time.time()
        response = requests.post(f"{BASE_URL}/predict_risk", json=payload)
        end_time = time.time()
        
        response_time = end_time - start_time
        
        assert response.status_code == 200
        assert response_time < 5.0  # Should respond within 5 seconds

if __name__ == "__main__":
    pytest.main([__file__, "-v"])
