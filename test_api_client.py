"""
Simple API Client to test the Crop Prediction Backend
This allows you to test all the API endpoints without needing JavaFX
"""

import requests
import json
import time

BASE_URL = "http://127.0.0.1:5000"

def test_health():
    """Test health endpoint"""
    print("🔍 Testing Health Endpoint...")
    try:
        response = requests.get(f"{BASE_URL}/health")
        if response.status_code == 200:
            data = response.json()
            print("✅ Health Check Successful!")
            print(f"   Status: {data['status']}")
            print(f"   Message: {data['message']}")
            return True
        else:
            print(f"❌ Health Check Failed: {response.status_code}")
            return False
    except Exception as e:
        print(f"❌ Health Check Error: {e}")
        return False

def test_risk_prediction():
    """Test risk prediction endpoint"""
    print("\n🔍 Testing Risk Prediction...")
    try:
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
        if response.status_code == 200:
            data = response.json()
            print("✅ Risk Prediction Successful!")
            prediction = data['prediction']
            print(f"   Risk Level: {prediction['risk_level']}")
            print(f"   Confidence: {prediction['confidence']:.2%}")
            return True
        else:
            print(f"❌ Risk Prediction Failed: {response.status_code}")
            print(f"   Response: {response.text}")
            return False
    except Exception as e:
        print(f"❌ Risk Prediction Error: {e}")
        return False

def test_yield_prediction():
    """Test yield prediction endpoint"""
    print("\n🔍 Testing Yield Prediction...")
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
            "season": "Spring",
            "year": 2024,
            "user_id": 1
        }
        
        response = requests.post(f"{BASE_URL}/predict_yield", json=payload)
        if response.status_code == 200:
            data = response.json()
            print("✅ Yield Prediction Successful!")
            prediction = data['prediction']
            print(f"   Predicted Yield: {prediction['predicted_yield']} tons/hectare")
            print(f"   Confidence: {prediction['confidence']:.2%}")
            return True
        else:
            print(f"❌ Yield Prediction Failed: {response.status_code}")
            print(f"   Response: {response.text}")
            return False
    except Exception as e:
        print(f"❌ Yield Prediction Error: {e}")
        return False

def test_claim_prediction():
    """Test insurance claim prediction endpoint"""
    print("\n🔍 Testing Insurance Claim Prediction...")
    try:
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
        if response.status_code == 200:
            data = response.json()
            print("✅ Claim Prediction Successful!")
            prediction = data['prediction']
            print(f"   Prediction: {prediction['prediction']}")
            print(f"   Probability: {prediction['probability']:.2%}")
            return True
        else:
            print(f"❌ Claim Prediction Failed: {response.status_code}")
            print(f"   Response: {response.text}")
            return False
    except Exception as e:
        print(f"❌ Claim Prediction Error: {e}")
        return False

def test_chat():
    """Test chat endpoint"""
    print("\n🔍 Testing AI Chat...")
    try:
        payload = {
            "message": "What is the best time to plant wheat?",
            "user_id": 1
        }
        
        response = requests.post(f"{BASE_URL}/chat", json=payload)
        if response.status_code == 200:
            data = response.json()
            print("✅ Chat Successful!")
            print(f"   Response: {data['response'][:100]}...")
            return True
        else:
            print(f"❌ Chat Failed: {response.status_code}")
            print(f"   Response: {response.text}")
            return False
    except Exception as e:
        print(f"❌ Chat Error: {e}")
        return False

def interactive_mode():
    """Interactive mode for testing"""
    print("\n" + "="*60)
    print("🌾 CROP PREDICTION API - INTERACTIVE MODE")
    print("="*60)
    print("Available commands:")
    print("1. health - Test health endpoint")
    print("2. risk - Test risk prediction")
    print("3. yield - Test yield prediction")
    print("4. claim - Test insurance claim prediction")
    print("5. chat - Test AI chat")
    print("6. all - Run all tests")
    print("7. quit - Exit")
    print("="*60)
    
    while True:
        try:
            command = input("\nEnter command (or 'help' for options): ").strip().lower()
            
            if command == 'quit' or command == 'exit':
                print("👋 Goodbye!")
                break
            elif command == 'help':
                print("Available commands: health, risk, yield, claim, chat, all, quit")
            elif command == 'health':
                test_health()
            elif command == 'risk':
                test_risk_prediction()
            elif command == 'yield':
                test_yield_prediction()
            elif command == 'claim':
                test_claim_prediction()
            elif command == 'chat':
                test_chat()
            elif command == 'all':
                print("\n🚀 Running All Tests...")
                test_health()
                test_risk_prediction()
                test_yield_prediction()
                test_claim_prediction()
                test_chat()
                print("\n✅ All tests completed!")
            else:
                print("❌ Unknown command. Type 'help' for options.")
                
        except KeyboardInterrupt:
            print("\n👋 Goodbye!")
            break
        except Exception as e:
            print(f"❌ Error: {e}")

def main():
    """Main function"""
    print("🌾 Crop Prediction API Test Client")
    print("="*50)
    
    # First, test if the backend is running
    if not test_health():
        print("\n❌ Backend is not running!")
        print("Please start the backend first:")
        print("   python test_backend_simple.py")
        return
    
    # Run all tests once
    print("\n🚀 Running All API Tests...")
    test_health()
    test_risk_prediction()
    test_yield_prediction()
    test_claim_prediction()
    test_chat()
    
    # Start interactive mode
    interactive_mode()

if __name__ == "__main__":
    main()
