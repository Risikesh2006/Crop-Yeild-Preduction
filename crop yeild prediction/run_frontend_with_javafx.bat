@echo off
echo ========================================
echo Crop Prediction JavaFX Application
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

REM Create output directory
if not exist "frontend\out" mkdir "frontend\out"

REM Compile Java files with JavaFX modules
echo Compiling Java files with JavaFX...
javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.web -d "frontend\out" -cp "frontend\src\main\java" "frontend\src\main\java\com\cropprediction\*.java" "frontend\src\main\java\com\cropprediction\controllers\*.java" "frontend\src\main\java\com\cropprediction\utils\*.java" "frontend\src\main\java\com\cropprediction\views\*.java"

if %errorlevel% neq 0 (
    echo Compilation failed. Trying with basic compilation...
    javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml -d "frontend\out" "frontend\src\main\java\com\cropprediction\MainApp.java"
    if %errorlevel% neq 0 (
        echo Java compilation failed. Please check Java and JavaFX installation.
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

REM Run the JavaFX application
echo Starting JavaFX application...
echo Make sure the backend is running on http://127.0.0.1:5000
echo.

java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.web -cp "frontend\out" com.cropprediction.MainApp

pause
