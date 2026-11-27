// Frontend Integration Examples

// ============================================================================
// 1. FETCH PRODUCTS FOR DASHBOARD/PRODUCTS PAGE
// ============================================================================

// Get all products with pagination
async function fetchProducts(page = 0, size = 10) {
    try {
        const response = await fetch(`/api/products?page=${page}&size=${size}`);
        const data = await response.json();
        console.log(data);
        // data.products - array of products
        // data.totalItems - total count
        // data.totalPages - total pages
        return data;
    } catch (error) {
        console.error('Error fetching products:', error);
    }
}

// Search products
async function searchProducts(searchTerm, page = 0) {
    const response = await fetch(`/api/products/search/${searchTerm}?page=${page}`);
    return await response.json();
}

// ============================================================================
// 2. FETCH SUPPLIERS FOR SUPPLIERS PAGE
// ============================================================================

async function fetchSuppliers(page = 0, size = 10) {
    try {
        const response = await fetch(`/api/suppliers?page=${page}&size=${size}`);
        const data = await response.json();
        return data;
    } catch (error) {
        console.error('Error fetching suppliers:', error);
    }
}

// ============================================================================
// 3. FETCH TRANSACTIONS FOR TRANSACTIONS PAGE
// ============================================================================

async function fetchTransactions(page = 0, size = 10) {
    try {
        const response = await fetch(`/api/transactions?page=${page}&size=${size}`);
        const data = await response.json();
        return data;
    } catch (error) {
        console.error('Error fetching transactions:', error);
    }
}

// Filter transactions by status
async function fetchTransactionsByStatus(status, page = 0) {
    const response = await fetch(`/api/transactions/status/${status}?page=${page}`);
    return await response.json();
}

// ============================================================================
// 4. FETCH DASHBOARD STATISTICS FOR REPORTS PAGE / DASHBOARD
// ============================================================================

// Get overall dashboard summary
async function fetchDashboardSummary() {
    try {
        const response = await fetch('/api/reports/dashboard');
        return await response.json();
        // Returns: { products: {...}, suppliers: {...}, transactions: {...} }
    } catch (error) {
        console.error('Error fetching dashboard:', error);
    }
}

// Get KPIs
async function fetchKPIs() {
    const response = await fetch('/api/reports/key-performance-indicators');
    return await response.json();
}

// ============================================================================
// 5. CREATE NEW PRODUCT
// ============================================================================

async function createProduct(productData) {
    try {
        const response = await fetch('/api/products', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(productData)
        });
        const data = await response.json();
        if (response.ok) {
            console.log('Product created:', data.product);
            return data.product;
        } else {
            console.error('Error:', data.error);
        }
    } catch (error) {
        console.error('Error creating product:', error);
    }
}

// Example usage:
// const newProduct = {
//     name: "Laptop",
//     description: "Dell XPS 15",
//     sku: "DELL-XPS-15",
//     price: 1299.99,
//     quantity: 50,
//     category: "Electronics"
// };
// createProduct(newProduct);

// ============================================================================
// 6. UPDATE PRODUCT
// ============================================================================

async function updateProduct(productId, updatedData) {
    try {
        const response = await fetch(`/api/products/${productId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(updatedData)
        });
        return await response.json();
    } catch (error) {
        console.error('Error updating product:', error);
    }
}

// ============================================================================
// 7. DELETE PRODUCT
// ============================================================================

async function deleteProduct(productId) {
    try {
        const response = await fetch(`/api/products/${productId}`, {
            method: 'DELETE'
        });
        return await response.json();
    } catch (error) {
        console.error('Error deleting product:', error);
    }
}

// ============================================================================
// 8. POPULATE HTML TABLE WITH DATA
// ============================================================================

// Example: Display products in a table
async function displayProducts() {
    const data = await fetchProducts();
    const tableBody = document.querySelector('#products-table tbody');
    tableBody.innerHTML = '';

    data.products.forEach(product => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${product.id}</td>
            <td>${product.name}</td>
            <td>${product.sku}</td>
            <td>$${product.price.toFixed(2)}</td>
            <td>${product.quantity}</td>
            <td><span class="status-badge ${product.status.toLowerCase()}">${product.status}</span></td>
            <td>
                <button onclick="editProduct(${product.id})">Edit</button>
                <button onclick="deleteProduct(${product.id})">Delete</button>
            </td>
        `;
        tableBody.appendChild(row);
    });

    // Update pagination info
    document.querySelector('#page-info').textContent = 
        `Page ${data.currentPage + 1} of ${data.totalPages} (${data.totalItems} total items)`;
}

