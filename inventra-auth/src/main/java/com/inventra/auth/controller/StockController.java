package com.inventra.auth.controller;

import com.inventra.auth.entity.Product;
import com.inventra.auth.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stock")
@CrossOrigin(origins = "*")
public class StockController {

    @Autowired
    private ProductService productService;

    /**
     * Get all products for stock management
     */
    @GetMapping("/products")
    public ResponseEntity<?> getAllProductsForStock() {
        try {
            List<Product> products = productService.getAllProductsList();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("products", products);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Quick add stock
     */
    @PostMapping("/add")
    public ResponseEntity<?> addStock(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            HttpSession session) {
        try {
            String username = (String) session.getAttribute("username");
            if (username == null) {
                username = "System";
            }

            Product updatedProduct = productService.stockIn(
                productId, 
                quantity, 
                "Quick stock addition", 
                username
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock added successfully");
            response.put("product", updatedProduct);
            response.put("newQuantity", updatedProduct.getStockQuantity());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Quick reduce stock
     */
    @PostMapping("/reduce")
    public ResponseEntity<?> reduceStock(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            HttpSession session) {
        try {
            String username = (String) session.getAttribute("username");
            if (username == null) {
                username = "System";
            }

            Product updatedProduct = productService.stockOut(
                productId, 
                quantity, 
                "Quick stock reduction", 
                username
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock reduced successfully");
            response.put("product", updatedProduct);
            response.put("newQuantity", updatedProduct.getStockQuantity());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Get product stock details
     */
    @GetMapping("/product/{id}")
    public ResponseEntity<?> getProductStock(@PathVariable Long id) {
        try {
            Product product = productService.getProduct(id);
            if (product == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Product not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("product", product);
            response.put("stockQuantity", product.getStockQuantity());
            response.put("minStockLevel", product.getMinStockLevel());
            response.put("needsRestock", product.getStockQuantity() <= product.getMinStockLevel());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Get low stock products
     */
    @GetMapping("/low-stock")
    public ResponseEntity<?> getLowStockProducts() {
        try {
            List<Product> allProducts = productService.getAllProductsList();
            List<Product> lowStockProducts = allProducts.stream()
                .filter(p -> p.getStockQuantity() <= p.getMinStockLevel())
                .toList();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("products", lowStockProducts);
            response.put("count", lowStockProducts.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
