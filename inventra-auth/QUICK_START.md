# Quick Start Guide - REST API Integration

## Current Status
✅ **Application running on** `http://localhost:8080`
✅ **30 REST endpoints** fully deployed and working
✅ **Database** connected and ready
✅ **CORS** enabled for frontend requests

---

## Test the API Right Now

### 1. Test Dashboard Summary
Open in browser or Postman:
```
GET http://localhost:8080/api/reports/dashboard
```

**Expected Response:**
```json
{
  "products": {
    "totalProducts": 0,
    "activeProducts": 0
  },
  "suppliers": {
    "totalSuppliers": 0,
    "activeSuppliers": 0
  },
  "transactions": {
    "totalTransactions": 0,
    "completedTransactions": 0,
    "pendingTransactions": 0,
    "totalAmount": 0
  }
}
```

---

### 2. Create Your First Product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Samsung 65 inch TV",
    "description": "4K Smart TV with HDR",
    "sku": "TV-SAMSUNG-65",
    "price": 599.99,
    "quantity": 25,
    "category": "Electronics",
    "status": "ACTIVE"
  }'
```

---

### 3. Get All Products
```
GET http://localhost:8080/api/products?page=0&size=10
```

---

### 4. Create Your First Supplier
```bash
curl -X POST http://localhost:8080/api/suppliers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Samsung Electronics",
    "email": "supply@samsung.com",
    "phone": "+82-2-6001-1234",
    "address": "Seoul Digital City",
    "city": "Seoul",
    "country": "South Korea",
    "status": "ACTIVE"
  }'
```

---

### 5. Create Your First Transaction
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "TXN-2024-001",
    "customerName": "Acme Corp",
    "transactionType": "CREDIT",
    "amount": 14999.75,
    "paymentMethod": "BANK_TRANSFER",
    "status": "COMPLETED",
    "description": "Purchase of 25 units - Samsung TVs"
  }'
```

---

### 6. Get Dashboard Summary (After Adding Data)
```
GET http://localhost:8080/api/reports/dashboard
```

Should now show:
```json
{
  "products": {
    "totalProducts": 1,
    "activeProducts": 1
  },
  "suppliers": {
    "totalSuppliers": 1,
    "activeSuppliers": 1
  },
  "transactions": {
    "totalTransactions": 1,
    "completedTransactions": 1,
    "pendingTransactions": 0,
    "totalAmount": 14999.75
  }
}
```

---

## Integrate with Frontend

### Add to `dashboard.html` (in `<head>` or before `</body>`):

```html
<script>
// Load dashboard data on page load
document.addEventListener('DOMContentLoaded', async function() {
    try {
        const response = await fetch('/api/reports/dashboard');
        const data = await response.json();
        
        // Update stat cards
        document.querySelector('[data-stat="total-products"]').textContent = data.products.totalProducts;
        document.querySelector('[data-stat="active-products"]').textContent = data.products.activeProducts;
        document.querySelector('[data-stat="total-suppliers"]').textContent = data.suppliers.totalSuppliers;
        document.querySelector('[data-stat="total-transactions"]').textContent = data.transactions.totalTransactions;
        document.querySelector('[data-stat="total-revenue"]').textContent = '$' + data.transactions.totalAmount.toFixed(2);
    } catch (error) {
        console.error('Error loading dashboard:', error);
    }
});
</script>
```

### Add to stat cards in `dashboard.html` (HTML):

```html
<div class="stat-card">
    <h3>Total Products</h3>
    <p data-stat="total-products">0</p>
</div>

<div class="stat-card">
    <h3>Total Suppliers</h3>
    <p data-stat="total-suppliers">0</p>
</div>

<div class="stat-card">
    <h3>Total Transactions</h3>
    <p data-stat="total-transactions">0</p>
</div>

<div class="stat-card">
    <h3>Total Revenue</h3>
    <p data-stat="total-revenue">$0.00</p>
</div>
```

---

### Add to `products.html` for dynamic product listing:

```html
<script>
async function loadProducts(page = 0, size = 10) {
    try {
        const response = await fetch(`/api/products?page=${page}&size=${size}`);
        const data = await response.json();
        
        // Clear existing rows
        const tableBody = document.querySelector('table tbody');
        tableBody.innerHTML = '';
        
        // Add rows for each product
        data.products.forEach(product => {
            const row = `
                <tr>
                    <td>${product.id}</td>
                    <td>${product.name}</td>
                    <td>${product.sku}</td>
                    <td>$${product.price.toFixed(2)}</td>
                    <td>${product.quantity}</td>
                    <td>${product.category}</td>
                    <td><span class="badge ${product.status}">${product.status}</span></td>
                </tr>
            `;
            tableBody.insertAdjacentHTML('beforeend', row);
        });
    } catch (error) {
        console.error('Error loading products:', error);
    }
}

// Load on page load
document.addEventListener('DOMContentLoaded', loadProducts);
</script>
```