// ============================================================================
// 9. LOAD STATISTICS ON PAGE LOAD
// ============================================================================

document.addEventListener('DOMContentLoaded', async function() {
    // For Dashboard
    const stats = await fetchDashboardSummary();
    if (stats) {
        document.querySelector('#total-products').textContent = stats.products.totalProducts;
        document.querySelector('#active-products').textContent = stats.products.activeProducts;
        document.querySelector('#total-suppliers').textContent = stats.suppliers.totalSuppliers;
        document.querySelector('#total-transactions').textContent = stats.transactions.totalTransactions;
        document.querySelector('#total-revenue').textContent = `$${stats.transactions.totalAmount.toFixed(2)}`;
    }

    // Load initial data
    displayProducts();
});

// ============================================================================
// 10. HANDLE FORM SUBMISSION
// ============================================================================

document.getElementById('add-product-form')?.addEventListener('submit', async function(e) {
    e.preventDefault();

    const productData = {
        name: document.querySelector('#product-name').value,
        description: document.querySelector('#product-description').value,
        sku: document.querySelector('#product-sku').value,
        price: parseFloat(document.querySelector('#product-price').value),
        quantity: parseInt(document.querySelector('#product-quantity').value),
        category: document.querySelector('#product-category').value,
        status: 'ACTIVE'
    };

    const result = await createProduct(productData);
    if (result) {
        alert('Product added successfully!');
        this.reset();
        displayProducts(); // Refresh the list
    } else {
        alert('Failed to add product');
    }
});

// ============================================================================
// 11. SEARCH FUNCTIONALITY
// ============================================================================

document.getElementById('search-btn')?.addEventListener('click', async function() {
    const searchTerm = document.querySelector('#search-input').value;
    if (searchTerm.trim()) {
        const results = await searchProducts(searchTerm);
        const tableBody = document.querySelector('#products-table tbody');
        tableBody.innerHTML = '';

        results.products.forEach(product => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${product.id}</td>
                <td>${product.name}</td>
                <td>${product.sku}</td>
                <td>$${product.price.toFixed(2)}</td>
                <td>${product.quantity}</td>
                <td><span class="status-badge">${product.status}</span></td>
            `;
            tableBody.appendChild(row);
        });
    }
});

// ============================================================================
// 12. SYSTEM HEALTH CHECK
// ============================================================================

async function checkSystemHealth() {
    try {
        const response = await fetch('/api/reports/health-check');
        const health = await response.json();
        console.log('System Status:', health);
        // Show green dot if all modules are operational
        if (health.status === 'HEALTHY') {
            console.log('✓ System is healthy');
        }
    } catch (error) {
        console.error('System health check failed:', error);
    }
}

// ============================================================================
// INTEGRATION CHECKLIST
// ============================================================================

/*
To integrate this with your frontend:

1. dashboard.html:
   - Add script: <script src="/js/api-integration.js"></script>
   - In <script>: Call fetchDashboardSummary() on page load
   - Display stats in stat cards
   - Fetch recent transactions and show in activity feed

2. products.html:
   - Add filters and pagination buttons
   - Load products on page load and on pagination click
   - Connect search button to searchProducts()
   - Connect add button to modal form with createProduct()
   - Connect edit/delete buttons to respective functions

3. suppliers.html:
   - Similar pattern: fetch suppliers, display in grid/table
   - Add search and filter functionality

4. transactions.html:
   - Fetch transactions with pagination
   - Add status filter dropdown
   - Add date range filter if needed

5. reports.html:
   - Display KPIs from /api/reports/key-performance-indicators
   - Create charts using Chart.js or similar
   - Show summary statistics
   - Update timestamps on dashboard load

6. Add error handling:
   - Show toast notifications or modal for errors
   - Log errors to console during development
   - Implement retry logic for failed requests

7. Add loading indicators:
   - Show spinner while fetching data
   - Disable buttons while processing
   - Show state transitions

8. Cache management (optional):
   - Cache API responses to reduce server load
   - Implement refresh button for manual updates
*/
