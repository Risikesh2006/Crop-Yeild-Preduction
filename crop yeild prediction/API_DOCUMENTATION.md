# Crop Prediction API Documentation

## Overview

The Crop Prediction API provides endpoints for crop risk assessment, yield prediction, insurance claim prediction, and AI-powered agricultural assistance.

**Base URL:** `http://localhost:5000`

## Authentication

Currently, no authentication is required. All endpoints are publicly accessible.

## Endpoints

### Health Check

#### GET /health

Check the API health status.

**Response:**
```json
{
  "status": "healthy",
  "timestamp": "2024-01-15T10:30:00.000Z",
  "message": "Crop Prediction API is running"
}
```

---

### Crop Risk Prediction

#### POST /predict_risk

Predict crop risk level based on environmental and soil parameters.

**Request Body:**
```json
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
```

**Parameters:**
- `crop_name` (string, required): Crop type (Wheat, Corn, Soybean, Rice, Potato, Tomato, Cotton, Sugar_Cane, Barley, Oats)
- `soil_type` (string, required): Soil type (Loamy, Clay, Sandy)
- `rainfall` (number, required): Rainfall in mm
- `temperature` (number, required): Temperature in Celsius
- `humidity` (number, required): Humidity percentage
- `ph_level` (number, required): Soil pH level
- `pest_pressure` (number, optional): Pest pressure (0-1)
- `disease_risk` (number, optional): Disease risk (0-1)
- `drought_risk` (number, optional): Drought risk (0-1)
- `flood_risk` (number, optional): Flood risk (0-1)
- `user_id` (integer, optional): User ID for logging

**Response:**
```json
{
  "success": true,
  "prediction": {
    "risk_level": "Low",
    "confidence": 0.85,
    "probabilities": {
      "Low": 0.85,
      "Medium": 0.10,
      "High": 0.04,
      "Critical": 0.01
    }
  },
  "timestamp": "2024-01-15T10:30:00.000Z"
}
```

---

### Yield Prediction

#### POST /predict_yield

Predict crop yield based on environmental and soil parameters.

**Request Body:**
```json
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
```

**Parameters:**
- `crop_name` (string, required): Crop type
- `soil_type` (string, required): Soil type
- `rainfall` (number, required): Rainfall in mm
- `temperature` (number, required): Temperature in Celsius
- `humidity` (number, required): Humidity percentage
- `ph_level` (number, required): Soil pH level
- `nitrogen_level` (number, required): Nitrogen level in ppm
- `phosphorus_level` (number, required): Phosphorus level in ppm
- `potassium_level` (number, required): Potassium level in ppm
- `season` (string, optional): Season (Spring, Summer, Fall, Winter)
- `year` (integer, optional): Year
- `user_id` (integer, optional): User ID for logging

**Response:**
```json
{
  "success": true,
  "prediction": {
    "predicted_yield": 3.2,
    "yield_range": [2.6, 3.8],
    "confidence": 0.78
  },
  "timestamp": "2024-01-15T10:30:00.000Z"
}
```

---

### Insurance Claim Prediction

#### POST /predict_claim

Predict insurance claim approval probability.

**Request Body:**
```json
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
```

**Parameters:**
- `crop_type` (string, required): Crop type
- `crop_loss_percentage` (number, required): Crop loss percentage
- `region` (string, required): Region/State
- `claim_amount` (number, required): Claim amount in USD
- `historical_claims` (integer, optional): Number of historical claims
- `weather_condition` (string, required): Weather condition (Normal, Drought, Flood, Hurricane, Storm)
- `soil_condition` (string, required): Soil condition (Good, Fair, Poor)
- `user_id` (integer, optional): User ID for logging

**Response:**
```json
{
  "success": true,
  "prediction": {
    "prediction": "Likely_Approved",
    "claim_status": "Approved",
    "probability": 0.82,
    "confidence": 0.85,
    "probabilities": {
      "Approved": 0.82,
      "Pending": 0.15,
      "Rejected": 0.03
    }
  },
  "timestamp": "2024-01-15T10:30:00.000Z"
}
```

---

### AI Chatbot

#### POST /chat

Send a message to the AI agricultural assistant.

**Request Body:**
```json
{
  "message": "What is the best time to plant wheat?",
  "user_id": 1
}
```

**Parameters:**
- `message` (string, required): User message/question
- `user_id` (integer, optional): User ID for logging

