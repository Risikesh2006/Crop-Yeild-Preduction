"""
Simple API Client to test the Crop Prediction Backend
"""

import requests
import json

BASE_URL = "http://127.0.0.1:5000"

def test_health():
    """Test health endpoint"""
    print("Testing Health Endpoint...")
    try:
        response = requests.get(f"{BASE_URL}/health")
        if response.status_code == 200:
            data = response.json()
            print("SUCCESS: Health Check!")
            print(f"   Status: {data['status']}")
            print(f"   Message: {data['message']}")
            return True
        else:
            print(f"FAILED: Health Check - {response.status_code}")
            return False
    except Exception as e:
        print(f"ERROR: Health Check - {e}")
        return False

def test_risk_prediction():
    """Test risk prediction endpoint"""
    print("\nTesting Risk Prediction...")
    try:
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
        if response.status_code == 200:
            data = response.json()
            print("SUCCESS: Risk Prediction!")
            prediction = data['prediction']
            print(f"   Risk Level: {prediction['risk_level']}")
            print(f"   Confidence: {prediction['confidence']:.2%}")
            return True
        else:
            print(f"FAILED: Risk Prediction - {response.status_code}")
            return False
    except Exception as e:
        print(f"ERROR: Risk Prediction - {e}")
        return False

def test_yield_prediction():
    """Test yield prediction endpoint"""
    print("\nTesting Yield Prediction...")
    try:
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
            "user_id": 1
        }
        
        response = requests.post(f"{BASE_URL}/predict_yield", json=payload)
        if response.status_code == 200:
            data = response.json()
            print("SUCCESS: Yield Prediction!")
            prediction = data['prediction']
            print(f"   Predicted Yield: {prediction['predicted_yield']} tons/hectare")
            print(f"   Confidence: {prediction['confidence']:.2%}")
            return True
        else:
            print(f"FAILED: Yield Prediction - {response.status_code}")
            return False
    except Exception as e:
        print(f"ERROR: Yield Prediction - {e}")
        return False

def test_chat():
    """Test chat endpoint"""
    print("\nTesting AI Chat...")
    try:
        payload = {
            "message": "What is the best time to plant wheat?",
            "user_id": 1
        }
        
        response = requests.post(f"{BASE_URL}/chat", json=payload)
        if response.status_code == 200:
            data = response.json()
            print("SUCCESS: Chat!")
            print(f"   Response: {data['response'][:100]}...")
            return True
        else:
            print(f"FAILED: Chat - {response.status_code}")
            return False
    except Exception as e:
        print(f"ERROR: Chat - {e}")
        return False

def main():
    """Main function"""
    print("Crop Prediction API Test Client")
    print("=" * 50)
    
    # Test if the backend is running
    if not test_health():
        print("\nERROR: Backend is not running!")
        print("Please start the backend first:")
        print("   python test_backend_simple.py")
        return
    
    # Run all tests
    print("\nRunning All API Tests...")
    test_health()
    test_risk_prediction()
    test_yield_prediction()
    test_chat()
    
    print("\nAll tests completed!")
    print("\nYou can also test the API manually:")
    print("1. Open your browser and go to: http://127.0.0.1:5000/health")
    print("2. Use tools like Postman to test the POST endpoints")
    print("3. The backend is running and ready to use!")

if __name__ == "__main__":
    main()
