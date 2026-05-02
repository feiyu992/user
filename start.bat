@echo off
REM ========================================
REM Start script for demo1 project
REM Starts Spring Boot backend + Vue frontend
REM ========================================

echo.
echo ========================================
echo   Starting demo1 project
echo ========================================
echo.

REM Start backend (Spring Boot)
echo [1/2] Starting backend (port 8080)...
start "Demo1-Backend" cmd /k "cd /d E:\workspace\Qoder\demo1 && mvn spring-boot:run"

REM Wait for backend to start
echo Waiting for backend...
timeout /t 10 /nobreak > nul

REM Start frontend (Vue + Vite)
echo [2/2] Starting frontend (port 3000)...
start "Demo1-Frontend" cmd /k "cd /d E:\workspace\Qoder\demo1\frontend && npm run dev"

echo.
echo ========================================
echo Startup complete!
echo   Backend: http://localhost:8080
echo   Frontend: http://localhost:3000
echo ========================================
echo.
echo Press any key to exit...
pause > nul
