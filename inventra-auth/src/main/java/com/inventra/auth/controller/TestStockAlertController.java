package com.inventra.auth.controller;

import com.inventra.auth.entity.Product;
import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.service.AlertService;
import com.inventra.auth.service.StockAlertScheduler;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Test/Utility Controller for Stock Alert System
 * Provides endpoints to manually test and trigger stock alert checks
 * Protected by session role checks - ADMIN only
 */
@RestController
@RequestMapping("/api/test/stock-alerts")
@CrossOrigin(origins = "*")
public class TestStockAlertController {

    @Autowired
    private StockAlertScheduler stockAlertScheduler;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AlertService alertService;

    /**
     * Manually trigger stock alert check
     * GET /api/test/stock-alerts/check-now
     * 
     * This endpoint allows manual testing of the stock alert system
     * without waiting for the 4-hour scheduler
     */
    @GetMapping("/check-now")
    public ResponseEntity<?> manualStockAlertCheck(HttpSession session) {
        try {
            // Check admin session
            String role = (String) session.getAttribute("userRole");
            if (role == null || !role.equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "error", "Access denied - Admin only"));
            }

            // Trigger the scheduled check manually
            stockAlertScheduler.checkStockLevelsEveryFourHours();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock alert check executed successfully");
            response.put("timestamp", java.time.LocalDateTime.now());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Get all low stock products
     * GET /api/test/stock-alerts/low-stock
     */
    @GetMapping("/low-stock")
    public ResponseEntity<?> getLowStockProducts(HttpSession session) {
        try {
            String role = (String) session.getAttribute("userRole");
            if (role == null || (!role.equals("ADMIN") && !role.equals("MANAGER"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "error", "Access denied"));
            }

            List<Product> lowStockProducts = productRepository.findAll().stream()
                    .filter(p -> p.getStockQuantity() < 10 && p.getStockQuantity() > 0)
                    .toList();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", lowStockProducts.size());
            response.put("products", lowStockProducts);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Get all out of stock products
     * GET /api/test/stock-alerts/out-of-stock
     */
    @GetMapping("/out-of-stock")
    public ResponseEntity<?> getOutOfStockProducts(HttpSession session) {
        try {
            String role = (String) session.getAttribute("userRole");
            if (role == null || (!role.equals("ADMIN") && !role.equals("MANAGER"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "error", "Access denied"));
            }

            List<Product> outOfStockProducts = productRepository.findAll().stream()
                    .filter(p -> p.getStockQuantity() == 0)
                    .toList();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", outOfStockProducts.size());
            response.put("products", outOfStockProducts);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Get stock alert summary
     * GET /api/test/stock-alerts/summary
     */
    @GetMapping("/summary")
    public ResponseEntity<?> getStockAlertSummary(HttpSession session) {
        try {
            String role = (String) session.getAttribute("userRole");
            if (role == null || (!role.equals("ADMIN") && !role.equals("MANAGER"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "error", "Access denied"));
            }

            List<Product> allProducts = productRepository.findAll();
            long total = allProducts.size();
            long lowStockCount = allProducts.stream()
                    .filter(p -> p.getStockQuantity() < 10 && p.getStockQuantity() > 0)
                    .count();
            long outOfStockCount = allProducts.stream()
                    .filter(p -> p.getStockQuantity() == 0)
                    .count();
            long healthyStock = total - lowStockCount - outOfStockCount;

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("summary", Map.of(
                    "totalProducts", total,
                    "healthyStock", healthyStock,
                    "lowStockProducts", lowStockCount,
                    "outOfStockProducts", outOfStockCount
            ));
            response.put("timestamp", java.time.LocalDateTime.now());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Set a product to low stock for testing
     * POST /api/test/stock-alerts/set-low-stock/{productId}?quantity=5
     */
    @PostMapping("/set-low-stock/{productId}")
    public ResponseEntity<?> setProductLowStock(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "5") Integer quantity,
            HttpSession session) {
        try {
            String role = (String) session.getAttribute("userRole");
            if (role == null || !role.equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "error", "Access denied - Admin only"));
            }

            Product product = productRepository.findById(productId).orElse(null);
            if (product == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "error", "Product not found"));
            }

            product.setStockQuantity(quantity);
            productRepository.save(product);
            alertService.evaluateStockAlert(product);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product stock set to low: " + quantity + " units");
            response.put("product", product);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Set a product to out of stock for testing
     * POST /api/test/stock-alerts/set-out-of-stock/{productId}
     */
    @PostMapping("/set-out-of-stock/{productId}")
    public ResponseEntity<?> setProductOutOfStock(
            @PathVariable Long productId,
            HttpSession session) {
        try {
            String role = (String) session.getAttribute("userRole");
            if (role == null || !role.equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "error", "Access denied - Admin only"));
            }

            Product product = productRepository.findById(productId).orElse(null);
            if (product == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "error", "Product not found"));
            }

            product.setStockQuantity(0);
            productRepository.save(product);
            alertService.evaluateStockAlert(product);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product set to out of stock");
            response.put("product", product);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Restore product stock for testing
     * POST /api/test/stock-alerts/restore-stock/{productId}?quantity=200
     */
    @PostMapping("/restore-stock/{productId}")
    public ResponseEntity<?> restoreProductStock(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "200") Integer quantity,
            HttpSession session) {
        try {
            String role = (String) session.getAttribute("userRole");
            if (role == null || !role.equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "error", "Access denied - Admin only"));
            }

            Product product = productRepository.findById(productId).orElse(null);
            if (product == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "error", "Product not found"));
            }

            product.setStockQuantity(quantity);
            productRepository.save(product);
            alertService.evaluateStockAlert(product);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product stock restored to: " + quantity + " units");
            response.put("product", product);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
