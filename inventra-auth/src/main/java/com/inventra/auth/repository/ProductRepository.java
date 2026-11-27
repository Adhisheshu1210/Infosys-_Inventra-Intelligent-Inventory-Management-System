package com.inventra.auth.repository;

import com.inventra.auth.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Stub for low transaction products (implement as needed)
    default List<Product> findLowTransactionProducts() {
        return List.of();
    }
    
    // Find by SKU
    Product findBySku(String sku);
    
    // Check if SKU exists
    boolean existsBySku(String sku);
    
    // Find products by status
    Page<Product> findByStatus(String status, Pageable pageable);
    
    // Find products by category
    Page<Product> findByCategory(String category, Pageable pageable);
    
    // Search products by name
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
    
    // Find products by supplier ID
    Page<Product> findBySupplier_Id(Long supplierId, Pageable pageable);
    
    // Find low stock products (stock < minStockLevel)
    @Query("SELECT p FROM Product p WHERE p.stockQuantity < p.minStockLevel AND p.status = 'ACTIVE'")
    List<Product> findLowStockProducts(Pageable pageable);

    // Stub for high stock out frequency (implement as needed)
    default List<Product> findByHighStockOutFrequency(Pageable pageable) {
        return List.of();
    }
    
    // Find out of stock products
    @Query("SELECT p FROM Product p WHERE p.stockQuantity = 0 AND p.status = 'ACTIVE'")
    List<Product> findOutOfStockProducts();
    
    // Find products by stock quantity less than threshold
    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= :threshold AND p.status = 'ACTIVE'")
    List<Product> findByStockQuantityLessThanEqual(@Param("threshold") Integer threshold);
    
    // Count by status
    long countByStatus(String status);
    
    // Find active products
    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE'")
    List<Product> findAllActive();
}

