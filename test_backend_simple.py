"""
Simple test script to run the backend without MySQL dependency
This will help us test the basic Flask setup first
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import requests
import os
from dotenv import load_dotenv
import json
from datetime import datetime
import logging

# Load environment variables
load_dotenv()

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# Initialize Flask app
app = Flask(__name__)
CORS(app)

# Configure LM Studio API
LM_STUDIO_API_URL = os.getenv('LM_STUDIO_API_URL', 'http://localhost:1234/v1/chat/completions')

@app.route('/health', methods=['GET'])
def health_check():
    """Health check endpoint"""
    return jsonify({
        'status': 'healthy',
        'timestamp': datetime.now().isoformat(),
        'message': 'Crop Prediction API is running (Simple Mode)',
        'database': 'not_configured',
        'note': 'This is a simple test version without database'
    })

@app.route('/predict_risk', methods=['POST'])
def predict_risk():
    """Mock risk prediction endpoint"""
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['crop_name', 'soil_type', 'rainfall', 'temperature', 'humidity', 'ph_level']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        # Mock prediction
        mock_prediction = {
            'risk_level': 'Medium',
            'confidence': 0.75,
            'probabilities': {
                'Low': 0.25,
                'Medium': 0.50,
                'High': 0.20,
                'Critical': 0.05
            }
        }
        
        return jsonify({
            'success': True,
            'prediction': mock_prediction,
            'timestamp': datetime.now().isoformat(),
            'note': 'This is a mock prediction for testing'
        })
        
    except Exception as e:
        logger.error(f"Risk prediction error: {e}")
        return jsonify({
            'success': False,
            'error': f'Error in risk prediction: {str(e)}'
        }), 500

@app.route('/predict_yield', methods=['POST'])
def predict_yield():
    """Mock yield prediction endpoint"""
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['crop_name', 'soil_type', 'rainfall', 'temperature', 'humidity', 
                          'ph_level', 'nitrogen_level', 'phosphorus_level', 'potassium_level']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        # Mock prediction
        mock_prediction = {
            'predicted_yield': 3.2,
            'yield_range': [2.6, 3.8],
            'confidence': 0.78
        }
        
        return jsonify({
            'success': True,
            'prediction': mock_prediction,
            'timestamp': datetime.now().isoformat(),
            'note': 'This is a mock prediction for testing'
        })
        
    except Exception as e:
        logger.error(f"Yield prediction error: {e}")
        return jsonify({
            'success': False,
            'error': f'Error in yield prediction: {str(e)}'
        }), 500

@app.route('/predict_claim', methods=['POST'])
def predict_claim():
    """Mock insurance claim prediction endpoint"""
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['crop_type', 'crop_loss_percentage', 'region', 'claim_amount', 
                          'weather_condition', 'soil_condition']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        # Mock prediction
        mock_prediction = {
            'prediction': 'Likely_Approved',
            'claim_status': 'Approved',
            'probability': 0.82,
            'confidence': 0.85,
            'probabilities': {
                'Approved': 0.82,
                'Pending': 0.15,
                'Rejected': 0.03
            }
        }
        
        return jsonify({
            'success': True,
            'prediction': mock_prediction,
            'timestamp': datetime.now().isoformat(),
            'note': 'This is a mock prediction for testing'
        })
        
    except Exception as e:
        logger.error(f"Claim prediction error: {e}")
        return jsonify({
            'success': False,
            'error': f'Error in claim prediction: {str(e)}'
        }), 500

@app.route('/chat', methods=['POST'])
def chat():
    """Chat endpoint with LM Studio integration"""
    try:
        data = request.get_json()
        
        if 'message' not in data:
            return jsonify({'error': 'Missing required field: message'}), 400
        
        message = data['message']
        user_id = data.get('user_id')
        
        # Try to use LM Studio first
        try:
            headers = {
                'Content-Type': 'application/json'
            }
            
            payload = {
                'model': 'qwen3-0.6b',
                'messages': [
                    {'role': 'system', 'content': 'You are an agricultural assistant helping farmers with crop-related questions. Provide direct, helpful answers about farming and agriculture. Do not use thinking tags, reasoning blocks, or show your thought process. Give clear, practical advice without any meta-commentary.'},
                    {'role': 'user', 'content': message}
                ],
                'temperature': 0.7,
                'max_tokens': 1000
            }
            
            response = requests.post(LM_STUDIO_API_URL, headers=headers, json=payload, timeout=30)
            response.raise_for_status()
            response_data = response.json()
            
            ai_response = response_data['choices'][0]['message']['content']
            
            # Remove thinking tags and content
            import re
            ai_response = re.sub(r'<think>.*?</think>', '', ai_response, flags=re.DOTALL)
            ai_response = re.sub(r'<thinking>.*?</thinking>', '', ai_response, flags=re.DOTALL)
            ai_response = ai_response.strip()
            
            return jsonify({
                'success': True,
                'response': ai_response,
                'timestamp': datetime.now().isoformat(),
                'note': 'Powered by LM Studio local AI'
            })
            
        except requests.exceptions.RequestException as e:
            logger.warning(f"LM Studio not available, using fallback: {e}")
            # Fallback response when LM Studio is not available
            fallback_response = f"I'm sorry, but I'm currently unable to connect to the AI service. Please make sure LM Studio is running on {LM_STUDIO_API_URL}. Your question was: '{message}'"
            
            return jsonify({
                'success': True,
                'response': fallback_response,
                'timestamp': datetime.now().isoformat(),
                'note': 'Fallback response - LM Studio not available'
            })
        
    except Exception as e:
        logger.error(f"Chat error: {e}")
        return jsonify({
            'success': False,
            'error': f'Error in chat: {str(e)}'
        }), 500

@app.errorhandler(404)
def not_found(error):
    return jsonify({'error': 'Endpoint not found'}), 404

@app.errorhandler(500)
def internal_error(error):
    return jsonify({'error': 'Internal server error'}), 500

if __name__ == '__main__':
    port = int(os.getenv('PORT', 5000))
    debug = os.getenv('FLASK_DEBUG', 'False').lower() == 'true'
    
    print("=" * 60)
    print("Crop Prediction API - Simple Test Version")
    print("=" * 60)
    print(f"Starting server on port {port}")
    print(f"Debug mode: {debug}")
    print("=" * 60)
    print("Available endpoints:")
    print("- GET  /health")
    print("- POST /predict_risk")
    print("- POST /predict_yield") 
    print("- POST /predict_claim")
    print("- POST /chat")
    print("=" * 60)
    print("Note: This is a test version with mock data")
    print("=" * 60)
    
    app.run(host='0.0.0.0', port=port, debug=debug)
