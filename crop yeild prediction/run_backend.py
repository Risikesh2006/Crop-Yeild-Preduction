#!/usr/bin/env python3
"""
Backend startup script for Crop Prediction Application
This script handles the complete backend setup and startup process
"""

import os
import sys
import subprocess
import time
from pathlib import Path

def check_python_version():
    """Check if Python version is 3.8 or higher"""
    if sys.version_info < (3, 8):
        print("❌ Error: Python 3.8 or higher is required")
        print(f"Current version: {sys.version}")
        return False
    print(f"✅ Python version: {sys.version.split()[0]}")
    return True

def check_dependencies():
    """Check if required dependencies are installed"""
    required_packages = [
        'flask', 'flask_cors', 'python-dotenv', 'mysql-connector-python',
        'scikit-learn', 'pandas', 'numpy', 'joblib', 'google-generativeai'
    ]
    
    missing_packages = []
    for package in required_packages:
        try:
            __import__(package.replace('-', '_'))
            print(f"✅ {package}")
        except ImportError:
            missing_packages.append(package)
            print(f"❌ {package}")
    
    if missing_packages:
        print(f"\n❌ Missing packages: {', '.join(missing_packages)}")
        print("Run: pip install -r requirements.txt")
        return False
    
    return True

def check_env_file():
    """Check if .env file exists and has required variables"""
    env_file = Path('.env')
    if not env_file.exists():
        print("❌ .env file not found")
        print("Copy env_template.txt to .env and update the values")
        return False
    
    # Check for required environment variables
    required_vars = ['MYSQL_HOST', 'MYSQL_USER', 'MYSQL_PASSWORD', 'MYSQL_DATABASE', 'GEMINI_API_KEY']
    missing_vars = []
    
    with open(env_file, 'r') as f:
        content = f.read()
        for var in required_vars:
            if f"{var}=" not in content or f"{var}=your_" in content:
                missing_vars.append(var)
    
    if missing_vars:
        print(f"❌ Missing or incomplete environment variables: {', '.join(missing_vars)}")
        print("Please update your .env file with the correct values")
        return False
    
    print("✅ Environment file configured")
    return True

def check_models():
    """Check if ML models are trained and available"""
    model_files = [
        'models/crop_risk_model.joblib',
        'models/yield_model.joblib',
        'models/insurance_model.joblib',
        'models/encoders.joblib',
        'models/scalers.joblib',
        'models/feature_columns.joblib'
    ]
    
    missing_models = []
    for model_file in model_files:
        if not Path(model_file).exists():
            missing_models.append(model_file)
    
    if missing_models:
        print(f"❌ Missing model files: {', '.join(missing_models)}")
        print("Run: python models/train_models.py")
        return False
    
    print("✅ ML models available")
    return True

def test_database_connection():
    """Test database connection"""
    try:
        from dotenv import load_dotenv
        import mysql.connector
        
        load_dotenv()
        
        connection = mysql.connector.connect(
            host=os.getenv('MYSQL_HOST', 'localhost'),
            user=os.getenv('MYSQL_USER', 'root'),
            password=os.getenv('MYSQL_PASSWORD', 'password'),
            database=os.getenv('MYSQL_DATABASE', 'crop_prediction_db')
        )
        
        if connection.is_connected():
            print("✅ Database connection successful")
            connection.close()
            return True
        else:
            print("❌ Database connection failed")
            return False
            
    except Exception as e:
        print(f"❌ Database connection error: {e}")
        return False

def start_backend():
    """Start the Flask backend"""
    print("\n🚀 Starting Crop Prediction Backend...")
    print("=" * 50)
    
    try:
        # Change to backend directory
        os.chdir('backend')
        
        # Start Flask app
        subprocess.run([sys.executable, 'app.py'], check=True)
        
    except KeyboardInterrupt:
        print("\n\n⏹️  Backend stopped by user")
    except subprocess.CalledProcessError as e:
        print(f"\n❌ Error starting backend: {e}")
    except Exception as e:
        print(f"\n❌ Unexpected error: {e}")

def main():
    """Main function to run all checks and start backend"""
    print("🌾 Crop Risk & Yield Prediction Backend")
    print("=" * 50)
    
    # Run all checks
    checks = [
        ("Python Version", check_python_version),
        ("Dependencies", check_dependencies),
        ("Environment File", check_env_file),
        ("ML Models", check_models),
        ("Database Connection", test_database_connection)
    ]
    
    all_passed = True
    for check_name, check_func in checks:
        print(f"\n🔍 Checking {check_name}...")
        if not check_func():
            all_passed = False
    
    if not all_passed:
        print("\n❌ Some checks failed. Please fix the issues above before starting the backend.")
        return
    
    print("\n✅ All checks passed!")
    
    # Ask user if they want to start the backend
    response = input("\n🚀 Start the backend server? (y/n): ").lower().strip()
    if response in ['y', 'yes']:
        start_backend()
    else:
        print("Backend startup cancelled.")

if __name__ == "__main__":
    main()
