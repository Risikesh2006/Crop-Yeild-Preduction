#!/bin/bash

echo "🌾 Crop Risk & Yield Prediction Frontend"
echo "================================================"

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed or not in PATH"
    echo "Please install Java 11 or higher"
    exit 1
fi

echo "✅ Java is available"

# Check if Gradle wrapper exists
if [ ! -f "frontend/gradlew" ]; then
    echo "❌ Gradle wrapper not found"
    echo "Please ensure you're in the correct directory"
    exit 1
fi

echo "✅ Gradle wrapper found"

# Navigate to frontend directory
cd frontend

# Make gradlew executable
chmod +x gradlew

# Build the application
echo ""
echo "🔨 Building JavaFX application..."
./gradlew build
if [ $? -ne 0 ]; then
    echo "❌ Build failed"
    exit 1
fi

echo "✅ Build successful"

# Run the application
echo ""
echo "🚀 Starting JavaFX application..."
./gradlew run
