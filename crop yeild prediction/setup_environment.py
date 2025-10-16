#!/usr/bin/env python3
"""
Environment Setup Script for Crop Prediction Application
Handles dependency installation and environment configuration
"""

import os
import sys
import subprocess
import platform
from pathlib import Path

def check_python_version():
    """Check if Python version is compatible"""
    if sys.version_info < (3, 8):
        print("❌ Error: Python 3.8 or higher is required")
        print(f"Current version: {sys.version}")
        return False
    print(f"✅ Python version: {sys.version.split()[0]}")
    return True

def install_dependencies():
    """Install required dependencies with fallback options"""
    print("📦 Installing dependencies...")
    
    # Core dependencies that should work on most systems
    core_deps = [
        'Flask==2.3.3',
        'Flask-CORS==4.0.0', 
        'python-dotenv==1.0.0',
        'requests==2.31.0',
        'pytest==7.4.2'
    ]
    
    # Try to install core dependencies first
    try:
        subprocess.run([sys.executable, '-m', 'pip', 'install'] + core_deps, 
                      check=True, capture_output=True)
        print("✅ Core dependencies installed")
    except subprocess.CalledProcessError as e:
        print(f"❌ Failed to install core dependencies: {e}")
        return False
    
    # Try to install MySQL connector
    try:
        subprocess.run([sys.executable, '-m', 'pip', 'install', 'mysql-connector-python==8.1.0'], 
                      check=True, capture_output=True)
        print("✅ MySQL connector installed")
    except subprocess.CalledProcessError:
        print("⚠️  MySQL connector installation failed, trying alternative...")
        try:
            subprocess.run([sys.executable, '-m', 'pip', 'install', 'PyMySQL'], 
                          check=True, capture_output=True)
            print("✅ PyMySQL installed as alternative")
        except subprocess.CalledProcessError as e:
            print(f"❌ Failed to install MySQL connector: {e}")
            return False
    
    # Try to install scikit-learn with fallback
    try:
        subprocess.run([sys.executable, '-m', 'pip', 'install', 'scikit-learn==1.3.0'], 
                      check=True, capture_output=True)
        print("✅ scikit-learn installed")
    except subprocess.CalledProcessError:
        print("⚠️  scikit-learn installation failed, trying latest version...")
        try:
            subprocess.run([sys.executable, '-m', 'pip', 'install', 'scikit-learn'], 
                          check=True, capture_output=True)
            print("✅ scikit-learn (latest) installed")
        except subprocess.CalledProcessError as e:
            print(f"❌ Failed to install scikit-learn: {e}")
            print("⚠️  ML features will be limited")
    
    # Try to install other ML dependencies
    ml_deps = ['pandas==2.0.3', 'numpy==1.24.3', 'joblib==1.3.2']
    for dep in ml_deps:
        try:
            subprocess.run([sys.executable, '-m', 'pip', 'install', dep], 
                          check=True, capture_output=True)
            print(f"✅ {dep.split('==')[0]} installed")
        except subprocess.CalledProcessError:
            print(f"⚠️  {dep.split('==')[0]} installation failed, trying latest version...")
            try:
                subprocess.run([sys.executable, '-m', 'pip', 'install', dep.split('==')[0]], 
                              check=True, capture_output=True)
                print(f"✅ {dep.split('==')[0]} (latest) installed")
            except subprocess.CalledProcessError:
                print(f"❌ Failed to install {dep.split('==')[0]}")
    
    # Try to install Gemini AI
    try:
        subprocess.run([sys.executable, '-m', 'pip', 'install', 'google-generativeai==0.3.2'], 
                      check=True, capture_output=True)
        print("✅ Google Generative AI installed")
    except subprocess.CalledProcessError:
        print("⚠️  Google Generative AI installation failed")
        print("⚠️  Chatbot features will be limited")
    
    return True

def create_env_file():
    """Create .env file from template"""
    env_file = Path('.env')
    template_file = Path('env_template.txt')
    
    if env_file.exists():
        print("✅ .env file already exists")
        return True
    
    if not template_file.exists():
        print("❌ env_template.txt not found")
        return False
    
    # Copy template to .env
    with open(template_file, 'r') as f:
        content = f.read()
    
    with open(env_file, 'w') as f:
        f.write(content)
    
    print("✅ .env file created from template")
    print("⚠️  Please update .env file with your actual values:")
    print("   - MYSQL_PASSWORD=your_actual_password")
    print("   - GEMINI_API_KEY=your_actual_api_key")
    
    return True

