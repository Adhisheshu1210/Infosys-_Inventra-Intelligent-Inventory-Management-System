package com.inventra.auth.dto;

import com.inventra.auth.entity.Alert;
import com.inventra.auth.entity.Alert.AlertStatus;
import com.inventra.auth.entity.Alert.AlertType;
import com.inventra.auth.entity.Alert.Severity;

import java.time.LocalDateTime;

/**
 * DTO for alert responses in the API
 */
public class AlertResponse {

    private Long alertId;
    private Long productId;
    private String productName;
    private AlertType alertType;
    private Severity severity;
    private String message;
    private LocalDateTime createdDate;
    private AlertStatus status;
    private LocalDateTime resolvedDate;
    private Integer currentStock;
    private Integer minimumThreshold;

    // Default constructor
    public AlertResponse() {
    }

    // Constructor from Alert entity
    public AlertResponse(Alert alert) {
        this.alertId = alert.getAlertId();
        this.productId = alert.getProductId();
        this.productName = alert.getProductName();
        this.alertType = alert.getAlertType();
        this.severity = alert.getSeverity();
        this.message = alert.getMessage();
        this.createdDate = alert.getCreatedDate();
        this.status = alert.getStatus();
        this.resolvedDate = alert.getResolvedDate();
        this.currentStock = alert.getCurrentStock();
        this.minimumThreshold = alert.getMinimumThreshold();
    }

    // Convert Alert entity to AlertResponse
    public static AlertResponse fromEntity(Alert alert) {
        return new AlertResponse(alert);
    }

    // Getters and Setters
    public Long getAlertId() {
        return alertId;
    }

    public void setAlertId(Long alertId) {
        this.alertId = alertId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public AlertType getAlertType() {
        return alertType;
    }

    public void setAlertType(AlertType alertType) {
        this.alertType = alertType;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public LocalDateTime getResolvedDate() {
        return resolvedDate;
    }

    public void setResolvedDate(LocalDateTime resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public Integer getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(Integer currentStock) {
        this.currentStock = currentStock;
    }

    public Integer getMinimumThreshold() {
        return minimumThreshold;
    }

    public void setMinimumThreshold(Integer minimumThreshold) {
        this.minimumThreshold = minimumThreshold;
    }
}

