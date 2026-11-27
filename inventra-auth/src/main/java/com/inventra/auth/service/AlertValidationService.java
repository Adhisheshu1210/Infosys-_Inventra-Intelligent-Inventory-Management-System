package com.inventra.auth.service;

import com.inventra.auth.entity.Product;
import com.inventra.auth.entity.Alert.AlertType;
import com.inventra.auth.entity.Alert.Severity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Service for validating product stock and generating alert details
 */
@Service
public class AlertValidationService {

    // Default minimum stock threshold if not set
    private static final int DEFAULT_MINIMUM_STOCK_THRESHOLD = 10;

    /**
     * Validates product stock and determines if an alert should be created
     * 
     * @param product The product to validate
     * @return ValidationResult containing alert type, severity, and message
     */
    public ValidationResult validateProductStock(Product product) {
        if (product == null) {
            return null;
        }

        Integer quantity = product.getQuantity();
        Integer threshold = product.getMinimumStockThreshold();

        // Use default threshold if not set
        if (threshold == null || threshold <= 0) {
            threshold = DEFAULT_MINIMUM_STOCK_THRESHOLD;
        }

        // Check for OUT_OF_STOCK
        if (quantity == null || quantity <= 0) {
            return new ValidationResult(
                AlertType.OUT_OF_STOCK,
                Severity.HIGH,
                "Product is out of stock",
                quantity != null ? quantity : 0,
                threshold
            );
        }

        // Check for LOW_STOCK
        if (quantity <= threshold) {
            Severity severity = determineSeverity(quantity, threshold);
            return new ValidationResult(
                AlertType.LOW_STOCK,
                severity,
                String.format("Stock is low: %d units (minimum threshold: %d)", quantity, threshold),
                quantity,
                threshold
            );
        }

        // Stock is OK - no alert needed
        return null;
    }

    /**
     * Validates product expiry date and determines if an alert should be created
     * 
     * @param product The product to validate
     * @return ValidationResult containing alert type, severity, and message
     */
    public ValidationResult validateProductExpiry(Product product) {
        if (product == null || product.getExpiryDate() == null) {
            return null;
        }

        LocalDate expiryDate = product.getExpiryDate();
        LocalDate today = LocalDate.now();

        // Product already expired
        if (expiryDate.isBefore(today) || expiryDate.isEqual(today)) {
            return new ValidationResult(
                AlertType.EXPIRY,
                Severity.HIGH,
                String.format("Product has expired on %s", expiryDate),
                product.getQuantity() != null ? product.getQuantity() : 0,
                0
            );
        }

        // Check if expiring within 30 days
        long daysUntilExpiry = ChronoUnit.DAYS.between(today, expiryDate);

        if (daysUntilExpiry <= 7) {
            // Expiring within 7 days - HIGH severity
            return new ValidationResult(
                AlertType.EXPIRY,
                Severity.HIGH,
                String.format("Product expires in %d days (%s)", daysUntilExpiry, expiryDate),
                product.getQuantity() != null ? product.getQuantity() : 0,
                0
            );
        } else if (daysUntilExpiry <= 30) {
            // Expiring within 30 days - MEDIUM severity
            return new ValidationResult(
                AlertType.EXPIRY,
                Severity.MEDIUM,
                String.format("Product expires in %d days (%s)", daysUntilExpiry, expiryDate),
                product.getQuantity() != null ? product.getQuantity() : 0,
                0
            );
        }

        // Not expiring soon - no alert needed
        return null;
    }

    /**
     * Determines severity based on current stock vs threshold
     */
    private Severity determineSeverity(Integer quantity, Integer threshold) {
        if (quantity == null || quantity <= 0) {
            return Severity.HIGH;
        }

        double ratio = (double) quantity / threshold;

        if (ratio <= 0.25) {
            // 25% or less of threshold - HIGH
            return Severity.HIGH;
        } else if (ratio <= 0.5) {
            // 50% or less of threshold - MEDIUM
            return Severity.MEDIUM;
        } else {
            // More than 50% of threshold - LOW
            return Severity.LOW;
        }
    }

    /**
     * Inner class to hold validation results
     */
    public static class ValidationResult {
        private final AlertType alertType;
        private final Severity severity;
        private final String message;
        private final Integer currentStock;
        private final Integer minimumThreshold;

        public ValidationResult(AlertType alertType, Severity severity, String message, 
                                Integer currentStock, Integer minimumThreshold) {
            this.alertType = alertType;
            this.severity = severity;
            this.message = message;
            this.currentStock = currentStock;
            this.minimumThreshold = minimumThreshold;
        }

        public AlertType getAlertType() {
            return alertType;
        }

        public Severity getSeverity() {
            return severity;
        }

        public String getMessage() {
            return message;
        }

        public Integer getCurrentStock() {
            return currentStock;
        }

        public Integer getMinimumThreshold() {
            return minimumThreshold;
        }
    }
}

