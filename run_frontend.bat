@echo off
echo 🌾 Crop Risk & Yield Prediction Frontend
echo ================================================

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java is not installed or not in PATH
    echo Please install Java 11 or higher
    pause
    exit /b 1
)

echo ✅ Java is available

REM Check if Gradle wrapper exists
if not exist "frontend\gradlew.bat" (
    echo ❌ Gradle wrapper not found
    echo Please ensure you're in the correct directory
    pause
    exit /b 1
)

echo ✅ Gradle wrapper found

REM Navigate to frontend directory
cd frontend

REM Build the application
echo.
echo 🔨 Building JavaFX application...
call gradlew.bat build
if %errorlevel% neq 0 (
    echo ❌ Build failed
    pause
    exit /b 1
)

echo ✅ Build successful

REM Run the application
echo.
echo 🚀 Starting JavaFX application...
call gradlew.bat run

pause