**Response:**
```json
{
  "success": true,
  "response": "The best time to plant wheat is typically in the fall (September to November) for winter wheat or early spring (March to April) for spring wheat, depending on your region and climate.",
  "timestamp": "2024-01-15T10:30:00.000Z"
}
```

---

### User Management

#### GET /users

Get all users in the system.

**Response:**
```json
{
  "success": true,
  "users": [
    {
      "id": 1,
      "name": "John Smith",
      "email": "john.smith@email.com",
      "location": "California, USA",
      "crop_type": "Wheat",
      "created_at": "2024-01-15T10:30:00.000Z",
      "updated_at": "2024-01-15T10:30:00.000Z"
    }
  ]
}
```

#### POST /users

Create a new user.

**Request Body:**
```json
{
  "name": "John Smith",
  "email": "john.smith@email.com",
  "location": "California, USA",
  "crop_type": "Wheat"
}
```

**Response:**
```json
{
  "success": true,
  "user_id": 1,
  "message": "User created successfully"
}
```

#### GET /predictions/{user_id}

Get prediction history for a specific user.

**Response:**
```json
{
  "success": true,
  "predictions": [
    {
      "id": 1,
      "user_id": 1,
      "prediction_type": "risk",
      "input_data": {...},
      "prediction_result": {...},
      "confidence_score": 0.85,
      "created_at": "2024-01-15T10:30:00.000Z"
    }
  ]
}
```

#### GET /chat_history/{user_id}

Get chat history for a specific user.

**Response:**
```json
{
  "success": true,
  "chat_history": [
    {
      "id": 1,
      "user_id": 1,
      "message": "What is the best time to plant wheat?",
      "response": "The best time to plant wheat is...",
      "timestamp": "2024-01-15T10:30:00.000Z"
    }
  ]
}
```

## Error Responses

### 400 Bad Request
```json
{
  "error": "Missing required field: crop_name"
}
```

### 404 Not Found
```json
{
  "error": "Endpoint not found"
}
```

### 500 Internal Server Error
```json
{
  "success": false,
  "error": "Error in risk prediction: Model not found"
}
```

## Rate Limiting

Currently, no rate limiting is implemented. In production, consider implementing rate limiting to prevent abuse.

## CORS

CORS is enabled for all origins. In production, restrict CORS to specific domains.

## Example Usage

### Using curl

```bash
# Health check
curl -X GET http://localhost:5000/health

# Risk prediction
curl -X POST http://localhost:5000/predict_risk \
  -H "Content-Type: application/json" \
  -d '{
    "crop_name": "Wheat",
    "soil_type": "Loamy",
    "rainfall": 450.5,
    "temperature": 22.3,
    "humidity": 65.2,
    "ph_level": 6.8,
    "user_id": 1
  }'

# Chat
curl -X POST http://localhost:5000/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "What is the best time to plant wheat?",
    "user_id": 1
  }'
```

### Using Python requests

```python
import requests

# Risk prediction
response = requests.post('http://localhost:5000/predict_risk', json={
    'crop_name': 'Wheat',
    'soil_type': 'Loamy',
    'rainfall': 450.5,
    'temperature': 22.3,
    'humidity': 65.2,
    'ph_level': 6.8,
    'user_id': 1
})

result = response.json()
print(result['prediction']['risk_level'])
```

### Using JavaScript fetch

```javascript
// Risk prediction
const response = await fetch('http://localhost:5000/predict_risk', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    crop_name: 'Wheat',
    soil_type: 'Loamy',
    rainfall: 450.5,
    temperature: 22.3,
    humidity: 65.2,
    ph_level: 6.8,
    user_id: 1
  })
});

const result = await response.json();
console.log(result.prediction.risk_level);
```

## Data Models

### Crop Types
- Wheat
- Corn
- Soybean
- Rice
- Potato
- Tomato
- Cotton
- Sugar_Cane
- Barley
- Oats

### Soil Types
- Loamy
- Clay
- Sandy

### Risk Levels
- Low
- Medium
- High
- Critical

### Seasons
- Spring
- Summer
- Fall
- Winter

### Weather Conditions
- Normal
- Drought
- Flood
- Hurricane
- Storm

### Soil Conditions
- Good
- Fair
- Poor

### Claim Status
- Pending
- Approved
- Rejected

## Support

For API support and questions, please refer to the main documentation or contact the development team.
