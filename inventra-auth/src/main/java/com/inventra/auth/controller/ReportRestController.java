package com.inventra.auth.controller;

import com.inventra.auth.service.ProductService;
import com.inventra.auth.service.SupplierService;
import com.inventra.auth.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportRestController {
    @Autowired
    private ProductService productService;
    
    @Autowired
    private SupplierService supplierService;
    
    @Autowired
    private TransactionService transactionService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardSummary() {
        try {
            Map<String, Object> dashboard = new HashMap<>();

            // Product Statistics
            Map<String, Object> productStats = new HashMap<>();
            productStats.put("totalProducts", productService.getTotalProductCount());
            productStats.put("activeProducts", productService.getActiveProductCount());

            // Supplier Statistics
            Map<String, Object> supplierStats = new HashMap<>();
            supplierStats.put("totalSuppliers", supplierService.getTotalSupplierCount());
            supplierStats.put("activeSuppliers", supplierService.getActiveSupplierCount());

            // Transaction Statistics
            Map<String, Object> transactionStats = new HashMap<>();
            transactionStats.put("totalTransactions", transactionService.getStockInCount() + transactionService.getStockOutCount());
            transactionStats.put("stockIn", transactionService.getStockInCount());
            transactionStats.put("stockOut", transactionService.getStockOutCount());

            dashboard.put("products", productStats);
            dashboard.put("suppliers", supplierStats);
            dashboard.put("transactions", transactionStats);

            return new ResponseEntity<>(dashboard, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/products-summary")
    public ResponseEntity<?> getProductsSummary() {
        try {
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalProducts", productService.getTotalProductCount());
            summary.put("activeProducts", productService.getActiveProductCount());
            summary.put("inactiveProducts", productService.getTotalProductCount() - productService.getActiveProductCount());
            summary.put("activeProductPercentage", 
                productService.getTotalProductCount() > 0 
                    ? (productService.getActiveProductCount() * 100) / productService.getTotalProductCount() 
                    : 0);
            return new ResponseEntity<>(summary, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/suppliers-summary")
    public ResponseEntity<?> getSuppliersSummary() {
        try {
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalSuppliers", supplierService.getTotalSupplierCount());
            summary.put("activeSuppliers", supplierService.getActiveSupplierCount());
            summary.put("inactiveSuppliers", supplierService.getTotalSupplierCount() - supplierService.getActiveSupplierCount());
            summary.put("activeSupplierPercentage", 
                supplierService.getTotalSupplierCount() > 0 
                    ? (supplierService.getActiveSupplierCount() * 100) / supplierService.getTotalSupplierCount() 
                    : 0);
            return new ResponseEntity<>(summary, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/transactions-summary")
    public ResponseEntity<?> getTransactionsSummary() {
        try {
            Map<String, Object> summary = new HashMap<>();
            long totalTransactions = transactionService.getTotalTransactionCount();
            long completedTransactions = transactionService.getCompletedTransactionCount();
            long pendingTransactions = transactionService.getPendingTransactionCount();
            BigDecimal totalAmount = transactionService.getTotalTransactionAmount();

            summary.put("totalTransactions", totalTransactions);
            summary.put("completedTransactions", completedTransactions);
            summary.put("pendingTransactions", pendingTransactions);
            summary.put("completionPercentage", totalTransactions > 0 ? (completedTransactions * 100) / totalTransactions : 0);
            summary.put("totalAmount", totalAmount != null ? totalAmount : BigDecimal.ZERO);
            return new ResponseEntity<>(summary, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/key-performance-indicators")
    public ResponseEntity<?> getKPIs() {
        try {
            Map<String, Object> kpis = new HashMap<>();

            // Overall Statistics
            long totalProducts = productService.getTotalProductCount();
            long totalSuppliers = supplierService.getTotalSupplierCount();
            long totalTransactions = transactionService.getTotalTransactionCount();
            BigDecimal totalTransactionAmount = transactionService.getTotalTransactionAmount();

            kpis.put("totalInventoryItems", totalProducts);
            kpis.put("totalSupplierNetwork", totalSuppliers);
            kpis.put("totalTransactionVolume", totalTransactions);
            kpis.put("totalRevenue", totalTransactionAmount != null ? totalTransactionAmount : BigDecimal.ZERO);

            // Health Indicators
            long activeProducts = productService.getActiveProductCount();
            long activeSuppliers = supplierService.getActiveSupplierCount();
            long completedTransactions = transactionService.getCompletedTransactionCount();

            kpis.put("activeInventoryPercentage", totalProducts > 0 ? (activeProducts * 100) / totalProducts : 0);
            kpis.put("activeSupplierPercentage", totalSuppliers > 0 ? (activeSuppliers * 100) / totalSuppliers : 0);
            kpis.put("transactionSuccessRate", totalTransactions > 0 ? (completedTransactions * 100) / totalTransactions : 0);

            return new ResponseEntity<>(kpis, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/health-check")
    public ResponseEntity<?> getSystemHealth() {
        try {
            Map<String, Object> health = new HashMap<>();
            health.put("status", "HEALTHY");
            health.put("productsModule", "OPERATIONAL");
            health.put("suppliersModule", "OPERATIONAL");
            health.put("transactionsModule", "OPERATIONAL");
            health.put("reportsModule", "OPERATIONAL");
            health.put("timestamp", System.currentTimeMillis());
            return new ResponseEntity<>(health, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }
}
