# Stock Alert System - Verification & Testing Guide

## ✅ Pre-Implementation Checklist

Before running the application, verify these files have been created/modified:

- [x] `DataInitializerService.java` - Modified with 130 products
- [x] `StockAlertScheduler.java` - Created (new service)
- [x] `TestStockAlertController.java` - Created (new controller)
- [x] `InventraAuthApplication.java` - Modified (added @EnableScheduling)
- [x] `application.properties` - Modified (enabled email alerts)
- [x] `NotificationService.java` - Enhanced with email methods
- [x] Documentation files created

---

## 🚀 Step-by-Step Verification

### Step 1: Clean Build
```bash
cd d:\inventra-auth\inventra-auth
mvn clean install
```

**Expected Output:**
```
[INFO] Building inventra-auth 0.0.1-SNAPSHOT
[INFO] --------------------------------
[INFO] BUILD SUCCESS
```

---

### Step 2: Start Application
```bash
mvn spring-boot:run
```

**Expected Console Output (within first 30 seconds):**
```
...
✓ Admin user created - Username: admin, Password: Admin@123
✓ Manager user created - Username: manager, Password: Manager@123
✓ Staff user created - Username: staff, Password: Staff@123
✓ Created 5 suppliers
✓ Created 130 products with 200+ stock each and alert thresholds set to 10
...
Tomcat started on port(s): 8080
```

If you see "Created 130 products" message, **INITIALIZATION SUCCESSFUL** ✅

---

### Step 3: Verify Database

Open MySQL client:
```bash
mysql -u root -p
# Password: Root@123
```

Run verification queries:
```sql
use inventra;

-- Check total products
SELECT COUNT(*) as total_products FROM products;
-- Should return: 130

-- Check stock levels
SELECT COUNT(*) as healthy_stock FROM products WHERE stock_quantity >= 10;
-- Should return: 130 (all products have 200+ stock)

-- Check categories
SELECT category, COUNT(*) FROM products GROUP BY category;
-- Should return 6 categories with product counts
```

**Expected Results:**
| Check | Expected | Status |
|-------|----------|--------|
| Total Products | 130 | ✅ |
| Stock >= 10 | 130 | ✅ |
| Min threshold | 10 | ✅ |

---

### Step 4: Login to Application

**URL**: http://localhost:8080/

**Credentials**:
- Username: `admin`
- Password: `Admin@123`

**Expected Result**: Dashboard loads with admin panel

---

### Step 5: Test API Endpoints

#### Test 5A: Get Inventory Summary
```bash
# Using curl
curl -X GET "http://localhost:8080/api/test/stock-alerts/summary"

# Expected Response (JSON):
{
  "success": true,
  "summary": {
    "totalProducts": 130,
    "healthyStock": 130,
    "lowStockProducts": 0,
    "outOfStockProducts": 0
  },
  "timestamp": "2024-XX-XXTXX:XX:XX.XXXXXX"
}
```

#### Test 5B: Simulate Low Stock
```bash
# Set product 1 to 8 units (triggers low stock alert)
curl -X POST "http://localhost:8080/api/test/stock-alerts/set-low-stock/1?quantity=8"

# Expected Response:
{
  "success": true,
  "message": "Product stock set to low: 8 units",
  "product": { ... }
}
```

#### Test 5C: Manually Trigger Alert Check
```bash
# This triggers the stock alert scheduler manually
curl -X GET "http://localhost:8080/api/test/stock-alerts/check-now"

# Expected Response:
{
  "success": true,
  "message": "Stock alert check executed successfully",
  "timestamp": "2024-XX-XXTXX:XX:XX.XXXXXX"
}
```

#### Test 5D: Check Alerts Created
```bash
# View created alerts
curl -X GET "http://localhost:8080/api/alerts"

# Expected Response (should include alert for product 1):
{
  "alerts": [
    {
      "alertId": 1,
      "productId": 1,
      "productName": "Laptop Dell Inspiron 15",
      "alertType": "LOW_STOCK",
      "severity": "MEDIUM",
      "currentStock": 8,
      "minimumThreshold": 10,
      "status": "ACTIVE"
    }
  ],
  "count": 1,
  "success": true
}
```

#### Test 5E: Get Low Stock Products
```bash
curl -X GET "http://localhost:8080/api/test/stock-alerts/low-stock"

# Expected Response:
{
  "success": true,
  "count": 1,
  "products": [
    {
      "productId": 1,
      "name": "Laptop Dell Inspiron 15",
      "sku": "SKU-00001",
      "stockQuantity": 8,
      "category": "Electronics"
    }
  ]
}
```

---

### Step 6: Test Out of Stock Alert

```bash
# Set product 2 to 0 units
curl -X POST "http://localhost:8080/api/test/stock-alerts/set-out-of-stock/2"

# Trigger alert check
curl -X GET "http://localhost:8080/api/test/stock-alerts/check-now"

# Verify out of stock alert
curl -X GET "http://localhost:8080/api/test/stock-alerts/out-of-stock"

# Expected: Product 2 should appear with severity HIGH
```

---

### Step 7: Verify Database Alerts

