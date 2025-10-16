"""
Flask Backend Application for Crop Risk and Yield Prediction
Main application file with all API endpoints
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import mysql.connector
from mysql.connector import Error
import requests
import os
from dotenv import load_dotenv
import json
from datetime import datetime
import sys
sys.path.append('..')
from models.model_utils import get_model_predictor

# Load environment variables
load_dotenv()

# Initialize Flask app
app = Flask(__name__)
CORS(app)  # Enable CORS for all routes

# Configure LM Studio API
LM_STUDIO_API_URL = os.getenv('LM_STUDIO_API_URL', 'http://localhost:1234/v1/chat/completions')

# Database configuration
DB_CONFIG = {
    'host': os.getenv('MYSQL_HOST', 'localhost'),
    'user': os.getenv('MYSQL_USER', 'root'),
    'password': os.getenv('MYSQL_PASSWORD', 'password'),
    'database': os.getenv('MYSQL_DATABASE', 'crop_prediction_db'),
    'port': 3306
}

def get_db_connection():
    """Get database connection"""
    try:
        connection = mysql.connector.connect(**DB_CONFIG)
        return connection
    except Error as e:
        print(f"Error connecting to MySQL: {e}")
        return None

def log_prediction(user_id, prediction_type, input_data, prediction_result, confidence_score=None):
    """Log prediction to database"""
    try:
        connection = get_db_connection()
        if connection:
            cursor = connection.cursor()
            query = """
            INSERT INTO prediction_history (user_id, prediction_type, input_data, prediction_result, confidence_score)
            VALUES (%s, %s, %s, %s, %s)
            """
            cursor.execute(query, (
                user_id,
                prediction_type,
                json.dumps(input_data),
                json.dumps(prediction_result),
                confidence_score
            ))
            connection.commit()
            cursor.close()
            connection.close()
    except Error as e:
        print(f"Error logging prediction: {e}")

def log_chat(user_id, message, response):
    """Log chat interaction to database"""
    try:
        connection = get_db_connection()
        if connection:
            cursor = connection.cursor()
            query = """
            INSERT INTO chat_history (user_id, message, response)
            VALUES (%s, %s, %s)
            """
            cursor.execute(query, (user_id, message, response))
            connection.commit()
            cursor.close()
            connection.close()
    except Error as e:
        print(f"Error logging chat: {e}")

@app.route('/health', methods=['GET'])
def health_check():
    """Health check endpoint"""
    return jsonify({
        'status': 'healthy',
        'timestamp': datetime.now().isoformat(),
        'message': 'Crop Prediction API is running'
    })

@app.route('/predict_risk', methods=['POST'])
def predict_risk():
    """
    Predict crop risk level
    Expected JSON input:
    {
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
    """
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['crop_name', 'soil_type', 'rainfall', 'temperature', 'humidity', 'ph_level']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        # Get model predictor
        predictor = get_model_predictor()
        
        # Make prediction
        result = predictor.predict_crop_risk(data)
        
        if 'error' in result:
            return jsonify(result), 500
        
        # Log prediction
        user_id = data.get('user_id')
        if user_id:
            log_prediction(user_id, 'risk', data, result, result.get('confidence'))
        
        return jsonify({
            'success': True,
            'prediction': result,
            'timestamp': datetime.now().isoformat()
        })
        
    except Exception as e:
        return jsonify({
            'success': False,
            'error': f'Error in risk prediction: {str(e)}'
        }), 500

@app.route('/predict_yield', methods=['POST'])
def predict_yield():
    """
    Predict crop yield
    Expected JSON input:
    {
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
    """
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['crop_name', 'soil_type', 'rainfall', 'temperature', 'humidity', 
                          'ph_level', 'nitrogen_level', 'phosphorus_level', 'potassium_level']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        # Get model predictor
        predictor = get_model_predictor()
        
        # Make prediction
        result = predictor.predict_yield(data)
        
        if 'error' in result:
            return jsonify(result), 500
        
        # Log prediction
        user_id = data.get('user_id')
        if user_id:
            log_prediction(user_id, 'yield', data, result, result.get('confidence'))
        
        return jsonify({
            'success': True,
            'prediction': result,
            'timestamp': datetime.now().isoformat()
        })
        
    except Exception as e:
        return jsonify({
            'success': False,
            'error': f'Error in yield prediction: {str(e)}'
        }), 500

@app.route('/predict_claim', methods=['POST'])
def predict_claim():
    """
    Predict insurance claim approval
    Expected JSON input:
    {
        "crop_type": "Wheat",
        "crop_loss_percentage": 15.5,
        "region": "California",
        "claim_amount": 2500.00,
        "historical_claims": 0,
        "weather_condition": "Normal",
        "soil_condition": "Good",
        "user_id": 1
    }
    """
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['crop_type', 'crop_loss_percentage', 'region', 'claim_amount', 
                          'weather_condition', 'soil_condition']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        # Get model predictor
        predictor = get_model_predictor()
        
        # Make prediction
        result = predictor.predict_insurance_claim(data)
        
        if 'error' in result:
            return jsonify(result), 500
        
        # Log prediction
        user_id = data.get('user_id')
        if user_id:
            log_prediction(user_id, 'claim', data, result, result.get('confidence'))
        
        return jsonify({
            'success': True,
            'prediction': result,
            'timestamp': datetime.now().isoformat()
        })
        
    except Exception as e:
        return jsonify({
            'success': False,
            'error': f'Error in claim prediction: {str(e)}'
        }), 500

@app.route('/chat', methods=['POST'])
def chat():
    """
    Chat with LM Studio AI assistant
    Expected JSON input:
    {
        "message": "What is the best time to plant wheat?",
        "user_id": 1
    }
    """
    try:
        data = request.get_json()
        
        if 'message' not in data:
            return jsonify({'error': 'Missing required field: message'}), 400
        
        message = data['message']
        user_id = data.get('user_id')
        
        # Create a context-aware prompt for agricultural assistance
        prompt = f"""
        You are an agricultural assistant helping farmers with crop-related questions. 
        Please provide helpful, accurate, and practical advice about farming, crop management, 
        soil health, weather conditions, and agricultural best practices.
        
        User question: {message}
        
        Please provide a clear, concise, and helpful response. If the question is not related 
        to agriculture, politely redirect the conversation back to agricultural topics.
        """
        
        # Generate response using LM Studio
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
        
        try:
            response = requests.post(LM_STUDIO_API_URL, headers=headers, json=payload, timeout=30)
            response.raise_for_status()
            response_data = response.json()
            
            ai_response = response_data['choices'][0]['message']['content']
            
            # Remove thinking tags and content
            import re
            ai_response = re.sub(r'<think>.*?</think>', '', ai_response, flags=re.DOTALL)
            ai_response = re.sub(r'<thinking>.*?</thinking>', '', ai_response, flags=re.DOTALL)
            ai_response = ai_response.strip()
            
            # Log chat interaction
            if user_id:
                log_chat(user_id, message, ai_response)
            
            return jsonify({
                'success': True,
                'response': ai_response,
                'timestamp': datetime.now().isoformat()
            })
            
        except requests.exceptions.RequestException as e:
            # Fallback response when LM Studio is not available
            fallback_response = f"I'm sorry, but I'm currently unable to connect to the AI service. Please make sure LM Studio is running on {LM_STUDIO_API_URL}. Your question was: '{message}'"
            
            return jsonify({
                'success': True,
                'response': fallback_response,
                'timestamp': datetime.now().isoformat(),
                'note': 'Fallback response - LM Studio not available'
            })
        
    except Exception as e:
        return jsonify({
            'success': False,
            'error': f'Error in chat: {str(e)}'
        }), 500

@app.route('/users', methods=['GET'])
def get_users():
    """Get all users"""
    try:
        connection = get_db_connection()
        if not connection:
            return jsonify({'error': 'Database connection failed'}), 500
        
        cursor = connection.cursor(dictionary=True)
        cursor.execute("SELECT * FROM users ORDER BY created_at DESC")
        users = cursor.fetchall()
        
        cursor.close()
        connection.close()
        
        return jsonify({
            'success': True,
            'users': users
        })
        
    except Exception as e:
        return jsonify({
            'success': False,
            'error': f'Error fetching users: {str(e)}'
        }), 500

@app.route('/users', methods=['POST'])
def create_user():
    """Create a new user"""
    try:
        data = request.get_json()
        
        required_fields = ['name', 'email', 'location', 'crop_type']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        connection = get_db_connection()
        if not connection:
            return jsonify({'error': 'Database connection failed'}), 500
        
        cursor = connection.cursor()
        query = """
        INSERT INTO users (name, email, location, crop_type)
        VALUES (%s, %s, %s, %s)
        """
        cursor.execute(query, (
            data['name'],
            data['email'],
            data['location'],
            data['crop_type']
        ))
        connection.commit()
        user_id = cursor.lastrowid
        
        cursor.close()
        connection.close()
        
        return jsonify({
            'success': True,
            'user_id': user_id,
            'message': 'User created successfully'
        })
        
    except Exception as e:
        return jsonify({
            'success': False,
            'error': f'Error creating user: {str(e)}'
        }), 500

@app.route('/predictions/<int:user_id>', methods=['GET'])
def get_user_predictions(user_id):
    """Get prediction history for a user"""
    try:
        connection = get_db_connection()
        if not connection:
            return jsonify({'error': 'Database connection failed'}), 500
        
        cursor = connection.cursor(dictionary=True)
        cursor.execute("""
            SELECT * FROM prediction_history 
            WHERE user_id = %s 
            ORDER BY created_at DESC
        """, (user_id,))
        predictions = cursor.fetchall()
        
        cursor.close()
        connection.close()
        
        return jsonify({
            'success': True,
            'predictions': predictions
        })
        
    except Exception as e:
        return jsonify({
            'success': False,
            'error': f'Error fetching predictions: {str(e)}'
        }), 500

@app.route('/chat_history/<int:user_id>', methods=['GET'])
def get_chat_history(user_id):
    """Get chat history for a user"""
    try:
        connection = get_db_connection()
        if not connection:
            return jsonify({'error': 'Database connection failed'}), 500
        
        cursor = connection.cursor(dictionary=True)
        cursor.execute("""
            SELECT * FROM chat_history 
            WHERE user_id = %s 
            ORDER BY timestamp DESC
        """, (user_id,))
        chat_history = cursor.fetchall()
        
        cursor.close()
        connection.close()
        
        return jsonify({
            'success': True,
            'chat_history': chat_history
        })
        
    except Exception as e:
        return jsonify({
            'success': False,
            'error': f'Error fetching chat history: {str(e)}'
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
    
    print(f"Starting Crop Prediction API on port {port}")
    print(f"Debug mode: {debug}")
    
    app.run(host='0.0.0.0', port=port, debug=debug)