def check_mysql_connection():
    """Check if MySQL is accessible"""
    try:
        import mysql.connector
        from dotenv import load_dotenv
        
        load_dotenv()
        
        connection = mysql.connector.connect(
            host=os.getenv('MYSQL_HOST', 'localhost'),
            user=os.getenv('MYSQL_USER', 'root'),
            password=os.getenv('MYSQL_PASSWORD', 'password'),
            port=int(os.getenv('MYSQL_PORT', '3306'))
        )
        
        if connection.is_connected():
            print("✅ MySQL connection successful")
            connection.close()
            return True
        else:
            print("❌ MySQL connection failed")
            return False
            
    except ImportError:
        print("❌ MySQL connector not available")
        return False
    except Exception as e:
        print(f"❌ MySQL connection error: {e}")
        return False

def setup_database():
    """Set up database schema and sample data"""
    try:
        import mysql.connector
        from dotenv import load_dotenv
        
        load_dotenv()
        
        # Connect to MySQL
        connection = mysql.connector.connect(
            host=os.getenv('MYSQL_HOST', 'localhost'),
            user=os.getenv('MYSQL_USER', 'root'),
            password=os.getenv('MYSQL_PASSWORD', 'password'),
            port=int(os.getenv('MYSQL_PORT', '3306'))
        )
        
        cursor = connection.cursor()
        
        # Create database if it doesn't exist
        database_name = os.getenv('MYSQL_DATABASE', 'crop_prediction_db')
        cursor.execute(f"CREATE DATABASE IF NOT EXISTS {database_name}")
        print(f"✅ Database '{database_name}' created/verified")
        
        # Use the database
        cursor.execute(f"USE {database_name}")
        
        # Read and execute schema
        schema_file = Path('database/schema.sql')
        if schema_file.exists():
            with open(schema_file, 'r') as f:
                schema_sql = f.read()
            
            # Split by semicolon and execute each statement
            statements = [stmt.strip() for stmt in schema_sql.split(';') if stmt.strip()]
            for statement in statements:
                if statement:
                    cursor.execute(statement)
            
            print("✅ Database schema created")
        
        # Read and execute sample data
        sample_data_file = Path('database/sample_data.sql')
        if sample_data_file.exists():
            with open(sample_data_file, 'r') as f:
                sample_sql = f.read()
            
            # Split by semicolon and execute each statement
            statements = [stmt.strip() for stmt in sample_sql.split(';') if stmt.strip()]
            for statement in statements:
                if statement:
                    cursor.execute(statement)
            
            print("✅ Sample data inserted")
        
        connection.commit()
        cursor.close()
        connection.close()
        
        return True
        
    except Exception as e:
        print(f"❌ Database setup error: {e}")
        return False

def main():
    """Main setup function"""
    print("🌾 Crop Prediction Application Setup")
    print("=" * 50)
    
    # Check Python version
    if not check_python_version():
        return False
    
    # Install dependencies
    if not install_dependencies():
        print("❌ Dependency installation failed")
        return False
    
    # Create .env file
    if not create_env_file():
        print("❌ Environment file creation failed")
        return False
    
    # Check MySQL connection
    print("\n🔍 Checking MySQL connection...")
    if not check_mysql_connection():
        print("⚠️  MySQL connection failed. Please check your MySQL server and .env configuration.")
        print("   You can still run the application with mock data.")
    else:
        # Set up database
        print("\n🗄️  Setting up database...")
        if setup_database():
            print("✅ Database setup completed")
        else:
            print("⚠️  Database setup failed. You can still run the application with mock data.")
    
    print("\n✅ Setup completed!")
    print("\n📋 Next steps:")
    print("1. Update .env file with your actual MySQL password and Gemini API key")
    print("2. Run: python backend/app_fixed.py")
    print("3. Open your browser to: http://localhost:5000/health")
    
    return True

if __name__ == "__main__":
    success = main()
    if not success:
        sys.exit(1)