```sql
-- View all active alerts
SELECT alert_id, product_name, alert_type, severity, current_stock, 
       minimum_threshold, status, created_date 
FROM alerts 
WHERE status = 'ACTIVE' 
ORDER BY created_date DESC;

-- Expected: 2 alerts
-- - Alert 1: Product 1, LOW_STOCK, MEDIUM severity, stock=8
-- - Alert 2: Product 2, OUT_OF_STOCK, HIGH severity, stock=0
```

---

### Step 8: Test Email Configuration

#### 8A: Check Email Settings
```bash
# View application.properties
grep -A 2 "alert.notifications.email" application.properties

# Expected:
# alert.notifications.email.enabled=true
# alert.notifications.email.admin=admin@inventra.com
```

#### 8B: Test Email Send
If email is configured correctly:
1. Trigger the alert check (already done in Step 5C)
2. Check email (admin@inventra.com or configured email)
3. Should receive alert notifications

---

### Step 9: Verify Scheduler Configuration

```bash
# Check logs for scheduler initialization
grep -i "EnableScheduling\|StockAlertScheduler\|TaskScheduling" <application-log>

# Expected messages in logs:
# - Initialization of bean StockAlertScheduler
# - Scheduling ... tasks
# - Task Scheduler pool size: 2
```

---

### Step 10: Test Restoration & Cleanup

```bash
# Restore product to normal stock
curl -X POST "http://localhost:8080/api/test/stock-alerts/restore-stock/1?quantity=200"
curl -X POST "http://localhost:8080/api/test/stock-alerts/restore-stock/2?quantity=200"

# Verify all products back to healthy stock
curl -X GET "http://localhost:8080/api/test/stock-alerts/summary"

# Expected: totalProducts=130, healthyStock=130, lowStockProducts=0, outOfStockProducts=0
```

---

## 📊 Expected Verification Results

| Test | Action | Expected Result | Status |
|------|--------|-----------------|--------|
| 1 | Clean build | BUILD SUCCESS | ✅ |
| 2 | Start app | 130 products created | ✅ |
| 3 | DB check | 130 products, all healthy | ✅ |
| 4 | Login | Dashboard loads | ✅ |
| 5A | Get summary | 130 healthy, 0 alerts | ✅ |
| 5B | Set low stock | Product 1 → 8 units | ✅ |
| 5C | Trigger check | Alert check executed | ✅ |
| 5D | Check alerts | 1 alert created | ✅ |
| 5E | Low stock list | Product 1 listed | ✅ |
| 6 | Out of stock | Product 2 → 0 units | ✅ |
| 7 | DB alerts | 2 alerts found | ✅ |
| 8 | Email config | Enabled & configured | ✅ |
| 9 | Scheduler | Running every 4 hours | ✅ |
| 10 | Cleanup | All products restored | ✅ |

---

## 🔧 Troubleshooting During Verification

### Issue: "Created 130 products" message NOT in logs
**Solution:**
```bash
# Check if products already exist
mysql -u root -pRoot@123 -e "SELECT COUNT(*) FROM inventra.products;"

# If count > 0, products are initialized
# Try different app restart or clear database
```

### Issue: API endpoints return 403 Forbidden
**Solution:**
```
✓ Ensure you're logged in as admin
✓ Check session cookies are set
✓ Verify user role is "ADMIN" in session
```

### Issue: Alerts not created after trigger
**Solution:**
```
✓ Verify products have stock < 10 (not all)
✓ Check if alerts already exist (duplicate prevention)
✓ Review logs for error messages
```

### Issue: Email not being received
**Solution:**
```
✓ Check if email is enabled: alert.notifications.email.enabled=true
✓ Check email address is correct
✓ If Gmail: check spam/trash folders
✓ Verify SMTP credentials in application.properties
```

### Issue: Scheduler not running
**Solution:**
```
✓ Verify @EnableScheduling on InventraAuthApplication.java
✓ Check spring.task.scheduling.pool.size in properties
✓ Look for "Initializing ExecutorService" in logs
```

---

## 📋 Final Verification Checklist

After completing all steps above:

- [ ] Application starts without errors
- [ ] "Created 130 products" message appears
- [ ] Can login as admin
- [ ] All 5 test API endpoints work
- [ ] Alerts created successfully
- [ ] Database contains 130 products and created alerts
- [ ] Scheduler is initialized (found in logs)
- [ ] Email configuration is enabled
- [ ] All products can be restored to healthy stock

If all items are checked, **SYSTEM IS FULLY OPERATIONAL** ✅

---

## 📞 Quick Support Matrix

| Symptom | Cause | Fix |
|---------|-------|-----|
| No products in DB | Initialization didn't run | Restart app |
| 5xx errors on API | Session not authenticated | Login as admin |
| Alerts not created | Stock not < 10 | Use set-low-stock endpoint |
| No email received | Email disabled | Set enabled=true in properties |
| Scheduler not running | @EnableScheduling missing | Add to Application class |

---

**System Verification Complete!**

If all tests pass, the Stock Alert System is ready for production use.

For detailed information, see:
- STOCK_ALERT_COMPLETE_GUIDE.md
- STOCK_ALERT_QUICK_REFERENCE.md
- stock-alert-utilities.sql
