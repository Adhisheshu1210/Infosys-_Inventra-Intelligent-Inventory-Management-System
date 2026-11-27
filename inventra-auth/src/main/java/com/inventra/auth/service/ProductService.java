package com.inventra.auth.service;

import com.inventra.auth.entity.Product;
import com.inventra.auth.entity.Transaction;
import com.inventra.auth.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * ProductService - Business logic for product management
 * Following layered architecture: Controller -> Service -> Repository
 */
@Service
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AlertService alertService;

    @Autowired
    private ProductValidationService validationService;

    @Autowired
    private TransactionService transactionService;

    /**
     * Add a new product
     */
    @Transactional
    public Product addProduct(Product product) {
        // Validate product
        List<String> errors = validationService.validateProduct(product);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(", ", errors));
        }
        
        Product savedProduct = productRepository.save(product);
        
        // Evaluate alerts for the new product
        alertService.evaluateStockAlert(savedProduct);
        
        return savedProduct;
    }

    /**
     * Update an existing product
     */
    @Transactional
    public Product updateProduct(Long id, Product product) {
        Optional<Product> existing = productRepository.findById(id);
        if (existing.isPresent()) {
            Product prod = existing.get();
            prod.setName(product.getName());
            prod.setDescription(product.getDescription());
            prod.setUnitPrice(product.getUnitPrice());
            prod.setStockQuantity(product.getStockQuantity());
            prod.setMinStockLevel(product.getMinStockLevel());
            prod.setCategory(product.getCategory());
            prod.setStatus(product.getStatus());
            prod.setExpiryDate(product.getExpiryDate());
            
            // Handle supplier relationship
            if (product.getSupplier() != null) {
                prod.setSupplier(product.getSupplier());
            }
            
            Product savedProduct = productRepository.save(prod);
            
            // Evaluate alerts if quantity changed or new thresholds are set
            alertService.evaluateStockAlert(savedProduct);
            
            return savedProduct;
        }
        return null;
    }

    /**
     * Stock In - Add inventory
     * @param productId Product ID
     * @param quantity Quantity to add
     * @param notes Optional notes for the transaction
     * @param performedBy User who performed the action
     */
    @Transactional
    public Product stockIn(Long productId, Integer quantity, String notes, String performedBy) {
        // Validate quantity
        String validationError = validationService.validateStockQuantity(quantity);
        if (validationError != null) {
            throw new IllegalArgumentException(validationError);
        }
        
        Optional<Product> existing = productRepository.findById(productId);
        if (!existing.isPresent()) {
            throw new IllegalArgumentException("Product not found");
        }
        
        Product prod = existing.get();
        Integer oldQuantity = prod.getStockQuantity() != null ? prod.getStockQuantity() : 0;
        
        // Update stock
        prod.setStockQuantity(oldQuantity + quantity);
        Product savedProduct = productRepository.save(prod);
        
        // Log transaction
        logTransaction(productId, com.inventra.auth.entity.Transaction.TransactionType.STOCK_IN, quantity, notes, performedBy, savedProduct.getUnitPrice());
        
        // Evaluate alerts after stock in
        alertService.evaluateStockAlert(savedProduct);
        
        return savedProduct;
    }

    /**
     * Stock Out - Remove inventory
     * @param productId Product ID
     * @param quantity Quantity to remove
     * @param notes Optional notes for the transaction
     * @param performedBy User who performed the action
     */
    @Transactional
    public Product stockOut(Long productId, Integer quantity, String notes, String performedBy) {
        // Validate quantity
        String validationError = validationService.validateStockQuantity(quantity);
        if (validationError != null) {
            throw new IllegalArgumentException(validationError);
        }
        
        Optional<Product> existing = productRepository.findById(productId);
        if (!existing.isPresent()) {
            throw new IllegalArgumentException("Product not found");
        }
        
        Product prod = existing.get();
        Integer currentQuantity = prod.getStockQuantity() != null ? prod.getStockQuantity() : 0;
        
        // Validate stock out (cannot exceed available)
        String stockError = validationService.validateStockOut(quantity, currentQuantity);
        if (stockError != null) {
            throw new IllegalArgumentException(stockError);
        }
        
        // Update stock
        prod.setStockQuantity(currentQuantity - quantity);
        Product savedProduct = productRepository.save(prod);
        
        // Log transaction
        logTransaction(productId, com.inventra.auth.entity.Transaction.TransactionType.STOCK_OUT, quantity, notes, performedBy, savedProduct.getUnitPrice());
        
        // Evaluate alerts after stock out
        alertService.evaluateStockAlert(savedProduct);
        
        return savedProduct;
    }

    /**
     * Log a stock transaction
     */
    private void logTransaction(Long productId, com.inventra.auth.entity.Transaction.TransactionType type, Integer quantity, String notes, String performedBy, BigDecimal unitPrice) {
        try {
            Transaction transaction = new Transaction();
            transaction.setTransactionType(type);
            transaction.setCustomerName(performedBy != null ? performedBy : "System");
            transaction.setAmount(unitPrice != null && quantity != null
                    ? unitPrice.multiply(new BigDecimal(quantity))
                    : BigDecimal.ZERO);
            transaction.setPaymentMethod("INTERNAL");
            transaction.setStatus("COMPLETED");
            transaction.setDescription(notes != null ? notes : type.name() + " - Quantity: " + quantity);
            transaction.setTransactionDate(LocalDateTime.now());
            transaction.setCreatedAt(LocalDateTime.now());
            transactionService.addTransaction(transaction);
        } catch (Exception e) {
            // Log error but don't fail the stock operation
            System.err.println("Failed to log transaction: " + e.getMessage());
        }
    }

    /**
     * Update stock quantity directly
     */
    @Transactional
    public Product updateStock(Long id, Integer quantity) {
        Optional<Product> existing = productRepository.findById(id);
        if (existing.isPresent()) {
            Product prod = existing.get();
            prod.setStockQuantity(quantity);
            Product savedProduct = productRepository.save(prod);
            
            // Evaluate alerts for stock change
            alertService.evaluateStockAlert(savedProduct);
            
            return savedProduct;
        }
        return null;
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public List<Product> getAllProductsList() {
        return productRepository.findAll();
    }

    public Page<Product> searchProducts(String name, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    public Page<Product> getProductsByCategory(String category, Pageable pageable) {
        return productRepository.findByCategory(category, pageable);
    }

    public Page<Product> getActiveProducts(Pageable pageable) {
        return productRepository.findByStatus("ACTIVE", pageable);
    }

    public long getTotalProductCount() {
        return productRepository.count();
    }

    public long getActiveProductCount() {
        return productRepository.findByStatus("ACTIVE", Pageable.unpaged()).getTotalElements();
    }
    
    /**
     * Get all low stock products
     */
    public List<Product> getLowStockProducts(Pageable pageable) {
        return productRepository.findLowStockProducts(pageable);
    }
    
    /**
     * Get all out of stock products
     */
    public List<Product> getOutOfStockProducts() {
        return productRepository.findOutOfStockProducts();
    }
}

