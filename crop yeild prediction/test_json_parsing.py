"""
Test script to verify JSON parsing fix
"""

import requests
import json

def test_risk_prediction():
    """Test risk prediction with the exact same data the frontend sends"""
    
    print("Testing Risk Prediction with JSON Parsing Fix...")
    print("=" * 60)
    
    # Test data (same as frontend sends)
    test_data = {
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
    
    print("Sending request to backend...")
    print("Data:", json.dumps(test_data, indent=2))
    
    try:
        response = requests.post('http://127.0.0.1:5000/predict_risk', json=test_data)
        
        print(f"\nResponse Status: {response.status_code}")
        print("Response Body:")
        print(json.dumps(response.json(), indent=2))
        
        if response.status_code == 200:
            data = response.json()
            
            # Test JSON parsing (simulating frontend parsing)
            print("\n" + "=" * 60)
            print("TESTING JSON PARSING (Frontend Simulation)")
            print("=" * 60)
            
            # Check if response indicates success
            if data.get('success') == True or 'prediction' in data:
                print("✅ SUCCESS: Response indicates successful prediction")
                
                # Extract prediction data
                prediction = data.get('prediction', {})
                risk_level = prediction.get('risk_level', 'N/A')
                confidence = prediction.get('confidence', 0)
                
                print(f"✅ Risk Level: {risk_level}")
                print(f"✅ Confidence: {confidence:.2%}")
                
                # Test nested object access
                print(f"✅ Nested access - prediction.risk_level: {risk_level}")
                print(f"✅ Nested access - prediction.confidence: {confidence}")
                
                print("\n🎉 JSON PARSING FIX IS WORKING!")
                print("The frontend should now correctly display:")
                print(f"   Risk Level: {risk_level}")
                print(f"   Confidence: {confidence:.2%}")
                
            else:
                print("❌ FAILED: Response does not indicate success")
                
        else:
            print(f"❌ FAILED: HTTP {response.status_code}")
            
    except Exception as e:
        print(f"❌ ERROR: {e}")

if __name__ == "__main__":
    test_risk_prediction()
