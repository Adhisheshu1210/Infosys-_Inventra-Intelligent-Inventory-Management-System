package com.inventra.auth.dto;

/**
 * DTO for alert statistics
 */
public class AlertStatsDto {

    private long totalAlerts;
    private long activeAlerts;
    private long resolvedAlerts;
    private long lowStockAlerts;
    private long outOfStockAlerts;
    private long expiryAlerts;
    private long highSeverityAlerts;
    private long mediumSeverityAlerts;
    private long lowSeverityAlerts;

    // Default constructor
    public AlertStatsDto() {
    }

    // Getters and Setters
    public long getTotalAlerts() {
        return totalAlerts;
    }

    public void setTotalAlerts(long totalAlerts) {
        this.totalAlerts = totalAlerts;
    }

    public long getActiveAlerts() {
        return activeAlerts;
    }

    public void setActiveAlerts(long activeAlerts) {
        this.activeAlerts = activeAlerts;
    }

    public long getResolvedAlerts() {
        return resolvedAlerts;
    }

    public void setResolvedAlerts(long resolvedAlerts) {
        this.resolvedAlerts = resolvedAlerts;
    }

    public long getLowStockAlerts() {
        return lowStockAlerts;
    }

    public void setLowStockAlerts(long lowStockAlerts) {
        this.lowStockAlerts = lowStockAlerts;
    }

    public long getOutOfStockAlerts() {
        return outOfStockAlerts;
    }

    public void setOutOfStockAlerts(long outOfStockAlerts) {
        this.outOfStockAlerts = outOfStockAlerts;
    }

    public long getExpiryAlerts() {
        return expiryAlerts;
    }

    public void setExpiryAlerts(long expiryAlerts) {
        this.expiryAlerts = expiryAlerts;
    }

    public long getHighSeverityAlerts() {
        return highSeverityAlerts;
    }

    public void setHighSeverityAlerts(long highSeverityAlerts) {
        this.highSeverityAlerts = highSeverityAlerts;
    }

    public long getMediumSeverityAlerts() {
        return mediumSeverityAlerts;
    }

    public void setMediumSeverityAlerts(long mediumSeverityAlerts) {
        this.mediumSeverityAlerts = mediumSeverityAlerts;
    }

    public long getLowSeverityAlerts() {
        return lowSeverityAlerts;
    }

    public void setLowSeverityAlerts(long lowSeverityAlerts) {
        this.lowSeverityAlerts = lowSeverityAlerts;
    }
}

