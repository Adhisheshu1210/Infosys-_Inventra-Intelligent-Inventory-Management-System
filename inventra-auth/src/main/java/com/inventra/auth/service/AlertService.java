package com.inventra.auth.service;

import com.inventra.auth.dto.AlertFilterRequest;
import com.inventra.auth.dto.AlertStatsDto;
import com.inventra.auth.entity.Alert;
import com.inventra.auth.entity.Alert.AlertStatus;
import com.inventra.auth.entity.Alert.AlertType;
import com.inventra.auth.entity.Alert.Severity;
import com.inventra.auth.entity.Product;
import com.inventra.auth.repository.AlertRepository;
import com.inventra.auth.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Core service for managing alerts
 */
@Service
public class AlertService {

    private static final Logger logger = LoggerFactory.getLogger(AlertService.class);

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AlertValidationService alertValidationService;

    @Autowired
    private AlertFilteringService alertFilteringService;

    @Autowired
    private NotificationService notificationService;

    /**
     * Evaluate stock alert for a product
     * This method is called when product stock changes
     * 
     * @param productId The product ID to evaluate
     */
    @Transactional
    public void evaluateStockAlert(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            logger.warn("Product not found for alert evaluation: {}", productId);
            return;
        }
        
        evaluateStockAlert(product);
    }

    /**
     * Evaluate stock alert for a product
     * 
     * @param product The product to evaluate
     */
    @Transactional
    public void evaluateStockAlert(Product product) {
        if (product == null) {
            return;
        }

        logger.debug("Evaluating stock alert for product: {}", product.getName());

        // Check for stock-related alerts (LOW_STOCK and OUT_OF_STOCK)
        AlertValidationService.ValidationResult stockValidation = 
                alertValidationService.validateProductStock(product);

        if (stockValidation != null) {
            AlertType alertType = stockValidation.getAlertType();
            
            // Check if active alert already exists for this product and type
            if (!alertRepository.existsByProductIdAndAlertTypeAndStatus(
                    product.getId(), alertType, AlertStatus.ACTIVE)) {
                
                // Create new alert
                createAlert(
                        product,
                        alertType,
                        stockValidation.getSeverity(),
                        stockValidation.getMessage(),
                        stockValidation.getCurrentStock(),
                        stockValidation.getMinimumThreshold()
                );
                
                logger.info("Created {} alert for product: {}", alertType, product.getName());
            } else {
                // Mandatory stock notifications: resend email for active stock alerts too.
                resendActiveStockAlertNotification(product.getId(), alertType);
                logger.debug("Active {} alert already exists for product: {}", alertType, product.getName());
            }
        } else {
            // Stock is OK - resolve any existing low stock/out of stock alerts
            resolveAlertsForProduct(product.getId(), AlertType.LOW_STOCK);
            resolveAlertsForProduct(product.getId(), AlertType.OUT_OF_STOCK);
        }

        // Check for expiry alerts
        AlertValidationService.ValidationResult expiryValidation = 
                alertValidationService.validateProductExpiry(product);

        if (expiryValidation != null) {
            AlertType alertType = expiryValidation.getAlertType();
            
            // Check if active alert already exists for this product and type
            if (!alertRepository.existsByProductIdAndAlertTypeAndStatus(
                    product.getId(), alertType, AlertStatus.ACTIVE)) {
                
                // Create new alert
                createAlert(
                        product,
                        alertType,
                        expiryValidation.getSeverity(),
                        expiryValidation.getMessage(),
                        expiryValidation.getCurrentStock(),
                        expiryValidation.getMinimumThreshold()
                );
                
                logger.info("Created {} alert for product: {}", alertType, product.getName());
            }
        } else {
            // No expiry issue - resolve any existing expiry alerts
            resolveAlertsForProduct(product.getId(), AlertType.EXPIRY);
        }
    }

    /**
     * Create a new alert
     */
    @Transactional
    public Alert createAlert(Product product, AlertType alertType, Severity severity, 
                            String message, Integer currentStock, Integer minimumThreshold) {
        Alert alert = new Alert();
        alert.setProductId(product.getId());
        alert.setProductName(product.getName());
        alert.setAlertType(alertType);
        alert.setSeverity(severity);
        alert.setMessage(message);
        alert.setStatus(AlertStatus.ACTIVE);
        alert.setCurrentStock(currentStock);
        alert.setMinimumThreshold(minimumThreshold);

        Alert savedAlert = alertRepository.save(alert);

        // Send notification
        notificationService.notifyNewAlert(savedAlert);

        return savedAlert;
    }

    /**
     * Resolve an alert
     * 
     * @param alertId The alert ID to resolve
     * @return The resolved alert
     */
    @Transactional
    public Alert resolveAlert(Long alertId) {
        Alert alert = alertRepository.findById(alertId).orElse(null);
        
        if (alert != null) {
            alert.setStatus(AlertStatus.RESOLVED);
            alert.setResolvedDate(LocalDateTime.now());
            Alert resolvedAlert = alertRepository.save(alert);
            
            notificationService.notifyAlertResolved(resolvedAlert);
            
            return resolvedAlert;
        }
        
        return null;
    }

    /**
     * Resolve all active alerts for a product
     * 
     * @param productId The product ID
     */
    @Transactional
    public void resolveAllAlertsForProduct(Long productId) {
        List<Alert> activeAlerts = alertRepository.findByProductIdAndStatus(productId, AlertStatus.ACTIVE);
        
        for (Alert alert : activeAlerts) {
            alert.setStatus(AlertStatus.RESOLVED);
            alert.setResolvedDate(LocalDateTime.now());
            alertRepository.save(alert);
        }
        
        logger.info("Resolved {} alerts for product ID: {}", activeAlerts.size(), productId);
    }

    /**
     * Resolve alerts for a product by type
     * 
     * @param productId The product ID
     * @param alertType The alert type
     */
    @Transactional
    public void resolveAlertsForProduct(Long productId, AlertType alertType) {
        List<Alert> activeAlerts = alertRepository.findByProductIdAndStatus(productId, AlertStatus.ACTIVE);
        
        for (Alert alert : activeAlerts) {
            if (alert.getAlertType() == alertType) {
                alert.setStatus(AlertStatus.RESOLVED);
                alert.setResolvedDate(LocalDateTime.now());
                alertRepository.save(alert);
                
                notificationService.notifyAlertResolved(alert);
            }
        }
    }

    private void resendActiveStockAlertNotification(Long productId, AlertType alertType) {
        List<Alert> activeAlerts = alertRepository.findByProductIdAndStatus(productId, AlertStatus.ACTIVE);
        activeAlerts.stream()
                .filter(a -> a.getAlertType() == alertType)
                .findFirst()
                .ifPresent(notificationService::notifyNewAlert);
    }

    /**
     * Get alerts with filtering
     * 
     * @param filterRequest The filter request
     * @return Page of alerts
     */
    public Page<Alert> getAlerts(AlertFilterRequest filterRequest) {
        return alertFilteringService.filterAlerts(filterRequest);
    }

    /**
     * Get alert by ID
     * 
     * @param alertId The alert ID
     * @return The alert
     */
    public Alert getAlertById(Long alertId) {
        return alertRepository.findById(alertId).orElse(null);
    }

    /**
     * Get all alerts for a product
     * 
     * @param productId The product ID
     * @return List of alerts
     */
    public List<Alert> getAlertsByProductId(Long productId) {
        return alertRepository.findByProductId(productId);
    }

    /**
     * Get active alerts for a product
     * 
     * @param productId The product ID
     * @return List of active alerts
     */
    public List<Alert> getActiveAlertsByProductId(Long productId) {
        return alertRepository.findByProductIdAndStatus(productId, AlertStatus.ACTIVE);
    }

    /**
     * Get alert statistics
     * 
     * @return Alert statistics DTO
     */
    public AlertStatsDto getAlertStats() {
        AlertStatsDto stats = new AlertStatsDto();

        stats.setTotalAlerts(alertRepository.count());
        stats.setActiveAlerts(alertRepository.countByStatus(AlertStatus.ACTIVE));
        stats.setResolvedAlerts(alertRepository.countByStatus(AlertStatus.RESOLVED));

        // Get all active alerts for counting by type and severity
        List<Alert> activeAlerts = alertRepository.findByStatus(AlertStatus.ACTIVE, 
                org.springframework.data.domain.Pageable.unpaged()).getContent();

        stats.setLowStockAlerts(activeAlerts.stream()
                .filter(a -> a.getAlertType() == AlertType.LOW_STOCK)
                .count());
        stats.setOutOfStockAlerts(activeAlerts.stream()
                .filter(a -> a.getAlertType() == AlertType.OUT_OF_STOCK)
                .count());
        stats.setExpiryAlerts(activeAlerts.stream()
                .filter(a -> a.getAlertType() == AlertType.EXPIRY)
                .count());
        stats.setHighSeverityAlerts(activeAlerts.stream()
                .filter(a -> a.getSeverity() == Severity.HIGH)
                .count());
        stats.setMediumSeverityAlerts(activeAlerts.stream()
                .filter(a -> a.getSeverity() == Severity.MEDIUM)
                .count());
        stats.setLowSeverityAlerts(activeAlerts.stream()
                .filter(a -> a.getSeverity() == Severity.LOW)
                .count());

        return stats;
    }

    /**
     * Get high severity active alerts
     * 
     * @param limit Maximum number of alerts
     * @return List of high severity alerts
     */
    public List<Alert> getHighSeverityAlerts(int limit) {
        return alertFilteringService.getHighSeverityActiveAlerts(limit);
    }

    /**
     * Get recent alerts
     * 
     * @param limit Maximum number of alerts
     * @return List of recent alerts
     */
    public List<Alert> getRecentAlerts(int limit) {
        return alertFilteringService.getAllAlertsSorted(0, limit).getContent();
    }

    /**
     * Get all alerts with limit
     * 
     * @param limit Maximum number of alerts
     * @return List of all alerts
     */
    public List<Alert> getAllAlerts(int limit) {
        return alertFilteringService.getAllAlertsSorted(0, limit).getContent();
    }

    /**
     * Evaluate all products for alerts
     * This can be run periodically or on demand
     */
    @Transactional
    public void evaluateAllProducts() {
        logger.info("Starting evaluation of all products for alerts");
        
        List<Product> allProducts = productRepository.findAll();
        
        for (Product product : allProducts) {
            evaluateStockAlert(product);
        }
        
        logger.info("Completed evaluation of {} products for alerts", allProducts.size());
    }
}

