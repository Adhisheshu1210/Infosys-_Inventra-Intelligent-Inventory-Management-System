package com.inventra.auth.repository;

import com.inventra.auth.entity.Alert;
import com.inventra.auth.entity.Alert.AlertStatus;
import com.inventra.auth.entity.Alert.AlertType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    // Find all alerts with pagination
    Page<Alert> findAll(Pageable pageable);

    // Find alerts by status
    Page<Alert> findByStatus(AlertStatus status, Pageable pageable);

    // Find alerts by product ID
    List<Alert> findByProductId(Long productId);

    // Find active alerts for a specific product
    List<Alert> findByProductIdAndStatus(Long productId, AlertStatus status);

    // Check if an active alert already exists for a product and alert type
    boolean existsByProductIdAndAlertTypeAndStatus(Long productId, AlertType alertType, AlertStatus status);

    // Find active alerts for a product and alert type
    @Query("SELECT a FROM Alert a WHERE a.productId = :productId AND a.alertType = :alertType AND a.status = :status")
    List<Alert> findActiveAlertByProductAndType(
            @Param("productId") Long productId,
            @Param("alertType") AlertType alertType,
            @Param("alertStatus") AlertStatus status);

    // Count alerts by status
    long countByStatus(AlertStatus status);

    // Find alerts filtered by multiple criteria
    @Query("SELECT a FROM Alert a WHERE " +
            "(:alertType IS NULL OR a.alertType = :alertType) AND " +
            "(:severity IS NULL OR a.severity = :severity) AND " +
            "(:status IS NULL OR a.status = :status) AND " +
            "(:productId IS NULL OR a.productId = :productId)")
    Page<Alert> findAlertsWithFilters(
            @Param("alertType") AlertType alertType,
            @Param("severity") Alert.Severity severity,
            @Param("status") AlertStatus status,
            @Param("productId") Long productId,
            Pageable pageable);

    // Get alerts ordered by created date (most recent first)
    Page<Alert> findAllByOrderByCreatedDateDesc(Pageable pageable);

    // Find high severity active alerts
    @Query("SELECT a FROM Alert a WHERE a.severity = 'HIGH' AND a.status = 'ACTIVE' ORDER BY a.createdDate DESC")
    List<Alert> findHighSeverityActiveAlerts(Pageable pageable);
}

