package com.inventra.auth.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long productId;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private String name;

    private String category;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    // Legacy schema compatibility: some deployments still have required `price` column.
    @Column(name = "price")
    private BigDecimal legacyPrice;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity;

    // Legacy schema compatibility: some deployments still have `quantity` column.
    @Column(name = "quantity")
    private Integer legacyQuantity;

    @Column(name = "min_stock_level")
    private Integer minStockLevel;

    @Column(nullable = false)
    private String status; // ACTIVE, INACTIVE

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        // Keep legacy and current numeric columns synchronized.
        if (unitPrice == null && legacyPrice != null) {
            unitPrice = legacyPrice;
        }
        if (legacyPrice == null && unitPrice != null) {
            legacyPrice = unitPrice;
        }

        if (status == null) {
            status = "ACTIVE";
        }
        if (minStockLevel == null) {
            minStockLevel = 0;
        }
        if (stockQuantity == null && legacyQuantity != null) {
            stockQuantity = legacyQuantity;
        }
        if (stockQuantity == null) {
            stockQuantity = 0;
        }
        if (legacyQuantity == null) {
            legacyQuantity = stockQuantity;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();

        if (unitPrice == null && legacyPrice != null) {
            unitPrice = legacyPrice;
        }
        if (legacyPrice == null && unitPrice != null) {
            legacyPrice = unitPrice;
        }

        if (stockQuantity == null && legacyQuantity != null) {
            stockQuantity = legacyQuantity;
        }
        if (legacyQuantity == null && stockQuantity != null) {
            legacyQuantity = stockQuantity;
        }
    }

    // Getters and Setters
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        this.legacyPrice = unitPrice;
    }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
        this.legacyQuantity = stockQuantity;
    }

    public Integer getMinStockLevel() { return minStockLevel; }
    public void setMinStockLevel(Integer minStockLevel) { this.minStockLevel = minStockLevel; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Helper methods for compatibility with existing code
    public Long getId() { return productId; }
    public void setId(Long id) { this.productId = id; }

    public BigDecimal getPrice() { return unitPrice; }
    public void setPrice(BigDecimal price) { this.unitPrice = price; }

    public Integer getQuantity() { return stockQuantity; }
    public void setQuantity(Integer quantity) { this.stockQuantity = quantity; }

    public Integer getMinimumStockThreshold() { return minStockLevel; }
    public void setMinimumStockThreshold(Integer threshold) { this.minStockLevel = threshold; }
}

