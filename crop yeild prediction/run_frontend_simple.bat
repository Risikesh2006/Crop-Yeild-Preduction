@echo off
echo ========================================
echo Crop Prediction JavaFX Application
echo ========================================

REM Set JavaFX module path (you may need to download JavaFX separately)
set JAVAFX_PATH=C:\javafx\lib

REM Create output directory
if not exist "frontend\out" mkdir "frontend\out"

REM Compile Java files
echo Compiling Java files...
javac -d "frontend\out" -cp "frontend\src\main\java" "frontend\src\main\java\com\cropprediction\*.java" "frontend\src\main\java\com\cropprediction\controllers\*.java" "frontend\src\main\java\com\cropprediction\utils\*.java" "frontend\src\main\java\com\cropprediction\views\*.java"

if %errorlevel% neq 0 (
    echo Compilation failed. Trying with basic compilation...
    javac -d "frontend\out" "frontend\src\main\java\com\cropprediction\MainApp.java"
    if %errorlevel% neq 0 (
        echo Java compilation failed. Please check Java installation.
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

REM Try to run the application
echo Starting JavaFX application...
echo Note: If JavaFX is not installed, the application may not start properly.
echo You can download JavaFX from: https://openjfx.io/

java -cp "frontend\out" com.cropprediction.MainApp

pause
