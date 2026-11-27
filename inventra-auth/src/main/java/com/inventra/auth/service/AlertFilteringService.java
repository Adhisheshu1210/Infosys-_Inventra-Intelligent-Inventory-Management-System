package com.inventra.auth.service;

import com.inventra.auth.dto.AlertFilterRequest;
import com.inventra.auth.entity.Alert;
import com.inventra.auth.entity.Alert.AlertStatus;
import com.inventra.auth.entity.Alert.AlertType;
import com.inventra.auth.entity.Alert.Severity;
import com.inventra.auth.repository.AlertRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for filtering alerts based on various criteria
 */
@Service
public class AlertFilteringService {

    @Autowired
    private AlertRepository alertRepository;

    /**
     * Filters alerts based on the provided filter request
     * 
     * @param filterRequest The filter criteria
     * @return Page of filtered alerts
     */
    public Page<Alert> filterAlerts(AlertFilterRequest filterRequest) {
        // Set default values
        int page = filterRequest.getPage() != null ? filterRequest.getPage() : 0;
        int size = filterRequest.getSize() != null ? filterRequest.getSize() : 10;
        String sortBy = filterRequest.getSortBy() != null ? filterRequest.getSortBy() : "createdDate";
        String sortDirection = filterRequest.getSortDirection() != null ? 
                filterRequest.getSortDirection() : "DESC";

        // Create sort object
        Sort sort = sortDirection.equalsIgnoreCase("ASC") ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // Use the query with filters
        return alertRepository.findAlertsWithFilters(
                filterRequest.getAlertType(),
                filterRequest.getSeverity(),
                filterRequest.getStatus(),
                filterRequest.getProductId(),
                pageable
        );
    }

    /**
     * Get all active alerts
     * 
     * @param page Page number
     * @param size Page size
     * @return Page of active alerts
     */
    public Page<Alert> getActiveAlerts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        return alertRepository.findByStatus(AlertStatus.ACTIVE, pageable);
    }

    /**
     * Get all resolved alerts
     * 
     * @param page Page number
     * @param size Page size
     * @return Page of resolved alerts
     */
    public Page<Alert> getResolvedAlerts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        return alertRepository.findByStatus(AlertStatus.RESOLVED, pageable);
    }

    /**
     * Get alerts by product ID
     * 
     * @param productId The product ID
     * @return List of alerts for the product
     */
    public List<Alert> getAlertsByProductId(Long productId) {
        return alertRepository.findByProductId(productId);
    }

    /**
     * Get active alerts by product ID
     * 
     * @param productId The product ID
     * @return List of active alerts for the product
     */
    public List<Alert> getActiveAlertsByProductId(Long productId) {
        return alertRepository.findByProductIdAndStatus(productId, AlertStatus.ACTIVE);
    }

    /**
     * Get alerts by type
     * 
     * @param alertType The alert type
     * @param page Page number
     * @param size Page size
     * @return Page of alerts by type
     */
    public Page<Alert> getAlertsByType(AlertType alertType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        return alertRepository.findAlertsWithFilters(alertType, null, null, null, pageable);
    }

    /**
     * Get alerts by severity
     * 
     * @param severity The severity level
     * @param page Page number
     * @param size Page size
     * @return Page of alerts by severity
     */
    public Page<Alert> getAlertsBySeverity(Severity severity, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        return alertRepository.findAlertsWithFilters(null, severity, null, null, pageable);
    }

    /**
     * Get high severity active alerts (for notifications)
     * 
     * @param limit Maximum number of alerts to return
     * @return List of high severity alerts
     */
    public List<Alert> getHighSeverityActiveAlerts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return alertRepository.findHighSeverityActiveAlerts(pageable);
    }

    /**
     * Get all alerts sorted by date (most recent first)
     * 
     * @param page Page number
     * @param size Page size
     * @return Page of all alerts
     */
    public Page<Alert> getAllAlertsSorted(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return alertRepository.findAllByOrderByCreatedDateDesc(pageable);
    }
}

