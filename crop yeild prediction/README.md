# Crop Risk and Yield Prediction Application

A comprehensive cross-platform application for crop risk assessment, yield prediction, insurance claim prediction, and agricultural assistance through an AI chatbot.

## 🏗️ Project Structure

```
crop-prediction-app/
├── frontend/                 # JavaFX Application
│   ├── src/
│   ├── resources/
│   └── build.gradle
├── backend/                  # Python Flask API
│   ├── app.py
│   ├── models/
│   ├── routes/
│   └── utils/
├── models/                   # ML Models and Training
│   ├── train_models.py
│   ├── crop_risk_model.joblib
│   ├── yield_model.joblib
│   └── insurance_model.joblib
├── database/                 # Database Scripts
│   ├── schema.sql
│   └── sample_data.sql
├── data/                     # Sample Datasets
│   ├── crop_risk_data.csv
│   ├── yield_data.csv
│   └── insurance_data.csv
├── tests/                    # Test Files
├── .env                      # Environment Variables
├── requirements.txt
└── README.md
```

## 🚀 Quick Start

### Prerequisites
- Python 3.8+
- Java 11+
- MySQL 8.0+
- Gradle (for JavaFX)

### 1. Backend Setup

```bash
# Install Python dependencies
pip install -r requirements.txt

# Set up environment variables
cp env_template.txt .env
# Edit .env with your database credentials and Gemini API key

# Set up MySQL database
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql

# Train ML models
python models/train_models.py

# Start Flask backend
python backend/app.py
```

### 2. Frontend Setup

```bash
cd frontend
./gradlew build
./gradlew run
```

## 📋 Features

- **Crop Risk Prediction**: Predict potential risks using environmental data
- **Yield Prediction**: Estimate crop yields based on historical data
- **Insurance Claim Prediction**: Predict claim acceptance probability
- **AI Chatbot**: Gemini-powered agricultural assistant
- **Modern UI**: Clean JavaFX interface with responsive design

## 🔧 API Endpoints

- `POST /predict_risk` - Crop risk prediction
- `POST /predict_yield` - Yield prediction
- `POST /predict_claim` - Insurance claim prediction
- `POST /chat` - Chatbot interaction

## 🧪 Testing

```bash
pytest tests/
```

## 📝 License

MIT License
