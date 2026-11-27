package com.inventra.auth.service;

import com.inventra.auth.entity.Alert;
import com.inventra.auth.entity.Alert.AlertType;
import com.inventra.auth.entity.Alert.Severity;
import com.inventra.auth.entity.User;
import com.inventra.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for logging alerts and sending email notifications
 */
@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    // Flag to enable/disable email notifications
    @Value("${alert.notifications.email.enabled:false}")
    private boolean emailNotificationsEnabled;

    // Admin email for notifications
    @Value("${alert.notifications.email.admin:admin@example.com}")
    private String adminEmail;

    /**
     * Send notification for a new alert
     * 
     * @param alert The alert to notify about
     */
    public void notifyNewAlert(Alert alert) {
        // Always log the alert
        logAlert(alert);

        // LOW_STOCK and OUT_OF_STOCK are mandatory email alerts.
        boolean isMandatoryStockAlert = alert.getAlertType() == AlertType.LOW_STOCK
                || alert.getAlertType() == AlertType.OUT_OF_STOCK;

        // For other alert types, honor configuration flag.
        if (isMandatoryStockAlert || emailNotificationsEnabled) {
            sendEmailNotification(alert);
        }
    }

    /**
     * Send notification for alert resolution
     * 
     * @param alert The resolved alert
     */
    public void notifyAlertResolved(Alert alert) {
        logger.info("ALERT RESOLVED - Alert ID: {}, Product: {}, Type: {}", 
                alert.getAlertId(), 
                alert.getProductName(), 
                alert.getAlertType());
    }

    /**
     * Log alert details to console/file
     * 
     * @param alert The alert to log
     */
    public void logAlert(Alert alert) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n================ NEW ALERT CREATED ================\n");
        sb.append("Alert ID: ").append(alert.getAlertId()).append("\n");
        sb.append("Product ID: ").append(alert.getProductId()).append("\n");
        sb.append("Product Name: ").append(alert.getProductName()).append("\n");
        sb.append("Alert Type: ").append(alert.getAlertType()).append("\n");
        sb.append("Severity: ").append(alert.getSeverity()).append("\n");
        sb.append("Message: ").append(alert.getMessage()).append("\n");
        sb.append("Current Stock: ").append(alert.getCurrentStock()).append("\n");
        sb.append("Minimum Threshold: ").append(alert.getMinimumThreshold()).append("\n");
        sb.append("Status: ").append(alert.getStatus()).append("\n");
        sb.append("Created Date: ").append(alert.getCreatedDate()).append("\n");
        sb.append("=====================================================\n");

        // Log based on severity
        switch (alert.getSeverity()) {
            case HIGH:
                logger.error(sb.toString());
                break;
            case MEDIUM:
                logger.warn(sb.toString());
                break;
            case LOW:
                logger.info(sb.toString());
                break;
        }
    }

    /**
     * Log summary of all active alerts
     * 
     * @param alerts The list of active alerts
     */
    public void logAlertSummary(java.util.List<Alert> alerts) {
        if (alerts == null || alerts.isEmpty()) {
            logger.info("No active alerts to summarize.");
            return;
        }

        long highCount = alerts.stream()
                .filter(a -> a.getSeverity() == Severity.HIGH)
                .count();
        long mediumCount = alerts.stream()
                .filter(a -> a.getSeverity() == Severity.MEDIUM)
                .count();
        long lowCount = alerts.stream()
                .filter(a -> a.getSeverity() == Severity.LOW)
                .count();
        long lowStockCount = alerts.stream()
                .filter(a -> a.getAlertType() == AlertType.LOW_STOCK)
                .count();
        long outOfStockCount = alerts.stream()
                .filter(a -> a.getAlertType() == AlertType.OUT_OF_STOCK)
                .count();
        long expiryCount = alerts.stream()
                .filter(a -> a.getAlertType() == AlertType.EXPIRY)
                .count();

        StringBuilder sb = new StringBuilder();
        sb.append("\n================ ALERT SUMMARY ================\n");
        sb.append("Total Active Alerts: ").append(alerts.size()).append("\n");
        sb.append("By Severity:\n");
        sb.append("  - HIGH: ").append(highCount).append("\n");
        sb.append("  - MEDIUM: ").append(mediumCount).append("\n");
        sb.append("  - LOW: ").append(lowCount).append("\n");
        sb.append("By Type:\n");
        sb.append("  - LOW_STOCK: ").append(lowStockCount).append("\n");
        sb.append("  - OUT_OF_STOCK: ").append(outOfStockCount).append("\n");
        sb.append("  - EXPIRY: ").append(expiryCount).append("\n");
        sb.append("================================================\n");

        logger.info(sb.toString());
    }

    /**
     * Send email notification for an alert
     * 
     * @param alert The alert to notify about
     */
    private void sendEmailNotification(Alert alert) {
        try {
            String subject = buildEmailSubject(alert);
            Map<String, List<String>> recipientsByRole = getVerifiedRecipientsByRole();

            int sentCount = 0;
            for (Map.Entry<String, List<String>> roleEntry : recipientsByRole.entrySet()) {
                String role = roleEntry.getKey();
                String roleBody = buildEmailBody(alert, role);
                for (String email : roleEntry.getValue()) {
                    emailService.sendSimpleMessage(email, subject, roleBody);
                    sentCount++;
                }
            }

            // Fallback to configured admin email if no recipients found.
            if (sentCount == 0 && adminEmail != null && !adminEmail.isBlank()) {
                emailService.sendSimpleMessage(adminEmail, subject, buildEmailBody(alert, "ADMIN"));
                sentCount = 1;
            }
            
            logger.info("Email notification sent for Alert ID: {} to {} recipient(s)", alert.getAlertId(), sentCount);
        } catch (Exception e) {
            logger.error("Failed to send email notification for Alert ID: {}. Error: {}", 
                    alert.getAlertId(), e.getMessage());
        }
    }

    private Map<String, List<String>> getVerifiedRecipientsByRole() {
        Map<String, List<String>> recipientsByRole = new LinkedHashMap<>();
        recipientsByRole.put("ADMIN", new ArrayList<>());
        recipientsByRole.put("MANAGER", new ArrayList<>());
        recipientsByRole.put("STAFF", new ArrayList<>());

        for (User user : userRepository.findByVerifiedTrue()) {
            if (user.getEmail() == null || user.getEmail().isBlank() || user.getRole() == null) {
                continue;
            }
            String role = user.getRole().trim().toUpperCase();
            if (recipientsByRole.containsKey(role)) {
                recipientsByRole.get(role).add(user.getEmail().trim());
            }
        }

        return recipientsByRole;
    }

    /**
     * Build email subject based on alert severity
     */
    private String buildEmailSubject(Alert alert) {
        String severityEmoji = switch (alert.getSeverity()) {
            case HIGH -> "🔴";
            case MEDIUM -> "🟡";
            case LOW -> "🟢";
        };

        return String.format("[INVENTRA %s] %s Alert: %s", 
                severityEmoji, 
                alert.getAlertType(), 
                alert.getProductName());
    }

    /**
     * Build email body with alert details
     */
    private String buildEmailBody(Alert alert, String role) {
        StringBuilder body = new StringBuilder();
        body.append("Dear ").append(role).append(" Team,\n\n");
        body.append("A new inventory alert has been generated:\n\n");
        body.append("Alert Details:\n");
        body.append("--------------\n");
        body.append("Alert ID: ").append(alert.getAlertId()).append("\n");
        body.append("Product Name: ").append(alert.getProductName()).append("\n");
        body.append("Alert Type: ").append(alert.getAlertType()).append("\n");
        body.append("Severity: ").append(alert.getSeverity()).append("\n");
        body.append("Message: ").append(alert.getMessage()).append("\n");
        body.append("Current Stock: ").append(alert.getCurrentStock()).append("\n");
        body.append("Minimum Threshold: ").append(alert.getMinimumThreshold()).append("\n");
        body.append("Status: ").append(alert.getStatus()).append("\n");
        body.append("Created: ").append(alert.getCreatedDate()).append("\n\n");
        body.append(buildRoleActionLine(role, alert.getAlertType()));
        body.append("\n\n");
        body.append("Best regards,\n");
        body.append("Inventra Alert System");

        return body.toString();
    }

    private String buildRoleActionLine(String role, AlertType alertType) {
        if (alertType == AlertType.OUT_OF_STOCK) {
            return switch (role) {
                case "ADMIN" -> "Action Required (ADMIN): Approve urgent procurement and monitor business impact.";
                case "MANAGER" -> "Action Required (MANAGER): Assign reorder task and track fulfillment ETA.";
                case "STAFF" -> "Action Required (STAFF): Stop issuing this item and inform walk-in/requesting users.";
                default -> "Action Required: Review and resolve this inventory issue immediately.";
            };
        }

        if (alertType == AlertType.LOW_STOCK) {
            return switch (role) {
                case "ADMIN" -> "Action Recommended (ADMIN): Review reorder budget and authorize replenishment if needed.";
                case "MANAGER" -> "Action Recommended (MANAGER): Plan replenishment before stock reaches zero.";
                case "STAFF" -> "Action Recommended (STAFF): Use available stock carefully and notify manager for reorder follow-up.";
                default -> "Action Recommended: Review this low stock product and plan restocking.";
            };
        }

        return "Please take appropriate action.";
    }

    /**
     * Check if email notifications are enabled
     */
    public boolean isEmailNotificationsEnabled() {
        return emailNotificationsEnabled;
    }

    /**
     * Set email notifications enabled flag
     */
    public void setEmailNotificationsEnabled(boolean enabled) {
        this.emailNotificationsEnabled = enabled;
    }
}

