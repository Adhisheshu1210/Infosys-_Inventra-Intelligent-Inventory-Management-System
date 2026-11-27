#!/bin/bash
# ============================================
# CLEAN RESTART SCRIPT FOR INVENTRA
# ============================================

echo ""
echo "============================================"
echo "   INVENTRA - CLEAN RESTART PROCEDURE"
echo "============================================"
echo ""

# Step 1: Stop any running instances
echo "[1/5] Stopping any running application..."
pkill -f "spring-boot:run" 2>/dev/null || true
pkill -f "inventra-auth" 2>/dev/null || true
sleep 2
echo "[OK] Stopped running instances"

# Step 2: Clean Maven build
echo ""
echo "[2/5] Cleaning previous build..."
cd inventra-auth
./mvnw clean
if [ $? -ne 0 ]; then
    echo "[ERROR] Maven clean failed!"
    exit 1
fi
echo "[OK] Build cleaned"

# Step 3: Reset Database (Optional - uncomment to reset)
# echo ""
# echo "[3/5] Resetting database..."
# mysql -u root -pRoot@123 -e "DROP DATABASE IF EXISTS inventra; CREATE DATABASE inventra;" 2>/dev/null
# echo "[OK] Database reset"

echo ""
echo "[3/5] Database check..."
mysql -u root -pRoot@123 -e "CREATE DATABASE IF NOT EXISTS inventra;" 2>/dev/null
if [ $? -ne 0 ]; then
    echo "[ERROR] MySQL not accessible! Please check MySQL service."
    echo ""
    echo "Troubleshooting:"
    echo "1. Ensure MySQL is running"
    echo "2. Verify credentials: root/Root@123"
    echo "3. Check port 3306 is available"
    exit 1
fi
echo "[OK] Database ready"

# Step 4: Compile application
echo ""
echo "[4/5] Compiling application..."
./mvnw compile -q
if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed!"
    exit 1
fi
echo "[OK] Compilation successful"

# Step 5: Start application
echo ""
echo "[5/5] Starting Inventra application..."
echo ""
echo "============================================"
echo "  APPLICATION STARTING..."
echo "  "
echo "  Access: http://localhost:8080"
echo "  Test:   http://localhost:8080/test-stock"
echo "  "
echo "  Default Users:"
echo "  - admin / Admin@123"
echo "  - manager / Manager@123"
echo "  - staff / Staff@123"
echo "============================================"
echo ""

./mvnw spring-boot:run
