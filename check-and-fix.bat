@echo off
echo ========================================
echo Blood Bank Project - Error Fix Script
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Maven is not installed or not in PATH!
    echo.
    echo Please install Maven:
    echo 1. Download from: https://maven.apache.org/download.cgi
    echo 2. Extract to C:\Program Files\Apache\maven
    echo 3. Add to PATH: C:\Program Files\Apache\maven\bin
    echo.
    echo Or use Chocolatey: choco install maven
    echo.
    pause
    exit /b 1
)

echo [OK] Maven is installed
echo.

echo Compiling Backend...
cd backend
call mvn clean compile
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Backend compilation failed!
    cd ..
    pause
    exit /b 1
)
echo [OK] Backend compiled successfully
cd ..
echo.

echo Compiling Frontend...
cd frontend
call mvn clean compile
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Frontend compilation failed!
    cd ..
    pause
    exit /b 1
)
echo [OK] Frontend compiled successfully
cd ..
echo.

echo ========================================
echo SUCCESS! All projects compiled.
echo ========================================
echo.
echo The IDE errors should now be resolved.
echo Please restart your IDE if errors persist.
echo.
pause
