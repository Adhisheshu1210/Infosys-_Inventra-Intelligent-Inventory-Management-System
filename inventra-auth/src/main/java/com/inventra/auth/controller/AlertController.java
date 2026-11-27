package com.inventra.auth.controller;

import com.inventra.auth.dto.AlertFilterRequest;
import com.inventra.auth.dto.AlertResponse;
import com.inventra.auth.dto.AlertStatsDto;
import com.inventra.auth.entity.Alert;
import com.inventra.auth.entity.Alert.AlertStatus;
import com.inventra.auth.entity.Alert.AlertType;
import com.inventra.auth.entity.Alert.Severity;
import com.inventra.auth.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST Controller for managing alerts
 */
@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "*")
public class AlertController {

    @Autowired
    private AlertService alertService;

    /**
     * Get all alerts with optional filtering
     * 
     * @param alertType Filter by alert type (LOW_STOCK, OUT_OF_STOCK, EXPIRY)
     * @param severity Filter by severity (HIGH, MEDIUM, LOW)
     * @param status Filter by status (ACTIVE, RESOLVED)
     * @param productId Filter by product ID
     * @param page Page number
     * @param size Page size
     * @param sortBy Sort field
     * @param sortDirection Sort direction (ASC, DESC)
     * @return Page of alerts
     */
    @GetMapping
    public ResponseEntity<?> getAlerts(
            @RequestParam(required = false) AlertType alertType,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(required = false) Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection) {

        try {
            AlertFilterRequest filterRequest = new AlertFilterRequest();
            filterRequest.setAlertType(alertType);
            filterRequest.setSeverity(severity);
            filterRequest.setStatus(status);
            filterRequest.setProductId(productId);
            filterRequest.setPage(page);
            filterRequest.setSize(size);
            filterRequest.setSortBy(sortBy);
            filterRequest.setSortDirection(sortDirection);

            Page<Alert> alertsPage = alertService.getAlerts(filterRequest);

            // Convert to response DTOs
            List<AlertResponse> alerts = alertsPage.getContent().stream()
                    .map(AlertResponse::fromEntity)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("alerts", alerts);
            response.put("currentPage", alertsPage.getNumber());
            response.put("totalItems", alertsPage.getTotalElements());
            response.put("totalPages", alertsPage.getTotalPages());
            response.put("success", true);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get alert by ID
     * 
     * @param alertId The alert ID
     * @return Alert details
     */
    @GetMapping("/{alertId}")
    public ResponseEntity<?> getAlertById(@PathVariable Long alertId) {
        try {
            Alert alert = alertService.getAlertById(alertId);

            if (alert == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Alert not found");
                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("alert", AlertResponse.fromEntity(alert));
            response.put("success", true);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get alerts for a specific product
     * 
     * @param productId The product ID
     * @return List of alerts for the product
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<?> getAlertsByProductId(@PathVariable Long productId) {
        try {
            List<Alert> alerts = alertService.getAlertsByProductId(productId);

            List<AlertResponse> alertResponses = alerts.stream()
                    .map(AlertResponse::fromEntity)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("alerts", alertResponses);
            response.put("count", alerts.size());
            response.put("success", true);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get active alerts for a specific product
     * 
     * @param productId The product ID
     * @return List of active alerts for the product
     */
    @GetMapping("/product/{productId}/active")
    public ResponseEntity<?> getActiveAlertsByProductId(@PathVariable Long productId) {
        try {
            List<Alert> alerts = alertService.getActiveAlertsByProductId(productId);

            List<AlertResponse> alertResponses = alerts.stream()
                    .map(AlertResponse::fromEntity)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("alerts", alertResponses);
            response.put("count", alerts.size());
            response.put("success", true);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Resolve an alert
     * 
     * @param alertId The alert ID to resolve
     * @return Success message
     */
    @PutMapping("/{alertId}/resolve")
    public ResponseEntity<?> resolveAlert(@PathVariable Long alertId) {
        try {
            Alert resolvedAlert = alertService.resolveAlert(alertId);

            if (resolvedAlert == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Alert not found");
                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Alert resolved successfully");
            response.put("alert", AlertResponse.fromEntity(resolvedAlert));
            response.put("success", true);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Resolve all alerts for a product
     * 
     * @param productId The product ID
     * @return Success message
     */
    @PutMapping("/product/{productId}/resolve-all")
    public ResponseEntity<?> resolveAllAlertsForProduct(@PathVariable Long productId) {
        try {
            alertService.resolveAllAlertsForProduct(productId);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "All alerts resolved successfully for product");
            response.put("success", true);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get alert statistics
     * 
     * @return Alert statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getAlertStats() {
        try {
            AlertStatsDto stats = alertService.getAlertStats();

            Map<String, Object> response = new HashMap<>();
            response.put("stats", stats);
            response.put("success", true);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get high severity alerts
     * 
     * @param limit Maximum number of alerts to return
     * @return List of high severity alerts
     */
    @GetMapping("/high-severity")
    public ResponseEntity<?> getHighSeverityAlerts(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Alert> alerts = alertService.getHighSeverityAlerts(limit);

            List<AlertResponse> alertResponses = alerts.stream()
                    .map(AlertResponse::fromEntity)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("alerts", alertResponses);
            response.put("count", alerts.size());
            response.put("success", true);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Manually trigger evaluation of all products for alerts
     * 
     * @return Success message
     */
    @PostMapping("/evaluate-all")
    public ResponseEntity<?> evaluateAllProducts() {
        try {
            alertService.evaluateAllProducts();

            Map<String, Object> response = new HashMap<>();
            response.put("message", "All products evaluated for alerts successfully");
            response.put("success", true);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Evaluate alerts for a specific product
     * 
     * @param productId The product ID
     * @return Success message
     */
    @PostMapping("/evaluate/product/{productId}")
    public ResponseEntity<?> evaluateProductAlerts(@PathVariable Long productId) {
        try {
            alertService.evaluateStockAlert(productId);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Product evaluated for alerts successfully");
            response.put("success", true);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }
}

