#!/bin/bash
# ============================================
# Inventra Auth - Quick Start Script
# ============================================

echo ""
echo "========================================"
echo "  INVENTRA - Inventory Management System"
echo "========================================"
echo ""

# Check if MySQL is running
echo "[1/3] Checking MySQL connection..."
mysql -u root -pRoot@123 -e "SELECT 1;" &>/dev/null
if [ $? -ne 0 ]; then
    echo "[ERROR] MySQL is not running or credentials are incorrect!"
    echo "Please start MySQL server and ensure:"
    echo "  - Host: localhost"
    echo "  - Port: 3306"
    echo "  - Username: root"
    echo "  - Password: Root@123"
    echo "  - Database: inventra"
    echo ""
    exit 1
fi
echo "[OK] MySQL connection successful!"

# Create database if not exists
echo ""
echo "[2/3] Setting up database..."
mysql -u root -pRoot@123 -e "CREATE DATABASE IF NOT EXISTS inventra;" &>/dev/null
echo "[OK] Database ready!"

# Start the application
echo ""
echo "[3/3] Starting Inventra application..."
echo ""
echo "========================================"
echo "Starting Spring Boot Application..."
echo "========================================"
echo ""

cd inventra-auth
./mvnw spring-boot:run
