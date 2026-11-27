@echo off
REM ============================================
REM Inventra Auth - Quick Start Script
REM ============================================

echo.
echo ========================================
echo   INVENTRA - Inventory Management System
echo ========================================
echo.

REM Check if MySQL is running
echo [1/3] Checking MySQL connection...
mysql -u root -pRoot@123 -e "SELECT 1;" >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] MySQL is not running or credentials are incorrect!
    echo Please start MySQL server and ensure:
    echo   - Host: localhost
    echo   - Port: 3306
    echo   - Username: root
    echo   - Password: Root@123
    echo   - Database: inventra
    echo.
    pause
    exit /b 1
)
echo [OK] MySQL connection successful!

REM Create database if not exists
echo.
echo [2/3] Setting up database...
mysql -u root -pRoot@123 -e "CREATE DATABASE IF NOT EXISTS inventra;" >nul 2>&1
echo [OK] Database ready!

REM Start the application
echo.
echo [3/3] Starting Inventra application...
echo.
echo ========================================
echo Starting Spring Boot Application...
echo ========================================
echo.

cd inventra-auth
call mvnw.cmd spring-boot:run

pause
