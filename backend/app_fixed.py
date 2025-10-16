"""
Fixed Flask Backend Application for Crop Risk and Yield Prediction
Uses robust database connection management
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import requests
import os
from dotenv import load_dotenv
import json
from datetime import datetime
import sys
import logging

# Add parent directory to path for model imports
sys.path.append('..')

# Import our robust database manager
from database_manager import get_db_manager, test_database_connection, get_database_health

# Load environment variables
load_dotenv()

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# Initialize Flask app
app = Flask(__name__)
CORS(app)  # Enable CORS for all routes

# Configure LM Studio API
LM_STUDIO_API_URL = os.getenv('LM_STUDIO_API_URL', 'http://localhost:1234/v1/chat/completions')
logger.info("✅ LM Studio API configured successfully")

# Get database manager
db_manager = get_db_manager()

def log_prediction(user_id: int, prediction_type: str, input_data: dict, 
                  prediction_result: dict, confidence_score: float = None):
    """Log prediction to database safely"""
    try:
        query = """
        INSERT INTO prediction_history (user_id, prediction_type, input_data, prediction_result, confidence_score)
        VALUES (%s, %s, %s, %s, %s)
        """
        
        db_manager.execute_query(
            query, 
            (user_id, prediction_type, json.dumps(input_data), json.dumps(prediction_result), confidence_score),
            fetch=False, 
            commit=True
        )
        logger.info(f"📝 Prediction logged for user {user_id}")
        
    except Exception as e:
        logger.error(f"❌ Error logging prediction: {e}")

def log_chat(user_id: int, message: str, response: str):
    """Log chat interaction to database safely"""
    try:
        query = """
        INSERT INTO chat_history (user_id, message, response)
        VALUES (%s, %s, %s)
        """
        
        db_manager.execute_query(
            query, 
            (user_id, message, response),
            fetch=False, 
            commit=True
        )
        logger.info(f"💬 Chat logged for user {user_id}")
        
    except Exception as e:
        logger.error(f"❌ Error logging chat: {e}")

@app.route('/health', methods=['GET'])
def health_check():
    """Enhanced health check endpoint with database status"""
    try:
        # Get database health
        db_health = get_database_health()
        
        # Overall health status
        overall_healthy = db_health['status'] == 'healthy'
        
        response = {
            'status': 'healthy' if overall_healthy else 'unhealthy',
            'timestamp': datetime.now().isoformat(),
            'message': 'Crop Prediction API is running',
            'database': db_health,
            'lm_studio': 'configured',
            'lm_studio_url': LM_STUDIO_API_URL
        }
        
        status_code = 200 if overall_healthy else 503
        return jsonify(response), status_code
        
    except Exception as e:
        logger.error(f"❌ Health check error: {e}")
        return jsonify({
            'status': 'unhealthy',
            'timestamp': datetime.now().isoformat(),
            'error': str(e)
        }), 503

@app.route('/predict_risk', methods=['POST'])
def predict_risk():
    """
    Predict crop risk level with robust error handling
    """
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['crop_name', 'soil_type', 'rainfall', 'temperature', 'humidity', 'ph_level']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        # Use trained ML model for prediction
        try:
            import sys
            import os
            sys.path.append(os.path.join(os.path.dirname(__file__), '..'))
            from models.model_utils import get_model_predictor
            predictor = get_model_predictor()
            prediction_result = predictor.predict_crop_risk(data)
            
            if 'error' in prediction_result:
                return jsonify({
                    'success': False,
                    'error': prediction_result['error']
                }), 500
            
            # Log prediction if user_id provided
            user_id = data.get('user_id')
            if user_id:
                log_prediction(user_id, 'risk', data, prediction_result, prediction_result.get('confidence'))
            
            return jsonify({
                'success': True,
                'prediction': prediction_result,
                'timestamp': datetime.now().isoformat()
            })
            
        except Exception as e:
            logger.error(f"❌ ML model error: {e}")
            return jsonify({
                'success': False,
                'error': f'Error in ML prediction: {str(e)}'
            }), 500
        
    except Exception as e:
        logger.error(f"❌ Risk prediction error: {e}")
        return jsonify({
            'success': False,
            'error': f'Error in risk prediction: {str(e)}'
        }), 500

@app.route('/predict_yield', methods=['POST'])
def predict_yield():
    """
    Predict crop yield with robust error handling
    """
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['crop_name', 'soil_type', 'rainfall', 'temperature', 'humidity', 
                          'ph_level', 'nitrogen_level', 'phosphorus_level', 'potassium_level']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        # Use trained ML model for prediction
        try:
            import sys
            import os
            sys.path.append(os.path.join(os.path.dirname(__file__), '..'))
            from models.model_utils import get_model_predictor
            predictor = get_model_predictor()
            prediction_result = predictor.predict_yield(data)
            
            if 'error' in prediction_result:
                return jsonify({
                    'success': False,
                    'error': prediction_result['error']
                }), 500
            
            # Log prediction if user_id provided
            user_id = data.get('user_id')
            if user_id:
                log_prediction(user_id, 'yield', data, prediction_result, prediction_result.get('confidence'))
            
            return jsonify({
                'success': True,
                'prediction': prediction_result,
                'timestamp': datetime.now().isoformat()
            })
            
        except Exception as e:
            logger.error(f"❌ ML model error: {e}")
            return jsonify({
                'success': False,
                'error': f'Error in ML prediction: {str(e)}'
            }), 500
        
    except Exception as e:
        logger.error(f"❌ Yield prediction error: {e}")
        return jsonify({
            'success': False,
            'error': f'Error in yield prediction: {str(e)}'
        }), 500

@app.route('/predict_claim', methods=['POST'])
def predict_claim():
    """
    Predict insurance claim approval with robust error handling
    """
    try:
        data = request.get_json()
        
        # Validate required fields
        required_fields = ['crop_type', 'crop_loss_percentage', 'region', 'claim_amount', 
                          'weather_condition', 'soil_condition']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        # Use trained ML model for prediction
        try:
            import sys
            import os
            sys.path.append(os.path.join(os.path.dirname(__file__), '..'))
            from models.model_utils import get_model_predictor
            predictor = get_model_predictor()
            prediction_result = predictor.predict_insurance_claim(data)
            
            if 'error' in prediction_result:
                return jsonify({
                    'success': False,
                    'error': prediction_result['error']
                }), 500
            
            # Log prediction if user_id provided
            user_id = data.get('user_id')
            if user_id:
                log_prediction(user_id, 'claim', data, prediction_result, prediction_result.get('confidence'))
            
            return jsonify({
                'success': True,
                'prediction': prediction_result,
                'timestamp': datetime.now().isoformat()
            })
            
        except Exception as e:
            logger.error(f"❌ ML model error: {e}")
            return jsonify({
                'success': False,
                'error': f'Error in ML prediction: {str(e)}'
            }), 500
        
    except Exception as e:
        logger.error(f"❌ Claim prediction error: {e}")
        return jsonify({
            'success': False,
            'error': f'Error in claim prediction: {str(e)}'
        }), 500

@app.route('/chat', methods=['POST'])
def chat():
    """
    Chat with LM Studio AI assistant with robust error handling
    """
    try:
        data = request.get_json()
        
        if 'message' not in data:
            return jsonify({'error': 'Missing required field: message'}), 400
        
        message = data['message']
        user_id = data.get('user_id')
        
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
            logger.warning(f"❌ LM Studio not available, using fallback: {e}")
            # Fallback response when LM Studio is not available
            fallback_response = f"I'm sorry, but I'm currently unable to connect to the AI service. Please make sure LM Studio is running on {LM_STUDIO_API_URL}. Your question was: '{message}'"
            
            return jsonify({
                'success': True,
                'response': fallback_response,
                'timestamp': datetime.now().isoformat(),
                'note': 'Fallback response - LM Studio not available'
            })
        
    except Exception as e:
        logger.error(f"❌ Chat error: {e}")
        return jsonify({
            'success': False,
            'error': f'Error in chat: {str(e)}'
        }), 500

@app.route('/users', methods=['GET'])
def get_users():
    """Get all users with robust error handling"""
    try:
        query = "SELECT * FROM users ORDER BY created_at DESC"
        users = db_manager.execute_query(query)
        
        return jsonify({
            'success': True,
            'users': users or []
        })
        
    except Exception as e:
        logger.error(f"❌ Error fetching users: {e}")
        return jsonify({
            'success': False,
            'error': f'Error fetching users: {str(e)}'
        }), 500

@app.route('/users', methods=['POST'])
def create_user():
    """Create a new user with robust error handling"""
    try:
        data = request.get_json()
        
        required_fields = ['name', 'email', 'location', 'crop_type']
        for field in required_fields:
            if field not in data:
                return jsonify({'error': f'Missing required field: {field}'}), 400
        
        query = """
        INSERT INTO users (name, email, location, crop_type)
        VALUES (%s, %s, %s, %s)
        """
        
        db_manager.execute_query(
            query, 
            (data['name'], data['email'], data['location'], data['crop_type']),
            fetch=False, 
            commit=True
        )
        
        user_id = db_manager.get_last_insert_id()
        
        return jsonify({
            'success': True,
            'user_id': user_id,
            'message': 'User created successfully'
        })
        
    except Exception as e:
        logger.error(f"❌ Error creating user: {e}")
        return jsonify({
            'success': False,
            'error': f'Error creating user: {str(e)}'
        }), 500

@app.route('/predictions/<int:user_id>', methods=['GET'])
def get_user_predictions(user_id):
    """Get prediction history for a user with robust error handling"""
    try:
        query = """
        SELECT * FROM prediction_history 
        WHERE user_id = %s 
        ORDER BY created_at DESC
        """
        
        predictions = db_manager.execute_query(query, (user_id,))
        
        return jsonify({
            'success': True,
            'predictions': predictions or []
        })
        
    except Exception as e:
        logger.error(f"❌ Error fetching predictions: {e}")
        return jsonify({
            'success': False,
            'error': f'Error fetching predictions: {str(e)}'
        }), 500

@app.route('/chat_history/<int:user_id>', methods=['GET'])
def get_chat_history(user_id):
    """Get chat history for a user with robust error handling"""
    try:
        query = """
        SELECT * FROM chat_history 
        WHERE user_id = %s 
        ORDER BY timestamp DESC
        """
        
        chat_history = db_manager.execute_query(query, (user_id,))
        
        return jsonify({
            'success': True,
            'chat_history': chat_history or []
        })
        
    except Exception as e:
        logger.error(f"❌ Error fetching chat history: {e}")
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
    # Test database connection before starting
    logger.info("🔍 Testing database connection...")
    if test_database_connection():
        logger.info("✅ Database connection successful")
        
        port = int(os.getenv('PORT', 5000))
        debug = os.getenv('FLASK_DEBUG', 'False').lower() == 'true'
        
        logger.info(f"🚀 Starting Crop Prediction API on port {port}")
        logger.info(f"🐛 Debug mode: {debug}")
        
        app.run(host='0.0.0.0', port=port, debug=debug)
    else:
        logger.error("❌ Database connection failed. Please check your configuration.")
        sys.exit(1)
