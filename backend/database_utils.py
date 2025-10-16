"""
Database utility functions for the Crop Prediction Application
"""

import mysql.connector
from mysql.connector import Error
import os
from dotenv import load_dotenv

# Load environment variables
load_dotenv()

# Database configuration
DB_CONFIG = {
    'host': os.getenv('MYSQL_HOST', 'localhost'),
    'user': os.getenv('MYSQL_USER', 'root'),
    'password': os.getenv('MYSQL_PASSWORD', 'password'),
    'database': os.getenv('MYSQL_DATABASE', 'crop_prediction_db'),
    'port': 3306
}

class DatabaseManager:
    def __init__(self):
        self.connection = None
        
    def connect(self):
        """Establish database connection"""
        try:
            self.connection = mysql.connector.connect(**DB_CONFIG)
            if self.connection.is_connected():
                print("Successfully connected to MySQL database")
                return True
        except Error as e:
            print(f"Error connecting to MySQL: {e}")
            return False
            
    def disconnect(self):
        """Close database connection"""
        if self.connection and self.connection.is_connected():
            self.connection.close()
            print("MySQL connection closed")
            
    def execute_query(self, query, params=None, fetch=True):
        """Execute a database query"""
        try:
            if not self.connection or not self.connection.is_connected():
                self.connect()
                
            cursor = self.connection.cursor(dictionary=True)
            cursor.execute(query, params)
            
            if fetch:
                result = cursor.fetchall()
                cursor.close()
                return result
            else:
                self.connection.commit()
                last_id = cursor.lastrowid
                cursor.close()
                return last_id
                
        except Error as e:
            print(f"Error executing query: {e}")
            return None
            
    def insert_user(self, name, email, location, crop_type):
        """Insert a new user"""
        query = """
        INSERT INTO users (name, email, location, crop_type)
        VALUES (%s, %s, %s, %s)
        """
        return self.execute_query(query, (name, email, location, crop_type), fetch=False)
        
    def get_user_by_id(self, user_id):
        """Get user by ID"""
        query = "SELECT * FROM users WHERE id = %s"
        result = self.execute_query(query, (user_id,))
        return result[0] if result else None
        
    def get_all_users(self):
        """Get all users"""
        query = "SELECT * FROM users ORDER BY created_at DESC"
        return self.execute_query(query)
        
    def insert_crop_data(self, crop_name, soil_type, rainfall, temperature, humidity, 
                        ph_level, nitrogen_level, phosphorus_level, potassium_level, 
                        yield_value, season, year):
        """Insert crop data"""
        query = """
        INSERT INTO crop_data (crop_name, soil_type, rainfall, temperature, humidity, 
                              ph_level, nitrogen_level, phosphorus_level, potassium_level, 
                              yield, season, year)
        VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        return self.execute_query(query, (
            crop_name, soil_type, rainfall, temperature, humidity, ph_level,
            nitrogen_level, phosphorus_level, potassium_level, yield_value, season, year
        ), fetch=False)
        
    def insert_insurance_claim(self, user_id, crop_type, crop_loss_percentage, region, 
                              claim_amount, historical_claims, weather_condition, 
                              soil_condition, claim_status='Pending', prediction_result=None):
        """Insert insurance claim"""
        query = """
        INSERT INTO insurance_claims (user_id, crop_type, crop_loss_percentage, region, 
                                     claim_amount, historical_claims, weather_condition, 
                                     soil_condition, claim_status, prediction_result)
        VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        return self.execute_query(query, (
            user_id, crop_type, crop_loss_percentage, region, claim_amount,
            historical_claims, weather_condition, soil_condition, claim_status, prediction_result
        ), fetch=False)
        
    def get_claims_by_user(self, user_id):
        """Get insurance claims by user"""
        query = """
        SELECT * FROM insurance_claims 
        WHERE user_id = %s 
        ORDER BY created_at DESC
        """
        return self.execute_query(query, (user_id,))
        
    def update_claim_status(self, claim_id, status, prediction_result=None):
        """Update insurance claim status"""
        query = """
        UPDATE insurance_claims 
        SET claim_status = %s, prediction_result = %s, updated_at = CURRENT_TIMESTAMP
        WHERE id = %s
        """
        return self.execute_query(query, (status, prediction_result, claim_id), fetch=False)
        
    def insert_chat_history(self, user_id, message, response):
        """Insert chat history"""
        query = """
        INSERT INTO chat_history (user_id, message, response)
        VALUES (%s, %s, %s)
        """
        return self.execute_query(query, (user_id, message, response), fetch=False)
        
    def get_chat_history(self, user_id, limit=50):
        """Get chat history for user"""
        query = """
        SELECT * FROM chat_history 
        WHERE user_id = %s 
        ORDER BY timestamp DESC 
        LIMIT %s
        """
        return self.execute_query(query, (user_id, limit))
        
    def insert_prediction_history(self, user_id, prediction_type, input_data, 
                                 prediction_result, confidence_score=None):
        """Insert prediction history"""
        query = """
        INSERT INTO prediction_history (user_id, prediction_type, input_data, 
                                       prediction_result, confidence_score)
        VALUES (%s, %s, %s, %s, %s)
        """
        return self.execute_query(query, (
            user_id, prediction_type, input_data, prediction_result, confidence_score
        ), fetch=False)
        
    def get_prediction_history(self, user_id, prediction_type=None, limit=50):
        """Get prediction history for user"""
        if prediction_type:
            query = """
            SELECT * FROM prediction_history 
            WHERE user_id = %s AND prediction_type = %s
            ORDER BY created_at DESC 
            LIMIT %s
            """
            return self.execute_query(query, (user_id, prediction_type, limit))
        else:
            query = """
            SELECT * FROM prediction_history 
            WHERE user_id = %s 
            ORDER BY created_at DESC 
            LIMIT %s
            """
            return self.execute_query(query, (user_id, limit))
            
    def get_crop_statistics(self):
        """Get crop statistics"""
        query = """
        SELECT 
            crop_name,
            COUNT(*) as total_records,
            AVG(yield) as avg_yield,
            MIN(yield) as min_yield,
            MAX(yield) as max_yield
        FROM crop_data 
        GROUP BY crop_name
        """
        return self.execute_query(query)
        
    def get_risk_statistics(self):
        """Get risk statistics"""
        query = """
        SELECT 
            risk_level,
            COUNT(*) as count,
            AVG(pest_pressure) as avg_pest_pressure,
            AVG(disease_risk) as avg_disease_risk,
            AVG(drought_risk) as avg_drought_risk,
            AVG(flood_risk) as avg_flood_risk
        FROM crop_risk_data 
        GROUP BY risk_level
        """
        return self.execute_query(query)
        
    def get_claim_statistics(self):
        """Get insurance claim statistics"""
        query = """
        SELECT 
            claim_status,
            COUNT(*) as count,
            AVG(claim_amount) as avg_amount,
            AVG(crop_loss_percentage) as avg_loss_percentage
        FROM insurance_claims 
        GROUP BY claim_status
        """
        return self.execute_query(query)

# Global database manager instance
db_manager = DatabaseManager()

def get_db_manager():
    """Get database manager instance"""
    return db_manager
