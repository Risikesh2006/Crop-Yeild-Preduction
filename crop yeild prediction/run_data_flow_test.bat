@echo off
echo ========================================
echo Crop Prediction - Data Flow Test Application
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
echo Starting backend server...
start "Backend Server" cmd /k "python test_backend_simple.py"

REM Wait for backend to start
echo Waiting for backend to start...
timeout /t 3 /nobreak >nul

REM Create output directory
if not exist "frontend\out" mkdir "frontend\out"

REM Compile data flow test application
echo Compiling data flow test application...
javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.web -d "frontend\out" ^
    "frontend\src\main\java\com\cropprediction\DataFlowTestApp.java" ^
    "frontend\src\main\java\com\cropprediction\utils\EnhancedAPIUtils.java" ^
    "frontend\src\main\java\com\cropprediction\views\EnhancedRiskPredictionView.java"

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

REM Start the data flow test application
echo Starting data flow test application...
echo.
echo ========================================
echo Data Flow Test Application Starting...
echo Backend: http://127.0.0.1:5000
echo Frontend: Data Flow Test Application
echo ========================================
echo.
echo This application will demonstrate:
echo - Complete frontend-backend data flow
echo - Real-time API communication
echo - Dynamic result display
echo - Error handling and validation
echo - Interactive testing interface
echo.

java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.web -cp "frontend\out" com.cropprediction.DataFlowTestApp

echo.
echo Data flow test completed. Backend may still be running.
echo To stop backend, close the "Backend Server" window.
pause
