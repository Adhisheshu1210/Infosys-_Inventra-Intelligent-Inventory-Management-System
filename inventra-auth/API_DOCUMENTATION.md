# Complete Backend API Documentation

## Base URL: `http://localhost:8080/api`

---

## 1. PRODUCTS API

### Endpoints:

#### `POST /api/products` - Create Product
- **Request Body:**
  ```json
  {
    "name": "Product Name",
    "description": "Product Description",
    "sku": "SKU-001",
    "price": 99.99,
    "quantity": 100,
    "category": "Electronics",
    "status": "ACTIVE"
  }
  ```
- **Response (201 CREATED):**
  ```json
  {
    "message": "Product added successfully",
    "product": { ... }
  }
  ```

#### `PUT /api/products/{id}` - Update Product
- **Path Parameter:** `id` (Long) - Product ID
- **Request Body:** Same as POST
- **Response (200 OK):** Updated product object

#### `DELETE /api/products/{id}` - Delete Product
- **Path Parameter:** `id` (Long) - Product ID
- **Response (200 OK):** `{"message": "Product deleted successfully"}`

#### `GET /api/products/{id}` - Get Single Product
- **Path Parameter:** `id` (Long) - Product ID
- **Response (200 OK):** Product object

#### `GET /api/products` - List All Products (Paginated)
- **Query Parameters:**
  - `page` (int, default: 0)
  - `size` (int, default: 10)
- **Response (200 OK):**
  ```json
  {
    "products": [ { ... } ],
    "currentPage": 0,
    "totalItems": 50,
    "totalPages": 5
  }
  ```

#### `GET /api/products/search/{name}` - Search Products
- **Path Parameter:** `name` (String) - Product name (case-insensitive)
- **Query Parameters:** `page`, `size`
- **Response (200 OK):** Array of matching products

#### `GET /api/products/category/{category}` - Filter by Category
- **Path Parameter:** `category` (String) - Product category
- **Response (200 OK):** Array of products in category

#### `GET /api/products/stats` - Get Product Statistics
- **Response (200 OK):**
  ```json
  {
    "totalProducts": 100,
    "activeProducts": 95
  }
  ```

---

## 2. SUPPLIERS API

### Endpoints:

#### `POST /api/suppliers` - Create Supplier
- **Request Body:**
  ```json
  {
    "name": "Supplier Name",
    "email": "supplier@example.com",
    "phone": "+1234567890",
    "address": "123 Main St",
    "city": "New York",
    "country": "USA",
    "status": "ACTIVE"
  }
  ```
- **Response (201 CREATED):** Created supplier object

#### `PUT /api/suppliers/{id}` - Update Supplier
- **Path Parameter:** `id` (Long) - Supplier ID
- **Request Body:** Same as POST
- **Response (200 OK):** Updated supplier object

#### `DELETE /api/suppliers/{id}` - Delete Supplier
- **Path Parameter:** `id` (Long) - Supplier ID
- **Response (200 OK):** `{"message": "Supplier deleted successfully"}`

#### `GET /api/suppliers/{id}` - Get Single Supplier
- **Path Parameter:** `id` (Long) - Supplier ID
- **Response (200 OK):** Supplier object

#### `GET /api/suppliers` - List All Suppliers (Paginated)
- **Query Parameters:** `page`, `size`
- **Response (200 OK):**
  ```json
  {
    "suppliers": [ { ... } ],
    "currentPage": 0,
    "totalItems": 25,
    "totalPages": 3
  }
  ```

#### `GET /api/suppliers/search/{name}` - Search Suppliers
- **Path Parameter:** `name` (String) - Supplier name (case-insensitive)
- **Query Parameters:** `page`, `size`
- **Response (200 OK):** Array of matching suppliers

#### `GET /api/suppliers/stats` - Get Supplier Statistics
- **Response (200 OK):**
  ```json
  {
    "totalSuppliers": 25,
    "activeSuppliers": 23
  }
  ```

---

## 3. TRANSACTIONS API

### Endpoints:

#### `POST /api/transactions` - Create Transaction
- **Request Body:**
  ```json
  {
    "transactionId": "TXN-001",
    "customerName": "John Doe",
    "transactionType": "CREDIT",
    "amount": 1500.00,
    "paymentMethod": "CARD",
    "status": "COMPLETED",
    "description": "Purchase order #123"
  }
  ```
- **Response (201 CREATED):** Created transaction object

#### `PUT /api/transactions/{id}` - Update Transaction
- **Path Parameter:** `id` (Long) - Transaction ID
- **Request Body:** Same as POST
- **Response (200 OK):** Updated transaction object

#### `DELETE /api/transactions/{id}` - Delete Transaction
- **Path Parameter:** `id` (Long) - Transaction ID
- **Response (200 OK):** `{"message": "Transaction deleted successfully"}`

#### `GET /api/transactions/{id}` - Get Single Transaction
- **Path Parameter:** `id` (Long) - Transaction ID
- **Response (200 OK):** Transaction object

#### `GET /api/transactions` - List All Transactions (Paginated)
- **Query Parameters:** `page`, `size`
- **Response (200 OK):**
  ```json
  {
    "transactions": [ { ... } ],
    "currentPage": 0,
    "totalItems": 500,
    "totalPages": 50
  }
  ```

