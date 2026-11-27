package com.inventra.auth.service;

import com.inventra.auth.entity.Product;
import com.inventra.auth.entity.Supplier;
import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * ProductValidationService - Validates product data according to business rules
 */
@Service
public class ProductValidationService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    /**
     * Validate product before creation/update
     * @return List of validation error messages (empty if valid)
     */
    public List<String> validateProduct(Product product) {
        List<String> errors = new ArrayList<>();

        // Validate SKU - must be unique
        if (product.getSku() == null || product.getSku().trim().isEmpty()) {
            errors.add("SKU is required");
        } else {
            // Check for duplicate SKU (only for new products or changed SKU)
            Product existingBySku = productRepository.findBySku(product.getSku());
            if (existingBySku != null) {
                // If this is an update, allow if it's the same product
                if (product.getProductId() == null || 
                    !existingBySku.getProductId().equals(product.getProductId())) {
                    errors.add("SKU already exists: " + product.getSku());
                }
            }
        }

        // Validate product name - cannot be empty
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            errors.add("Product name is required");
        }

        // Validate unit price - must be greater than zero
        if (product.getUnitPrice() == null) {
            errors.add("Unit price is required");
        } else if (product.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Unit price must be greater than zero");
        }

        // Validate minimum stock level - must be zero or greater
        if (product.getMinStockLevel() != null && product.getMinStockLevel() < 0) {
            errors.add("Minimum stock level must be zero or greater");
        }

        // Validate stock quantity - cannot be negative
        if (product.getStockQuantity() != null && product.getStockQuantity() < 0) {
            errors.add("Stock quantity cannot be negative");
        }

        // Validate supplier exists (if supplier is provided)
        if (product.getSupplier() != null && product.getSupplier().getId() != null) {
            Supplier supplier = supplierRepository.findById(product.getSupplier().getId()).orElse(null);
            if (supplier == null) {
                errors.add("Supplier does not exist");
            }
        }

        // Validate status
        if (product.getStatus() != null && 
            !product.getStatus().equals("ACTIVE") && 
            !product.getStatus().equals("INACTIVE")) {
            errors.add("Status must be either ACTIVE or INACTIVE");
        }

        return errors;
    }

    /**
     * Validate stock quantity for stock in/out operations
     */
    public String validateStockQuantity(Integer quantity) {
        if (quantity == null) {
            return "Quantity is required";
        }
        if (quantity <= 0) {
            return "Quantity must be greater than zero";
        }
        return null; // Valid
    }

    /**
     * Validate stock out operation - cannot exceed available stock
     */
    public String validateStockOut(Integer requestedQuantity, Integer availableStock) {
        if (requestedQuantity == null || availableStock == null) {
            return "Invalid stock data";
        }
        if (requestedQuantity > availableStock) {
            return "Insufficient stock. Available: " + availableStock + ", Requested: " + requestedQuantity;
        }
        return null; // Valid
    }

    /**
     * Check if product can be deleted
     */
    public String validateProductDeletion(Product product) {
        if (product == null) {
            return "Product not found";
        }
        // Add any business rules for deletion prevention here
        // For example, prevent deletion if there are pending orders
        return null; // Can be deleted
    }

    /**
     * Check if product status can be changed
     */
    public String validateStatusChange(Product product, String newStatus) {
        if (newStatus == null || (!newStatus.equals("ACTIVE") && !newStatus.equals("INACTIVE"))) {
            return "Invalid status value";
        }
        // Add business logic if needed
        return null; // Valid
    }
}