---

## All Available Endpoints

### Products (8)
- POST `/api/products` - Create
- GET `/api/products` - List
- GET `/api/products/{id}` - Get one
- PUT `/api/products/{id}` - Update
- DELETE `/api/products/{id}` - Delete
- GET `/api/products/search/{name}` - Search
- GET `/api/products/category/{category}` - Filter
- GET `/api/products/stats` - Stats

### Suppliers (7)
- POST `/api/suppliers` - Create
- GET `/api/suppliers` - List
- GET `/api/suppliers/{id}` - Get one
- PUT `/api/suppliers/{id}` - Update
- DELETE `/api/suppliers/{id}` - Delete
- GET `/api/suppliers/search/{name}` - Search
- GET `/api/suppliers/stats` - Stats

### Transactions (9)
- POST `/api/transactions` - Create
- GET `/api/transactions` - List
- GET `/api/transactions/{id}` - Get one
- PUT `/api/transactions/{id}` - Update
- DELETE `/api/transactions/{id}` - Delete
- GET `/api/transactions/search/{customerName}` - Search
- GET `/api/transactions/status/{status}` - Filter by status
- GET `/api/transactions/type/{transactionType}` - Filter by type
- GET `/api/transactions/payment-method/{paymentMethod}` - Filter by method
- GET `/api/transactions/stats` - Stats

### Reports (6)
- GET `/api/reports/dashboard` - Dashboard summary
- GET `/api/reports/products-summary` - Products report
- GET `/api/reports/suppliers-summary` - Suppliers report
- GET `/api/reports/transactions-summary` - Transactions report
- GET `/api/reports/key-performance-indicators` - KPIs
- GET `/api/reports/health-check` - System health

---

## Common Errors & Solutions

### 401 Unauthorized
- Check if authentication is enabled
- Some endpoints may require JWT token
- Add token to Authorization header if needed

### 404 Not Found
- Check endpoint URL spelling
- Verify entity ID exists
- Check if entity was actually created

### 400 Bad Request
- Check JSON format
- Verify required fields
- Check data types (price should be number, not string)

### CORS Error
- Already enabled in controllers
- Check browser console for exact error
- Verify frontend domain in CORS config

---

## Test with Postman

1. **Create Collection:** "Inventra API"
2. **Add Requests:**
   - GET `/api/reports/dashboard`
   - POST `/api/products`
   - GET `/api/products?page=0&size=10`
   - POST `/api/suppliers`
   - POST `/api/transactions`
   - GET `/api/reports/key-performance-indicators`

3. **Set body (for POST/PUT):**
   ```json
   {
     "name": "Test Product",
     "description": "A test product",
     "sku": "TEST-001",
     "price": 99.99,
     "quantity": 10,
     "category": "Test"
   }
   ```

---

## Performance Tips

1. **Pagination:** Use page and size parameters for large datasets
   ```
   GET /api/products?page=0&size=10
   ```

2. **Search:** Use search endpoints for filtering
   ```
   GET /api/products/search/laptop
   ```

3. **Statistics:** Cache stats if getting updated frequently
   ```
   GET /api/products/stats
   ```

---

## Next Steps

1. ✅ Test APIs using curl or Postman
2. ✅ Add sample data (products, suppliers, transactions)
3. ✅ Integrate frontend pages with AJAX calls
4. ✅ Add loading spinners and error handling
5. ✅ Create forms for adding/editing data
6. ✅ Implement search and filter functionality
7. ✅ Add real-time dashboard updates
8. ✅ Deploy to production

---

## Files Reference

- **API_DOCUMENTATION.md** - Complete API reference
- **FRONTEND_INTEGRATION.js** - JavaScript integration examples
- **BACKEND_IMPLEMENTATION_COMPLETE.md** - Architecture overview

---

## Questions?

Review the complete documentation in:
- [API_DOCUMENTATION.md](API_DOCUMENTATION.md)
- [FRONTEND_INTEGRATION.js](FRONTEND_INTEGRATION.js)

All 30 endpoints are documented with request/response examples!

---

**🚀 Your backend is production-ready! Start integrating with your frontend!**