#### `GET /api/transactions/search/{customerName}` - Search by Customer
- **Path Parameter:** `customerName` (String) - Customer name (case-insensitive)
- **Query Parameters:** `page`, `size`
- **Response (200 OK):** Array of matching transactions

#### `GET /api/transactions/status/{status}` - Filter by Status
- **Path Parameter:** `status` (String) - Transaction status (COMPLETED, PENDING, etc.)
- **Query Parameters:** `page`, `size`
- **Response (200 OK):** Array of filtered transactions

#### `GET /api/transactions/type/{transactionType}` - Filter by Type
- **Path Parameter:** `transactionType` (String) - CREDIT or DEBIT
- **Query Parameters:** `page`, `size`
- **Response (200 OK):** Array of filtered transactions

#### `GET /api/transactions/payment-method/{paymentMethod}` - Filter by Payment Method
- **Path Parameter:** `paymentMethod` (String) - Payment method (CARD, CASH, etc.)
- **Query Parameters:** `page`, `size`
- **Response (200 OK):** Array of filtered transactions

#### `GET /api/transactions/stats` - Get Transaction Statistics
- **Response (200 OK):**
  ```json
  {
    "totalTransactions": 500,
    "completedTransactions": 480,
    "pendingTransactions": 20,
    "totalAmount": 750000.00
  }
  ```

---

## 4. REPORTS API (Analytics & Dashboard)

### Endpoints:

#### `GET /api/reports/dashboard` - Dashboard Summary
- **Response (200 OK):**
  ```json
  {
    "products": {
      "totalProducts": 100,
      "activeProducts": 95
    },
    "suppliers": {
      "totalSuppliers": 25,
      "activeSuppliers": 23
    },
    "transactions": {
      "totalTransactions": 500,
      "completedTransactions": 480,
      "pendingTransactions": 20,
      "totalAmount": 750000.00
    }
  }
  ```

#### `GET /api/reports/products-summary` - Products Report
- **Response (200 OK):**
  ```json
  {
    "totalProducts": 100,
    "activeProducts": 95,
    "inactiveProducts": 5,
    "activeProductPercentage": 95
  }
  ```

#### `GET /api/reports/suppliers-summary` - Suppliers Report
- **Response (200 OK):**
  ```json
  {
    "totalSuppliers": 25,
    "activeSuppliers": 23,
    "inactiveSuppliers": 2,
    "activeSupplierPercentage": 92
  }
  ```

#### `GET /api/reports/transactions-summary` - Transactions Report
- **Response (200 OK):**
  ```json
  {
    "totalTransactions": 500,
    "completedTransactions": 480,
    "pendingTransactions": 20,
    "completionPercentage": 96,
    "totalAmount": 750000.00
  }
  ```

#### `GET /api/reports/key-performance-indicators` - KPIs
- **Response (200 OK):**
  ```json
  {
    "totalInventoryItems": 100,
    "totalSupplierNetwork": 25,
    "totalTransactionVolume": 500,
    "totalRevenue": 750000.00,
    "activeInventoryPercentage": 95,
    "activeSupplierPercentage": 92,
    "transactionSuccessRate": 96
  }
  ```

#### `GET /api/reports/health-check` - System Health Status
- **Response (200 OK):**
  ```json
  {
    "status": "HEALTHY",
    "productsModule": "OPERATIONAL",
    "suppliersModule": "OPERATIONAL",
    "transactionsModule": "OPERATIONAL",
    "reportsModule": "OPERATIONAL",
    "timestamp": 1234567890123
  }
  ```

---

## Common Response Codes

| Code | Meaning |
|------|---------|
| 200 | OK - Successful GET, PUT, DELETE |
| 201 | CREATED - Successful POST |
| 400 | BAD REQUEST - Invalid data or server error |
| 404 | NOT FOUND - Resource not found |
| 500 | INTERNAL SERVER ERROR |

---

## Error Response Format

```json
{
  "error": "Error message describing what went wrong"
}
```

---

## Testing the API

You can test these endpoints using:
- **Postman**: Import requests manually or use REST Client extension
- **cURL**: 
  ```bash
  curl -X GET http://localhost:8080/api/products
  ```
- **VS Code REST Client**: Create `.http` file with requests
- **Frontend AJAX/Fetch**: Integrate with dashboard pages

---

## Database Tables

### products
- id (PK), name, description, sku (UNIQUE), price, quantity, category, status, created_at, updated_at

### suppliers
- id (PK), name, email (UNIQUE), phone, address, city, country, status, created_at, updated_at

### transactions
- id (PK), transaction_id (UNIQUE), customer_name, transaction_type, amount, payment_method, status, description, created_at, updated_at

---

## Next Steps

1. **Frontend Integration**: Update dashboard.html, products.html, suppliers.html, transactions.html, reports.html to fetch data from these APIs using AJAX/Fetch
2. **Authentication**: Add JWT token validation to protected endpoints if needed
3. **Testing**: Create unit tests and integration tests for all endpoints
4. **Documentation**: Generate OpenAPI/Swagger documentation
5. **Error Handling**: Enhance error messages with specific BusinessException classes
