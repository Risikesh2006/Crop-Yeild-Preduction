# Crop Risk and Yield Prediction Application - Setup Instructions

## 🚀 Quick Start Guide

This guide will help you set up and run the complete Crop Risk and Yield Prediction Application.

## 📋 Prerequisites

Before starting, ensure you have the following installed:

### Required Software

- **Python 3.8+** - [Download Python](https://www.python.org/downloads/)
- **Java 11+** - [Download OpenJDK](https://adoptium.net/)
- **MySQL 8.0+** - [Download MySQL](https://dev.mysql.com/downloads/mysql/)
- **Gradle** - [Download Gradle](https://gradle.org/install/)

### Required Accounts

- **Google Gemini API Key** - [Get API Key](https://makersuite.google.com/app/apikey)

## 🛠️ Installation Steps

### Step 1: Clone and Setup Project

1. **Extract the project files** to your desired location
2. **Open terminal/command prompt** and navigate to the project directory

### Step 2: Backend Setup (Python Flask)

1. **Install Python dependencies:**

   ```bash
   pip install -r requirements.txt
   ```

2. **Set up environment variables:**

   ```bash
   # Copy the environment template
   cp env_template.txt .env

   # Edit .env file with your configuration
   # Update the following values:
   # - MYSQL_PASSWORD=your_mysql_password
   # - LM_STUDIO_API_URL=http://localhost:1234/v1/chat/completions
   ```

3. **Set up MySQL database:**

   ```bash
   # Connect to MySQL as root
   mysql -u root -p

   # Run the schema script
   source database/schema.sql

   # Run the sample data script
   source database/sample_data.sql

   # Exit MySQL
   exit
   ```

4. **Train ML models:**

   ```bash
   python models/train_models.py
   ```

5. **Start the Flask backend:**

   ```bash
   python backend/app.py
   ```

   The backend will start on `http://localhost:5000`

### Step 3: Frontend Setup (JavaFX)

1. **Navigate to frontend directory:**

   ```bash
   cd frontend
   ```

2. **Build the JavaFX application:**

   ```bash
   # On Windows
   gradlew build

   # On Linux/Mac
   ./gradlew build
   ```

3. **Run the JavaFX application:**

   ```bash
   # On Windows
   gradlew run

   # On Linux/Mac
   ./gradlew run
   ```

## 🔧 Configuration

### Environment Variables (.env file)

```env
# Database Configuration
MYSQL_HOST=localhost
MYSQL_USER=root
MYSQL_PASSWORD=your_password_here
MYSQL_DATABASE=crop_prediction_db

# API Configuration
PORT=5000
LM_STUDIO_API_URL=http://localhost:1234/v1/chat/completions

# Flask Configuration
FLASK_ENV=development
FLASK_DEBUG=True
```

### Database Configuration

The application uses MySQL with the following default settings:

- **Host:** localhost
- **Port:** 3306
- **Database:** crop_prediction_db
- **User:** root (or your MySQL username)

## 🧪 Testing

### Run API Tests

```bash
# Install test dependencies
pip install pytest pytest-flask

# Run API tests
pytest tests/test_api.py -v
```

### Run Model Tests

```bash
# Run model tests
pytest tests/test_models.py -v
```

### Run All Tests

```bash
# Run all tests
pytest tests/ -v
```

## 📱 Using the Application

### 1. Dashboard

- View system status and statistics
- Quick access to all features
- API connection testing

### 2. Crop Risk Prediction

- Select crop type and soil type
- Enter environmental parameters
- Get risk level prediction with confidence scores

### 3. Yield Prediction

- Input crop and soil parameters
- Enter nutrient levels and seasonal data
- Receive yield predictions with confidence intervals

### 4. Insurance Claim Prediction

- Enter claim details and crop loss information
- Get approval probability prediction
- View detailed analysis and recommendations

### 5. AI Chatbot

- Ask agricultural questions
- Get expert advice on crop management
- Powered by LM Studio Local AI

### 6. Settings

- Configure API settings
- View application information
- Manage system users

## 🔍 Troubleshooting

### Common Issues

#### 1. Database Connection Error

```
Error: Can't connect to MySQL server
```

**Solution:**

- Ensure MySQL is running
- Check username/password in .env file
- Verify database exists

#### 2. Model Loading Error

```
Error loading models: FileNotFoundError
```

**Solution:**

- Run `python models/train_models.py` first
- Ensure you're in the correct directory

#### 3. Gemini API Error

```
Error in chat: API key not found
```

**Solution:**

- Get API key from Google AI Studio
- Add it to .env file
- Restart the backend

#### 4. JavaFX Application Won't Start

```
Error: JavaFX runtime components are missing
```

**Solution:**

- Ensure Java 11+ is installed
- Check JAVA_HOME environment variable
- Use `gradlew run` instead of `java -jar`

#### 5. Port Already in Use

```
Error: Address already in use
```

**Solution:**

- Change PORT in .env file
- Kill existing process using the port
- Restart the backend

### Performance Issues

#### Slow Predictions

- Ensure models are properly loaded
- Check system resources
- Consider using smaller datasets for testing

#### High Memory Usage

- Close unused applications
- Increase system RAM if possible
- Monitor database connection pool

## 📊 API Endpoints

### Health Check

```
GET /health
```

### Predictions

```
POST /predict_risk
POST /predict_yield
POST /predict_claim
```

### Chat

```
POST /chat
```

### Users

```
GET /users
POST /users
GET /predictions/{user_id}
GET /chat_history/{user_id}
```

## 🗄️ Database Schema

### Tables

- **users** - User information
- **crop_data** - Historical crop yield data
- **crop_risk_data** - Risk assessment data
- **insurance_claims** - Insurance claim records
- **chat_history** - Chatbot interactions
- **prediction_history** - Prediction logs

## 🔐 Security Notes

- Keep your .env file secure and never commit it to version control
- Use strong passwords for MySQL
- Regularly update dependencies
- Monitor API usage for Gemini

## 📞 Support

If you encounter issues:

1. Check the troubleshooting section above
2. Verify all prerequisites are installed
3. Ensure all configuration files are correct
4. Check the application logs for detailed error messages

## 🎯 Next Steps

After successful setup:

1. **Explore the features** - Try all prediction modules
2. **Add your own data** - Import custom datasets
3. **Customize models** - Retrain with your data
4. **Extend functionality** - Add new features
5. **Deploy to production** - Set up for production use

## 📝 License

This project is provided as-is for educational and development purposes.

---

**Happy Farming! 🌾**
