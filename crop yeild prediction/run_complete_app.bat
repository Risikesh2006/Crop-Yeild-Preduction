@echo off
echo ========================================
echo Crop Prediction Application Launcher
echo ========================================

REM Check if JavaFX exists
set JAVAFX_PATH=C:\javafx-sdk-25\lib
if not exist "%JAVAFX_PATH%" (
    echo ERROR: JavaFX not found at %JAVAFX_PATH%
    echo Please install JavaFX or update the path in this script.
    pause
    exit /b 1
)

echo JavaFX found at: %JAVAFX_PATH%

REM Start backend in background
echo Starting backend server...
start "Backend Server" cmd /k "python test_backend_simple.py"

REM Wait for backend to start
echo Waiting for backend to start...
timeout /t 5 /nobreak >nul

REM Test if backend is running
echo Testing backend connection...
python -c "import requests; requests.get('http://127.0.0.1:5000/health')" 2>nul
if %errorlevel% neq 0 (
    echo WARNING: Backend may not be ready yet. Continuing anyway...
) else (
    echo Backend is running successfully!
)

REM Create output directory for frontend
if not exist "frontend\out" mkdir "frontend\out"

REM Compile JavaFX application
echo Compiling JavaFX application...
javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.web -d "frontend\out" -cp "frontend\src\main\java" "frontend\src\main\java\com\cropprediction\*.java" "frontend\src\main\java\com\cropprediction\controllers\*.java" "frontend\src\main\java\com\cropprediction\utils\*.java" "frontend\src\main\java\com\cropprediction\views\*.java"

if %errorlevel% neq 0 (
    echo Compilation failed. Trying with basic compilation...
    javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml -d "frontend\out" "frontend\src\main\java\com\cropprediction\MainApp.java"
    if %errorlevel% neq 0 (
        echo Java compilation failed. Please check Java and JavaFX installation.
        echo Backend is still running. You can test it with: python test_api_simple.py
        pause
        exit /b 1
    )
)

echo Compilation successful!

REM Copy resources
echo Copying resources...
if not exist "frontend\out\fxml" mkdir "frontend\out\fxml"
if not exist "frontend\out\css" mkdir "frontend\out\css"
copy "frontend\src\main\resources\fxml\*.fxml" "frontend\out\fxml\" 2>nul
copy "frontend\src\main\resources\css\*.css" "frontend\out\css\" 2>nul

REM Start JavaFX application
echo Starting JavaFX application...
echo.
echo ========================================
echo Application is starting...
echo Backend: http://127.0.0.1:5000
echo Frontend: JavaFX Desktop Application
echo ========================================
echo.

java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.web -cp "frontend\out" com.cropprediction.MainApp

echo.
echo Application closed. Backend may still be running.
echo To stop backend, close the "Backend Server" window.
pause
