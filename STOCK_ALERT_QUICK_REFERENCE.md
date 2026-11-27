# Stock Alert System - Quick Reference Guide

## 🚀 Quick Start (After Application Restart)

### 1. Verify System is Running
```bash
# Check logs for initialization message
"✓ Created 130 products with 200+ stock each and alert thresholds set to 10"
```

### 2. Login as Admin
- Username: `admin`
- Password: `Admin@123`

### 3. Test the System

#### Option A: Quick Manual Test (Recommended)
```bash
# Open browser and go to:
http://localhost:8080/api/test/stock-alerts/summary

# Expected Response:
{
  "success": true,
  "summary": {
    "totalProducts": 130,
    "healthyStock": 130,
    "lowStockProducts": 0,
    "outOfStockProducts": 0
  }
}
```

#### Option B: Simulate Low Stock Alert
```bash
# Set product 1 to low stock (5 units)
POST http://localhost:8080/api/test/stock-alerts/set-low-stock/1?quantity=5

# Manually trigger alert check
GET http://localhost:8080/api/test/stock-alerts/check-now

# Check dashboard - should see alert created
GET http://localhost:8080/api/alerts
```

#### Option C: Simulate Out of Stock Alert
```bash
# Set product 2 to out of stock (0 units)
POST http://localhost:8080/api/test/stock-alerts/set-out-of-stock/2

# Manually trigger alert check
GET http://localhost:8080/api/test/stock-alerts/check-now

# Check for alerts
GET http://localhost:8080/api/alerts
```

## 📧 Email Configuration

### Current Setup
- **Email Provider**: Gmail (SMTP)
- **Email Host**: smtp.gmail.com:587
- **Admin Email**: admin@inventra.com
- **Enabled**: Yes (alert.notifications.email.enabled=true)

### To Send Real Emails
1. Update `application.properties`:
```properties
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password  # Use Gmail App Password, not account password
alert.notifications.email.admin=your-email@gmail.com
```

2. For Gmail:
   - Enable 2-Factor Authentication
   - Create App Password: https://myaccount.google.com/apppasswords
   - Use that password in configuration above

### Disable Email Notifications
```properties
alert.notifications.email.enabled=false
```

## 📊 Product Summary

| Metric | Value |
|--------|-------|
| Total Products | 130 |
| Initial Stock Each | 200+ units |
| Low Stock Threshold | 10 units |
| Categories | 6 |
| Categories Breakdown | Electronics (25), Furniture (20), Clothing (25), Food & Beverage (20), Beauty & Personal Care (20) |

## ⏰ Automatic Schedule

| Time | Frequency | Action |
|------|-----------|--------|
| Every 4 hours | 6 times/day | Stock level check |
| 00:00 (midnight) | Daily | Check runs |
| 04:00 | Daily | Check runs |
| 08:00 | Daily | Check runs |
| 12:00 (noon) | Daily | Check runs |
| 16:00 (4 PM) | Daily | Check runs |
| 20:00 (8 PM) | Daily | Check runs |

## 🛠️ Common Tasks

### View All Alerts
```bash
# Via API
GET http://localhost:8080/api/alerts

# Via Database
SELECT * FROM alerts WHERE status = 'ACTIVE' ORDER BY created_date DESC;
```

### Reset Stock Levels (for testing)
```sql
-- Reset all products to 200 units
UPDATE products SET stock_quantity = 200, updated_at = NOW();
```

### Manually Trigger Alert Check
```bash
GET http://localhost:8080/api/test/stock-alerts/check-now
```

### Get Stock Summary
```bash
GET http://localhost:8080/api/test/stock-alerts/summary
```

### View Low Stock Products
```bash
GET http://localhost:8080/api/test/stock-alerts/low-stock
```

### View Out of Stock Products
```bash
GET http://localhost:8080/api/test/stock-alerts/out-of-stock
```

## 📝 Alert Types

| Type | Condition | Severity | Example |
|------|-----------|----------|---------|
| LOW_STOCK | 0 < Stock < 10 | MEDIUM | 5 units remaining |
| OUT_OF_STOCK | Stock = 0 | HIGH | 0 units in stock |
| EXPIRY | Near expiration | Medium/High | Food items |

## 🔍 What Gets Monitored

### Automatically Checked Every 4 Hours:
- ✅ Product stock quantity
- ✅ Minimum threshold (10 units)
- ✅ Alert creation and updates
- ✅ Email notification sending
- ✅ Consolidated report generation

### Not Checked (Manual):
- Product pricing changes
- Supplier information
- Category updates
- Description changes

## 🧪 Testing Checklist

- [ ] Application starts with "Created 130 products" message
- [ ] Can login as admin (admin/Admin@123)
- [ ] `GET /api/test/stock-alerts/summary` returns 130 products
- [ ] Can set product to low stock via API
- [ ] Can trigger manual alert check via API
- [ ] Alerts appear in database after check
- [ ] Emails sent (if configured correctly)
- [ ] Check logs show "Stock check completed" message

## 🆘 Quick Troubleshooting

| Issue | Quick Fix |
|-------|-----------|
| Products not showing | Restart application (init runs on startup) |
| Emails not sending | Check spring.mail config, set enabled=true |
| Test APIs return 403 | Must login as ADMIN first |
| Scheduler not running | Verify @EnableScheduling on Application class |
| No alerts after check | Make sure products have stock < 10 |

## 📋 Files Created/Modified

### Created:
- `StockAlertScheduler.java` - Main scheduler service
- `TestStockAlertController.java` - Test API endpoints
- `STOCK_ALERT_COMPLETE_GUIDE.md` - Full documentation
- `stock-alert-utilities.sql` - Database utility queries

### Modified:
- `DataInitializerService.java` - Added 130 products
- `InventraAuthApplication.java` - Added @EnableScheduling
- `application.properties` - Enabled email alerts

## 💡 Pro Tips

1. **First Test**: Use manual API endpoint to validate without waiting 4 hours
2. **Email Debugging**: Check spam/trash folders if using Gmail
3. **Stock Testing**: Use test endpoints to simulate low/out of stock scenarios
4. **Logs**: Check application console for detailed timestamp info
5. **Database**: Query alerts table directly to verify creation

## 🔗 Important APIs

```
GET  /api/test/stock-alerts/check-now           → Trigger alert check
GET  /api/test/stock-alerts/summary              → Get inventory summary  
GET  /api/test/stock-alerts/low-stock            → List low stock products
GET  /api/test/stock-alerts/out-of-stock         → List out of stock products
POST /api/test/stock-alerts/set-low-stock/{id}   → Set product to low stock
POST /api/test/stock-alerts/set-out-of-stock/{id} → Set product to out of stock
POST /api/test/stock-alerts/restore-stock/{id}   → Restore product stock
```

---

**Need more help?** See `STOCK_ALERT_COMPLETE_GUIDE.md` for comprehensive documentation
