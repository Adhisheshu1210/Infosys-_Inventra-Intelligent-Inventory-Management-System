package com.inventra.auth.controller;

import com.inventra.auth.entity.Product;
import com.inventra.auth.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    
    @Autowired
    private ProductService productService;

    /**
     * Add a new product
     */
    @PostMapping
    public ResponseEntity<?> addProduct(@RequestBody Product product) {
        try {
            // Auto-generate SKU if not provided
            if (product.getSku() == null || product.getSku().isEmpty()) {
                product.setSku("SKU-" + System.currentTimeMillis());
            }
            // Set default min stock level if not provided
            if (product.getMinStockLevel() == null) {
                product.setMinStockLevel(0);
            }
            Product savedProduct = productService.addProduct(product);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product added successfully");
            response.put("product", savedProduct);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Update an existing product
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        try {
            Product updatedProduct = productService.updateProduct(id, product);
            if (updatedProduct != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Product updated successfully");
                response.put("product", updatedProduct);
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Product not found");
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Stock In - Add inventory to a product
     */
    @PostMapping("/{id}/stock-in")
    public ResponseEntity<?> stockIn(
            @PathVariable Long id,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String performedBy) {
        try {
            Product updatedProduct = productService.stockIn(id, quantity, notes, performedBy);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock added successfully");
            response.put("product", updatedProduct);
            response.put("newQuantity", updatedProduct.getStockQuantity());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Stock Out - Remove inventory from a product
     */
    @PostMapping("/{id}/stock-out")
    public ResponseEntity<?> stockOut(
            @PathVariable Long id,
            @RequestParam Integer quantity,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String performedBy) {
        try {
            Product updatedProduct = productService.stockOut(id, quantity, notes, performedBy);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock removed successfully");
            response.put("product", updatedProduct);
            response.put("newQuantity", updatedProduct.getStockQuantity());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Delete a product
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product deleted successfully");
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get a product by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Long id) {
        Product product = productService.getProduct(id);
        if (product != null) {
            return new ResponseEntity<>(product, HttpStatus.OK);
        }
        return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", "Product not found"); }}, HttpStatus.NOT_FOUND);
    }

    /**
     * Get all products with pagination
     */
    @GetMapping
    public ResponseEntity<?> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Product> products = productService.getAllProducts(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("products", products.getContent());
            response.put("currentPage", page);
            response.put("totalItems", products.getTotalElements());
            response.put("totalPages", products.getTotalPages());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Search products by name
     */
    @GetMapping("/search/{name}")
    public ResponseEntity<?> searchProducts(@PathVariable String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Product> products = productService.searchProducts(name, pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("products", products.getContent());
            response.put("totalItems", products.getTotalElements());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get products by category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<?> getByCategory(@PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Product> products = productService.getProductsByCategory(category, pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("products", products.getContent());
            response.put("totalItems", products.getTotalElements());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get product statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalProducts", productService.getTotalProductCount());
            stats.put("activeProducts", productService.getActiveProductCount());
            
            // Get low stock count
            int lowStockCount = productService.getLowStockProducts(org.springframework.data.domain.PageRequest.of(0, 1000)).size();
            int outOfStockCount = productService.getOutOfStockProducts().size();
            stats.put("lowStockProducts", lowStockCount);
            stats.put("outOfStockProducts", outOfStockCount);
            
            return new ResponseEntity<>(stats, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get all low stock products
     */
    @GetMapping("/low-stock")
    public ResponseEntity<?> getLowStockProducts() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("products", productService.getLowStockProducts(org.springframework.data.domain.PageRequest.of(0, 1000)));
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Initialize sample products
     */
    @PostMapping("/init-sample")
    public ResponseEntity<?> initializeSampleProducts() {
        try {
            if (productService.getTotalProductCount() > 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Sample products already exist");
                return new ResponseEntity<>(response, HttpStatus.OK);
            }

            java.math.BigDecimal price1 = new java.math.BigDecimal("899.99");
            java.math.BigDecimal price2 = new java.math.BigDecimal("79.99");
            java.math.BigDecimal price3 = new java.math.BigDecimal("349.99");
            java.math.BigDecimal price4 = new java.math.BigDecimal("299.99");

            Product p1 = new Product();
            p1.setName("Smartphone X Pro");
            p1.setSku("PHONE-001");
            p1.setUnitPrice(price1);
            p1.setStockQuantity(245);
            p1.setMinStockLevel(10);
            p1.setCategory("Electronics");
            p1.setStatus("ACTIVE");
            p1.setDescription("Latest flagship smartphone with advanced features");
            productService.addProduct(p1);

            Product p2 = new Product();
            p2.setName("Wireless Keyboard");
            p2.setSku("KEYBOARD-001");
            p2.setUnitPrice(price2);
            p2.setStockQuantity(512);
            p2.setMinStockLevel(20);
            p2.setCategory("Electronics");
            p2.setStatus("ACTIVE");
            p2.setDescription("Ergonomic wireless keyboard with backlit keys");
            productService.addProduct(p2);

            Product p3 = new Product();
            p3.setName("Gaming Monitor");
            p3.setSku("MONITOR-001");
            p3.setUnitPrice(price3);
            p3.setStockQuantity(87);
            p3.setMinStockLevel(5);
            p3.setCategory("Electronics");
            p3.setStatus("ACTIVE");
            p3.setDescription("4K Gaming Monitor with 144Hz refresh rate");
            productService.addProduct(p3);

            Product p4 = new Product();
            p4.setName("Office Chair");
            p4.setSku("CHAIR-001");
            p4.setUnitPrice(price4);
            p4.setStockQuantity(156);
            p4.setMinStockLevel(15);
            p4.setCategory("Furniture");
            p4.setStatus("ACTIVE");
            p4.setDescription("Premium office chair with lumbar support");
            productService.addProduct(p4);

            // Add a low stock product for testing alerts
            Product p5 = new Product();
            p5.setName("USB Cable");
            p5.setSku("USB-001");
            p5.setUnitPrice(new java.math.BigDecimal("9.99"));
            p5.setStockQuantity(3);
            p5.setMinStockLevel(10);
            p5.setCategory("Electronics");
            p5.setStatus("ACTIVE");
            p5.setDescription("USB charging cable");
            productService.addProduct(p5);

            // Add an out of stock product for testing alerts
            Product p6 = new Product();
            p6.setName("Mouse Pad");
            p6.setSku("MOUSE-001");
            p6.setUnitPrice(new java.math.BigDecimal("19.99"));
            p6.setStockQuantity(0);
            p6.setMinStockLevel(5);
            p6.setCategory("Electronics");
            p6.setStatus("ACTIVE");
            p6.setDescription("Gaming mouse pad");
            productService.addProduct(p6);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Sample products initialized successfully");
            response.put("productsAdded", 6);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }
}

