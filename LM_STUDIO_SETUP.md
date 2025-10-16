# LM Studio Setup Guide

This guide explains how to set up LM Studio for local LLM inference in the Crop Yield Prediction application.

## What is LM Studio?

LM Studio is a desktop application that allows you to run large language models locally on your machine. It provides a local API server that mimics OpenAI's API format, making it easy to integrate with existing applications.

## Installation Steps

### 1. Download and Install LM Studio

1. Visit [LM Studio's official website](https://lmstudio.ai/)
2. Download the appropriate version for your operating system
3. Install the application following the installation wizard

### 2. Download a Model

1. Open LM Studio
2. Go to the "Discover" tab
3. Search for a suitable model (recommended models for agricultural assistance):
   - **Llama 2 7B Chat** - Good balance of performance and resource usage
   - **Code Llama 7B** - Good for technical questions
   - **Mistral 7B Instruct** - Excellent for instruction following
4. Click "Download" on your chosen model
5. Wait for the download to complete

### 3. Start the Local Server

1. In LM Studio, go to the "Local Server" tab
2. Select your downloaded model from the dropdown
3. Click "Start Server"
4. The server will start on `http://localhost:1234` by default
5. Keep LM Studio running while using the application

### 4. Configure the Application

The application is already configured to use LM Studio. Make sure your `.env` file contains:

```env
LM_STUDIO_API_URL=http://localhost:1234/v1/chat/completions
```

## Model Recommendations

### For Agricultural Assistance:

1. **Llama 2 7B Chat** (Recommended)

   - Good general knowledge about agriculture
   - Reasonable resource requirements
   - Good instruction following

2. **Mistral 7B Instruct**

   - Excellent at following instructions
   - Good for structured responses
   - Slightly more resource intensive

3. **Code Llama 7B**
   - Good for technical agricultural questions
   - Can handle calculations and data analysis
   - Useful for precision agriculture topics

### Hardware Requirements:

- **Minimum**: 8GB RAM, 4GB VRAM (if using GPU)
- **Recommended**: 16GB RAM, 8GB VRAM (if using GPU)
- **Optimal**: 32GB RAM, 12GB+ VRAM (if using GPU)

## Troubleshooting

### Common Issues:

1. **Server not starting**

   - Check if port 1234 is available
   - Try restarting LM Studio
   - Check if another application is using the port

2. **Model not loading**

   - Ensure you have enough RAM/VRAM
   - Try a smaller model
   - Check LM Studio's logs for errors

3. **Slow responses**

   - Use a smaller model
   - Enable GPU acceleration if available
   - Close other resource-intensive applications

4. **Application can't connect**
   - Verify LM Studio server is running
   - Check the API URL in your `.env` file
   - Test the connection: `curl http://localhost:1234/v1/models`

### Testing the Connection:

You can test if LM Studio is working correctly by running:

```bash
curl -X POST http://localhost:1234/v1/chat/completions \
  -H "Content-Type: application/json" \
  -d '{
    "model": "local-model",
    "messages": [
      {"role": "user", "content": "Hello, how are you?"}
    ]
  }'
```

## Benefits of Using LM Studio

1. **Privacy**: All data stays on your local machine
2. **Cost**: No API fees or usage limits
3. **Reliability**: No internet dependency for AI features
4. **Customization**: Choose the model that best fits your needs
5. **Offline**: Works without internet connection

## Migration from Gemini

The application has been updated to use LM Studio instead of Google's Gemini API. The main changes include:

- Removed dependency on `google-generativeai`
- Added HTTP requests to LM Studio's local API
- Updated environment configuration
- Modified chat functionality to use OpenAI-compatible API format

All existing functionality remains the same, but now uses your local LLM instead of cloud-based services.
