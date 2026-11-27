package com.inventra.auth.service;

import com.inventra.auth.entity.Alert;
import com.inventra.auth.entity.Alert.AlertStatus;
import com.inventra.auth.entity.Alert.AlertType;
import com.inventra.auth.entity.Alert.Severity;
import com.inventra.auth.entity.Product;
import com.inventra.auth.entity.User;
import com.inventra.auth.repository.AlertRepository;
import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Scheduled service for checking product stock levels and sending alerts
 * Runs every 4 hours to monitor low stock and out of stock products
 */
@Service
@EnableScheduling
public class StockAlertScheduler {

    private static final Logger logger = LoggerFactory.getLogger(StockAlertScheduler.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Value("${alert.notifications.email.enabled:false}")
    private boolean emailNotificationsEnabled;

    @Value("${alert.notifications.email.admin:admin@example.com}")
    private String adminEmail;

    /**
     * Scheduled task to check stock levels every 4 hours
     * Runs at 00:00, 04:00, 08:00, 12:00, 16:00, 20:00 (6 times a day)
     */
    @Scheduled(fixedDelay = 14400000, initialDelay = 300000) // 4 hours = 14400000 ms, 5 min initial delay
    @Transactional
    public void checkStockLevelsEveryFourHours() {
        logger.info("=== Starting scheduled stock level check at {} ===", LocalDateTime.now());
        
        try {
            // Get all active products
            List<Product> allProducts = productRepository.findAll();
            
            int lowStockCount = 0;
            int outOfStockCount = 0;
            StringBuilder emailBodyBuilder = new StringBuilder();
            emailBodyBuilder.append("STOCK ALERT REPORT\n");
            emailBodyBuilder.append("Generated: ").append(LocalDateTime.now()).append("\n");
            emailBodyBuilder.append("=".repeat(80)).append("\n\n");

            for (Product product : allProducts) {
                if (product.getStockQuantity() == 0) {
                    // Product is OUT OF STOCK
                    handleOutOfStockAlert(product);
                    outOfStockCount++;
                    emailBodyBuilder.append("OUT OF STOCK: [").append(product.getSku()).append("] ")
                            .append(product.getName()).append("\n");
                    emailBodyBuilder.append("  Category: ").append(product.getCategory()).append("\n");
                    emailBodyBuilder.append("  Current Stock: ").append(product.getStockQuantity()).append("\n\n");

                } else if (product.getStockQuantity() < 10 && product.getStockQuantity() > 0) {
                    // Product stock is LOW (less than 10 but not 0)
                    handleLowStockAlert(product);
                    lowStockCount++;
                    emailBodyBuilder.append("LOW STOCK: [").append(product.getSku()).append("] ")
                            .append(product.getName()).append("\n");
                    emailBodyBuilder.append("  Category: ").append(product.getCategory()).append("\n");
                    emailBodyBuilder.append("  Current Stock: ").append(product.getStockQuantity()).append("\n");
                    emailBodyBuilder.append("  Minimum Threshold: ").append(product.getMinStockLevel()).append("\n\n");
                }
            }

            // Add summary
            emailBodyBuilder.append("=".repeat(80)).append("\n");
            emailBodyBuilder.append("SUMMARY:\n");
            emailBodyBuilder.append("Total Products Checked: ").append(allProducts.size()).append("\n");
            emailBodyBuilder.append("Out of Stock Products: ").append(outOfStockCount).append("\n");
            emailBodyBuilder.append("Low Stock Products: ").append(lowStockCount).append("\n");
            emailBodyBuilder.append("Total Alert Products: ").append(outOfStockCount + lowStockCount).append("\n");

            logger.info("Stock check completed - Out of Stock: {}, Low Stock: {}", outOfStockCount, lowStockCount);

            // Mandatory consolidated report when low/out stock exists.
            if ((outOfStockCount + lowStockCount) > 0) {
                sendStockAlertReport(emailBodyBuilder.toString(), outOfStockCount, lowStockCount);
            }

        } catch (Exception e) {
            logger.error("Error during scheduled stock level check", e);
        }
    }

    /**
     * Handle out of stock alert - create alert and send email
     */
    @Transactional
    private void handleOutOfStockAlert(Product product) {
        // Check if an active out of stock alert already exists
        boolean alertExists = alertRepository.existsByProductIdAndAlertTypeAndStatus(
                product.getProductId(), AlertType.OUT_OF_STOCK, AlertStatus.ACTIVE);

        if (!alertExists) {
            // Create new out of stock alert
            Alert alert = new Alert();
            alert.setProductId(product.getProductId());
            alert.setProductName(product.getName());
            alert.setAlertType(AlertType.OUT_OF_STOCK);
            alert.setSeverity(Severity.HIGH);
            alert.setMessage("Product '" + product.getName() + "' (SKU: " + product.getSku() + ") is OUT OF STOCK. " +
                    "Immediate reorder required.");
            alert.setStatus(AlertStatus.ACTIVE);
            alert.setCurrentStock(product.getStockQuantity());
            alert.setMinimumThreshold(product.getMinStockLevel());

            alertRepository.save(alert);
            logger.warn("OUT OF STOCK alert created for product: {} (SKU: {})", product.getName(), product.getSku());

            // Out-of-stock emails are mandatory.
            sendOutOfStockEmail(product);
        }
    }

    /**
     * Handle low stock alert - create alert and send email
     */
    @Transactional
    private void handleLowStockAlert(Product product) {
        // Check if an active low stock alert already exists
        boolean alertExists = alertRepository.existsByProductIdAndAlertTypeAndStatus(
                product.getProductId(), AlertType.LOW_STOCK, AlertStatus.ACTIVE);

        if (!alertExists) {
            // Create new low stock alert
            Alert alert = new Alert();
            alert.setProductId(product.getProductId());
            alert.setProductName(product.getName());
            alert.setAlertType(AlertType.LOW_STOCK);
            alert.setSeverity(Severity.MEDIUM);
            alert.setMessage("Product '" + product.getName() + "' (SKU: " + product.getSku() + ") has LOW STOCK. " +
                    "Current Stock: " + product.getStockQuantity() + ", Threshold: " + product.getMinStockLevel());
            alert.setStatus(AlertStatus.ACTIVE);
            alert.setCurrentStock(product.getStockQuantity());
            alert.setMinimumThreshold(product.getMinStockLevel());

            alertRepository.save(alert);
            logger.warn("LOW STOCK alert created for product: {} (SKU: {}), Current: {}", 
                    product.getName(), product.getSku(), product.getStockQuantity());

            // Low-stock emails are mandatory.
            sendLowStockEmail(product);
        }
    }

    /**
     * Send out of stock email notification
     */
    private void sendOutOfStockEmail(Product product) {
        try {
            String subject = "🚨 OUT OF STOCK ALERT - " + product.getSku();
            Map<String, List<String>> recipientsByRole = getVerifiedRecipientsByRole();
            int sentCount = 0;

            for (Map.Entry<String, List<String>> roleEntry : recipientsByRole.entrySet()) {
                String roleBody = buildOutOfStockEmailBody(product, roleEntry.getKey());
                for (String recipient : roleEntry.getValue()) {
                    emailService.sendSimpleMessage(recipient, subject, roleBody);
                    sentCount++;
                }
            }

            if (sentCount == 0 && adminEmail != null && !adminEmail.isBlank()) {
                emailService.sendSimpleMessage(adminEmail, subject, buildOutOfStockEmailBody(product, "ADMIN"));
                sentCount = 1;
            }

            logger.info("Out of stock email sent for product: {} to {} recipient(s)", product.getName(), sentCount);
        } catch (Exception e) {
            logger.error("Failed to send out of stock email for product: " + product.getName(), e);
        }
    }

    /**
     * Send low stock email notification
     */
    private void sendLowStockEmail(Product product) {
        try {
            String subject = "⚠️ LOW STOCK ALERT - " + product.getSku();
            Map<String, List<String>> recipientsByRole = getVerifiedRecipientsByRole();
            int sentCount = 0;

            for (Map.Entry<String, List<String>> roleEntry : recipientsByRole.entrySet()) {
                String roleBody = buildLowStockEmailBody(product, roleEntry.getKey());
                for (String recipient : roleEntry.getValue()) {
                    emailService.sendSimpleMessage(recipient, subject, roleBody);
                    sentCount++;
                }
            }

            if (sentCount == 0 && adminEmail != null && !adminEmail.isBlank()) {
                emailService.sendSimpleMessage(adminEmail, subject, buildLowStockEmailBody(product, "ADMIN"));
                sentCount = 1;
            }

            logger.info("Low stock email sent for product: {} to {} recipient(s)", product.getName(), sentCount);
        } catch (Exception e) {
            logger.error("Failed to send low stock email for product: " + product.getName(), e);
        }
    }

    /**
     * Send consolidated stock alert report email
     */
    private void sendStockAlertReport(String reportBody, int outOfStockCount, int lowStockCount) {
        try {
            String subject = "📊 INVENTRA SYSTEM - STOCK ALERT REPORT";
            Map<String, List<String>> recipientsByRole = getVerifiedRecipientsByRole();
            int sentCount = 0;

            for (Map.Entry<String, List<String>> roleEntry : recipientsByRole.entrySet()) {
                String roleBody = buildRoleBasedReportBody(roleEntry.getKey(), reportBody, outOfStockCount, lowStockCount);
                for (String recipient : roleEntry.getValue()) {
                    emailService.sendSimpleMessage(recipient, subject, roleBody);
                    sentCount++;
                }
            }

            if (sentCount == 0 && adminEmail != null && !adminEmail.isBlank()) {
                emailService.sendSimpleMessage(adminEmail, subject,
                        buildRoleBasedReportBody("ADMIN", reportBody, outOfStockCount, lowStockCount));
                sentCount = 1;
            }

            logger.info("Stock alert report email sent successfully to {} recipient(s)", sentCount);
        } catch (Exception e) {
            logger.error("Failed to send stock alert report email", e);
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

    private String buildRoleBasedReportBody(String role, String reportBody, int outOfStockCount, int lowStockCount) {
        StringBuilder body = new StringBuilder();
        body.append("Hello ").append(role).append(" Team,\n\n");
        body.append("Mandatory inventory stock alert report generated.\n");
        body.append("Out of Stock Items: ").append(outOfStockCount).append("\n");
        body.append("Low Stock Items: ").append(lowStockCount).append("\n\n");
        body.append(getRoleReportAction(role, outOfStockCount, lowStockCount)).append("\n\n");
        body.append(reportBody).append("\n\n");
        body.append("Regards,\nInventra System");
        return body.toString();
    }

    private String getRoleReportAction(String role, int outOfStockCount, int lowStockCount) {
        if ("ADMIN".equals(role)) {
            return "Admin Action: Approve purchasing and monitor inventory risk immediately.";
        }
        if ("MANAGER".equals(role)) {
            return "Manager Action: Assign procurement and track replenishment progress for all flagged items.";
        }
        if ("STAFF".equals(role)) {
            return "Staff Action: Limit issue quantities and notify manager when flagged stock is requested.";
        }
        return "Action: Review the stock report and coordinate restocking steps.";
    }

    /**
     * Build out of stock email body
     */
    private String buildOutOfStockEmailBody(Product product, String role) {
        return "Hello " + role + " Team,\n\n" +
                "CRITICAL ALERT: Product Out of Stock\n\n" +
                "Product Details:\n" +
                "  Name: " + product.getName() + "\n" +
                "  SKU: " + product.getSku() + "\n" +
                "  Category: " + product.getCategory() + "\n" +
                "  Current Stock: " + product.getStockQuantity() + " units\n" +
                "  Unit Price: $" + product.getUnitPrice() + "\n" +
                "  Description: " + (product.getDescription() != null ? product.getDescription() : "N/A") + "\n\n" +
                "Status: OUT OF STOCK - Immediate Action Required\n\n" +
                getOutOfStockActionByRole(role) + "\n\n" +
                "Alert Generated: " + LocalDateTime.now() + "\n" +
                "System: Inventra Inventory Management\n\n" +
                "Regards,\n" +
                "Inventra System";
    }

    /**
     * Build low stock email body
     */
    private String buildLowStockEmailBody(Product product, String role) {
        return "Hello " + role + " Team,\n\n" +
                "WARNING: Product Low Stock\n\n" +
                "Product Details:\n" +
                "  Name: " + product.getName() + "\n" +
                "  SKU: " + product.getSku() + "\n" +
                "  Category: " + product.getCategory() + "\n" +
                "  Current Stock: " + product.getStockQuantity() + " units\n" +
                "  Minimum Threshold: " + product.getMinStockLevel() + " units\n" +
                "  Unit Price: $" + product.getUnitPrice() + "\n" +
                "  Description: " + (product.getDescription() != null ? product.getDescription() : "N/A") + "\n\n" +
                "Status: BELOW MINIMUM THRESHOLD\n\n" +
                getLowStockActionByRole(role) + "\n\n" +
                "Alert Generated: " + LocalDateTime.now() + "\n" +
                "System: Inventra Inventory Management\n\n" +
                "Regards,\n" +
                "Inventra System";
    }

    private String getOutOfStockActionByRole(String role) {
        if ("ADMIN".equals(role)) {
            return "Admin Action: Approve urgent procurement and review service impact.";
        }
        if ("MANAGER".equals(role)) {
            return "Manager Action: Create immediate purchase request and assign follow-up.";
        }
        if ("STAFF".equals(role)) {
            return "Staff Action: Stop issuing this item and inform manager immediately.";
        }
        return "Action Required: Reorder this product immediately.";
    }

    private String getLowStockActionByRole(String role) {
        if ("ADMIN".equals(role)) {
            return "Admin Recommendation: Review reorder budget and approve replenishment.";
        }
        if ("MANAGER".equals(role)) {
            return "Manager Recommendation: Schedule replenishment before stock reaches zero.";
        }
        if ("STAFF".equals(role)) {
            return "Staff Recommendation: Use remaining units carefully and notify manager on demand spikes.";
        }
        return "Recommendation: Plan replenishment to avoid out-of-stock situation.";
    }
}
