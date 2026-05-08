@echo off
echo ========================================
echo Resetting Database and Restarting
echo ========================================
echo.

echo Stopping any running processes...
taskkill /F /IM java.exe 2>nul
timeout /t 2 >nul

echo Deleting old database...
cd backend
if exist bloodbank.db (
    del bloodbank.db
    echo Database deleted.
) else (
    echo No database found.
)
cd ..

echo.
echo Starting backend...
start "Blood Bank Backend" cmd /k "cd backend && mvn spring-boot:run"

echo.
echo Waiting for backend to start (15 seconds)...
timeout /t 15 >nul

echo.
echo Starting frontend...
start "Blood Bank Frontend" cmd /k "cd frontend && mvn exec:java"

echo.
echo ========================================
echo Both applications are starting!
echo ========================================
echo.
echo Login credentials:
echo Username: admin
echo Password: admin
echo.
echo Backend: http://localhost:8080
echo.
pause
