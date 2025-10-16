@echo off
echo ========================================
echo Testing JavaFX Compilation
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

REM Check Java version
echo Checking Java version...
java -version
echo.

REM Create output directory
if not exist "frontend\out" mkdir "frontend\out"

REM Test compilation with just MainApp
echo Testing compilation of MainApp...
javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml -d "frontend\out" "frontend\src\main\java\com\cropprediction\MainApp.java"

if %errorlevel% neq 0 (
    echo ERROR: MainApp compilation failed
    echo Please check:
    echo 1. Java is installed and in PATH
    echo 2. JavaFX is installed at the correct path
    echo 3. JavaFX version is compatible with your Java version
    pause
    exit /b 1
)

echo SUCCESS: MainApp compiled successfully!

REM Try to compile other classes
echo Testing compilation of other classes...
javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.web -d "frontend\out" -cp "frontend\out" "frontend\src\main\java\com\cropprediction\controllers\*.java" "frontend\src\main\java\com\cropprediction\utils\*.java" "frontend\src\main\java\com\cropprediction\views\*.java"

if %errorlevel% neq 0 (
    echo WARNING: Some classes failed to compile, but MainApp works
    echo This might be due to missing dependencies
) else (
    echo SUCCESS: All classes compiled successfully!
)

REM Copy resources
echo Copying resources...
if not exist "frontend\out\fxml" mkdir "frontend\out\fxml"
if not exist "frontend\out\css" mkdir "frontend\out\css"
copy "frontend\src\main\resources\fxml\*.fxml" "frontend\out\fxml\" 2>nul
copy "frontend\src\main\resources\css\*.css" "frontend\out\css\" 2>nul

echo.
echo ========================================
echo Compilation test completed!
echo You can now run: run_frontend_with_javafx.bat
echo ========================================
pause
