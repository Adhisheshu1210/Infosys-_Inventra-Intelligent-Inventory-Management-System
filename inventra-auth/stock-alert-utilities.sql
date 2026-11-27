-- Stock Alert System - Database Utilities

-- ============================================
-- 1. VIEW ALL PRODUCTS WITH STOCK LEVELS
-- ============================================
SELECT 
    id,
    sku,
    name,
    category,
    stock_quantity,
    min_stock_level,
    status,
    unit_price,
    created_at
FROM products
ORDER BY category, stock_quantity ASC;

-- ============================================
-- 2. VIEW PRODUCTS BY STOCK STATUS
-- ============================================

-- Out of Stock Products
SELECT 
    id,
    sku,
    name,
    category,
    stock_quantity,
    unit_price
FROM products
WHERE stock_quantity = 0
ORDER BY updated_at DESC;

-- Low Stock Products (< 10, but > 0)
SELECT 
    id,
    sku,
    name,
    category,
    stock_quantity,
    min_stock_level,
    unit_price
FROM products
WHERE stock_quantity > 0 AND stock_quantity < 10
ORDER BY stock_quantity ASC;

-- Healthy Stock Products (>= 10)
SELECT 
    id,
    sku,
    name,
    category,
    stock_quantity,
    unit_price
FROM products
WHERE stock_quantity >= 10
ORDER BY category;

-- ============================================
-- 3. VIEW ALERTS
-- ============================================

-- All Active Alerts
SELECT 
    alert_id,
    product_id,
    product_name,
    alert_type,
    severity,
    current_stock,
    minimum_threshold,
    created_date,
    status
FROM alerts
WHERE status = 'ACTIVE'
ORDER BY created_date DESC;

-- Alert Summary
SELECT 
    alert_type,
    severity,
    COUNT(*) as count
FROM alerts
WHERE status = 'ACTIVE'
GROUP BY alert_type, severity;

-- ============================================
-- 4. INVENTORY STATISTICS
-- ============================================

-- Inventory Summary
SELECT 
    'Total Products' as metric,
    COUNT(*) as value
FROM products
UNION ALL
SELECT 'Total Stock', SUM(stock_quantity) FROM products
UNION ALL
SELECT 'Average Stock Per Product', ROUND(AVG(stock_quantity), 2) FROM products
UNION ALL
SELECT 'Out of Stock', COUNT(*) FROM products WHERE stock_quantity = 0
UNION ALL
SELECT 'Low Stock', COUNT(*) FROM products WHERE stock_quantity > 0 AND stock_quantity < 10
UNION ALL
SELECT 'Total Alerts', COUNT(*) FROM alerts WHERE status = 'ACTIVE';

-- Product Count by Category
SELECT 
    category,
    COUNT(*) as product_count,
    SUM(stock_quantity) as total_stock,
    AVG(stock_quantity) as avg_stock,
    MIN(stock_quantity) as min_stock,
    MAX(stock_quantity) as max_stock
FROM products
GROUP BY category
ORDER BY product_count DESC;

-- ============================================
-- 5. RESET STOCK LEVELS (for testing)
-- ============================================

-- Reset all products to 200 stock
UPDATE products SET stock_quantity = 200, updated_at = NOW();

-- Reset specific product
UPDATE products SET stock_quantity = 200, updated_at = NOW() WHERE id = 1;

-- Set specific product to low stock (5 units)
UPDATE products SET stock_quantity = 5, updated_at = NOW() WHERE id = 1;

-- Set specific product to out of stock (0 units)
UPDATE products SET stock_quantity = 0, updated_at = NOW() WHERE id = 1;

-- ============================================
-- 6. CLEAR ALERTS (for testing)
-- ============================================

-- Delete all alerts
DELETE FROM alerts;

-- Delete only resolved alerts
DELETE FROM alerts WHERE status = 'RESOLVED';

-- Delete alerts for specific product
DELETE FROM alerts WHERE product_id = 1;

-- ============================================
-- 7. PRODUCT QUALITY CHECK
-- ============================================

-- Check for products without SKU
SELECT id, name, category FROM products WHERE sku IS NULL;

-- Check for products with invalid prices
SELECT id, sku, name, unit_price FROM products WHERE unit_price <= 0;

-- Check for products with no category
SELECT id, sku, name FROM products WHERE category IS NULL OR category = '';

-- Check for duplicate SKUs
SELECT sku, COUNT(*) as count FROM products GROUP BY sku HAVING count > 1;

-- ============================================
-- 8. STOCK TREND ANALYSIS
-- ============================================

-- Products with critical low stock (< 5)
SELECT 
    id,
    sku,
    name,
    category,
    stock_quantity,
    unit_price,
    (unit_price * stock_quantity) as stock_value
FROM products
WHERE stock_quantity < 5
ORDER BY stock_quantity ASC;

-- Top 10 highest value inventory items
SELECT 
    id,
    sku,
    name,
    stock_quantity,
    unit_price,
    (unit_price * stock_quantity) as stock_value
FROM products
ORDER BY stock_value DESC
LIMIT 10;

-- Top 10 lowest stock products
SELECT 
    id,
    sku,
    name,
    category,
    stock_quantity,
    min_stock_level
FROM products
ORDER BY stock_quantity ASC
LIMIT 10;

-- ============================================
-- 9. EMAIL/NOTIFICATION LOGS
-- ============================================

-- View when alerts were last created
SELECT 
    DATE_FORMAT(created_date, '%Y-%m-%d %H:00:00') as hour,
    COUNT(*) as alert_count,
    GROUP_CONCAT(DISTINCT alert_type) as types
FROM alerts
GROUP BY DATE_FORMAT(created_date, '%Y-%m-%d %H:00:00')
ORDER BY created_date DESC
LIMIT 24;

-- ============================================
-- 10. MAINTENANCE QUERIES
-- ============================================

-- Update product that went out of stock and reorder now (set back to 200)
UPDATE products 
SET stock_quantity = 200, updated_at = NOW() 
WHERE sku = 'SKU-00055';

-- Mark all alerts as resolved
UPDATE alerts SET status = 'RESOLVED', resolved_date = NOW() WHERE status = 'ACTIVE';

-- Archive old alerts (older than 30 days)
DELETE FROM alerts 
WHERE created_date < DATE_SUB(NOW(), INTERVAL 30 DAY);

-- ============================================
-- NOTES FOR ADMINISTRATION
-- ============================================
/*
1. The stock alert system runs every 4 hours automatically
2. Alerts are created when:
   - Product stock < 10 units (LOW_STOCK alert)
   - Product stock = 0 units (OUT_OF_STOCK alert)
3. Email notifications are sent if enabled in application.properties
4. All products are initialized with 200+ units of stock
5. Minimum threshold for all products is 10 units
6. Use the test API endpoints to trigger checks manually
7. Check application logs for timestamp of last alert check
8. Verify email configuration if alerts are not received
*/
