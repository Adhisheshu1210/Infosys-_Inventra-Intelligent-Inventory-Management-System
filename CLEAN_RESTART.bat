@echo off
REM ============================================
REM CLEAN RESTART SCRIPT FOR INVENTRA
REM ============================================

echo.
echo ============================================
echo    INVENTRA - CLEAN RESTART PROCEDURE
echo ============================================
echo.

REM Step 1: Stop any running instances
echo [1/5] Stopping any running application...
taskkill /F /IM java.exe /FI "WINDOWTITLE eq inventra*" 2>nul
timeout /t 2 /nobreak >nul
echo [OK] Stopped running instances

REM Step 2: Clean Maven build
echo.
echo [2/5] Cleaning previous build...
cd inventra-auth
call mvnw.cmd clean
if %errorlevel% neq 0 (
    echo [ERROR] Maven clean failed!
    pause
    exit /b 1
)
echo [OK] Build cleaned

REM Step 3: Reset Database (Optional - uncomment to reset)
REM echo.
REM echo [3/5] Resetting database...
REM mysql -u root -pRoot@123 -e "DROP DATABASE IF EXISTS inventra; CREATE DATABASE inventra;" 2>nul
REM echo [OK] Database reset

echo.
echo [3/5] Database check...
mysql -u root -pRoot@123 -e "CREATE DATABASE IF NOT EXISTS inventra;" 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] MySQL not accessible! Please check MySQL service.
    echo.
    echo Troubleshooting:
    echo 1. Ensure MySQL is running
    echo 2. Verify credentials: root/Root@123
    echo 3. Check port 3306 is available
    pause
    exit /b 1
)
echo [OK] Database ready

REM Step 4: Compile application
echo.
echo [4/5] Compiling application...
call mvnw.cmd compile -q
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)
echo [OK] Compilation successful

REM Step 5: Start application
echo.
echo [5/5] Starting Inventra application...
echo.
echo ============================================
echo   APPLICATION STARTING...
echo   
echo   Access: http://localhost:8080
echo   Test:   http://localhost:8080/test-stock
echo   
echo   Default Users:
echo   - admin / Admin@123
echo   - manager / Manager@123
echo   - staff / Staff@123
echo ============================================
echo.

call mvnw.cmd spring-boot:run

pause
