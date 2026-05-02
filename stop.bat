@echo off
REM ========================================
REM Stop script for demo1 project
REM Stops Spring Boot backend + Vue frontend
REM ========================================

echo.
echo ========================================
echo   Stopping demo1 project
echo ========================================
echo.

REM Find and stop process on port 8082 (Spring Boot)
echo [1/2] Stopping backend (port 8082)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8082 ^| findstr LISTENING') do (
    echo Killing backend process PID: %%a
    taskkill /F /PID %%a >nul 2>&1
)

REM Find and stop process on port 3000 (Vite/Node)
echo [2/2] Stopping frontend (port 3000)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :3000 ^| findstr LISTENING') do (
    echo Killing frontend process PID: %%a
    taskkill /F /PID %%a >nul 2>&1
)

REM Cleanup residual Java processes
echo Cleaning up residual Java processes...
taskkill /F /FI "WINDOWTITLE eq Demo1-Backend*" >nul 2>&1

REM Cleanup residual Node processes
echo Cleaning up residual Node processes...
taskkill /F /FI "WINDOWTITLE eq Demo1-Frontend*" >nul 2>&1

echo.
echo ========================================
echo Project stopped
echo ========================================
echo.
