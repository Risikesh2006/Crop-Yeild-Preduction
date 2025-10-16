@echo off
echo ========================================
echo Crop Prediction Full Application
echo ========================================

REM Set JavaFX module path
set JAVAFX_PATH=C:\javafx-sdk-25\lib

REM Check if JavaFX exists
if not exist "%JAVAFX_PATH%" (
    echo ERROR: JavaFX not found at %JAVAFX_PATH%
    echo Please check your JavaFX installation path.
    pause
    exit /b 1
)

echo JavaFX found at: %JAVAFX_PATH%

REM Start backend in background
echo Starting backend server (production)...
start "Backend Server" cmd /k "python backend\app_fixed.py"

REM Wait for backend to start
echo Waiting for backend to start...
timeout /t 3 /nobreak >nul

REM Create output directory
if not exist "frontend\out" mkdir "frontend\out"

REM Compile full JavaFX application
echo Compiling full JavaFX application...
javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.web -d "frontend\out" ^
    "frontend\src\main\java\com\cropprediction\FullMainApp.java" ^
    "frontend\src\main\java\com\cropprediction\utils\SimpleAPIUtils.java" ^
    "frontend\src\main\java\com\cropprediction\utils\JsonParser.java" ^
    "frontend\src\main\java\com\cropprediction\views\WorkingRiskPredictionView.java" ^
    "frontend\src\main\java\com\cropprediction\views\WorkingYieldPredictionView.java" ^
    "frontend\src\main\java\com\cropprediction\views\WorkingChatView.java" ^
    "frontend\src\main\java\com\cropprediction\views\WorkingInsuranceView.java"

if %errorlevel% neq 0 (
    echo Compilation failed. Please check Java and JavaFX installation.
    echo Backend is still running. You can test it with: python test_api_simple.py
    pause
    exit /b 1
)

echo Compilation successful!

REM Copy resources
echo Copying resources...
if not exist "frontend\out\css" mkdir "frontend\out\css"
copy "frontend\src\main\resources\css\*.css" "frontend\out\css\" 2>nul

REM Start the full JavaFX application
echo Starting full JavaFX application...
echo.
echo ========================================
echo Application is starting...
echo Backend: http://127.0.0.1:5000
echo Frontend: Full JavaFX Desktop Application
echo ========================================
echo.

java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.web -cp "frontend\out" com.cropprediction.FullMainApp

echo.
echo Application closed. Backend may still be running.
echo To stop backend, close the "Backend Server" window.
pause
