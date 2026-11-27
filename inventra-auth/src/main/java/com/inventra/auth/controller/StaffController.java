package com.inventra.auth.controller;

import com.inventra.auth.dto.AlertResponse;
import com.inventra.auth.dto.AlertStatsDto;
import com.inventra.auth.entity.Alert;
import com.inventra.auth.entity.Product;
import com.inventra.auth.entity.User;
import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.repository.UserRepository;
import com.inventra.auth.service.AlertService;
import com.inventra.auth.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for Staff dashboard and operations
 */
@Controller
@RequestMapping("/staff")
public class StaffController {

    @Autowired
    private AlertService alertService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductService productService;

    /**
     * Staff dashboard page
     */
    @GetMapping("/dashboard")
    public String staffDashboard(Model model, HttpSession session) {
        // Check session role - STAFF or higher
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        // Get dashboard metrics
        long totalProducts = productRepository.count();

        // Calculate total inventory value
        List<Product> allProducts = productRepository.findAll();
        BigDecimal totalInventoryValue = allProducts.stream()
                .map(p -> {
                    BigDecimal price = p.getUnitPrice() != null ? p.getUnitPrice() : BigDecimal.ZERO;
                    Integer qty = p.getStockQuantity() != null ? p.getStockQuantity() : 0;
                    return price.multiply(new BigDecimal(qty));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Get alert stats
        AlertStatsDto alertStats = alertService.getAlertStats();

        // Get recent high severity alerts
        List<Alert> highSeverityAlerts = alertService.getHighSeverityAlerts(5);
        List<AlertResponse> recentAlerts = highSeverityAlerts.stream()
                .map(AlertResponse::fromEntity)
                .collect(Collectors.toList());

        // Add data to model
        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("userRole", user.getRole());
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalInventoryValue", totalInventoryValue);
        model.addAttribute("alertStats", alertStats);
        model.addAttribute("recentAlerts", recentAlerts);

        return "staff-dashboard";
    }

    /**
     * Get staff dashboard data (JSON)
     */
    @GetMapping("/dashboard/data")
    @ResponseBody
    public ResponseEntity<?> getStaffDashboardData(HttpSession session) {
        // Check session role - STAFF or higher
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            Map<String, Object> data = new HashMap<>();

            data.put("totalProducts", productRepository.count());

            List<Product> allProducts = productRepository.findAll();
            BigDecimal totalInventoryValue = allProducts.stream()
                    .map(p -> {
                        BigDecimal price = p.getUnitPrice() != null ? p.getUnitPrice() : BigDecimal.ZERO;
                        Integer qty = p.getStockQuantity() != null ? p.getStockQuantity() : 0;
                        return price.multiply(new BigDecimal(qty));
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            data.put("totalInventoryValue", totalInventoryValue);

            // Get low stock count
            List<Product> lowStockProducts = allProducts.stream()
                .filter(p -> p.getStockQuantity() != null && p.getMinStockLevel() != null 
                    && p.getStockQuantity() <= p.getMinStockLevel())
                .collect(Collectors.toList());
            data.put("lowStockCount", lowStockProducts.size());

            List<Product> outOfStockProducts = allProducts.stream()
                    .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() <= 0)
                    .collect(Collectors.toList());
            data.put("outOfStockCount", outOfStockProducts.size());
            
            // Get today's transactions (placeholder - would need TransactionRepository)
            data.put("todayTransactions", 0);

            data.put("alertStats", alertService.getAlertStats());

            long activeAlerts = alertService.getAlertStats().getActiveAlerts();
            data.put("activeAlerts", activeAlerts);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", data);

            // Backward-compatible top-level fields for existing templates
            response.put("totalProducts", data.get("totalProducts"));
            response.put("lowStockCount", data.get("lowStockCount"));
            response.put("outOfStockCount", data.get("outOfStockCount"));
            response.put("activeAlerts", data.get("activeAlerts"));

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * View alerts page
     */
    @GetMapping("/alerts")
    public String viewAlerts(Model model, HttpSession session) {
        // Check session role - STAFF or higher
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        AlertStatsDto alertStats = alertService.getAlertStats();
        List<Alert> highSeverityAlerts = alertService.getHighSeverityAlerts(10);
        List<AlertResponse> alerts = highSeverityAlerts.stream()
                .map(AlertResponse::fromEntity)
                .collect(Collectors.toList());

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("userRole", user.getRole());
        model.addAttribute("alertStats", alertStats);
        model.addAttribute("alerts", alerts);

        return "staff-alerts";
    }

    /**
     * Update stock page
     */
    @GetMapping("/stock")
    public String updateStock(Model model, HttpSession session) {
        // Check session role - STAFF or higher
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("userRole", user.getRole());
        return "staff-stock";
    }

    /**
     * View products page (read-only for staff)
     */
    @GetMapping("/products")
    public String viewProducts(Model model, HttpSession session) {
        // Check session role - STAFF or higher
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("userRole", user.getRole());
        return "staff-products";
    }

    /**
     * Update product stock (API endpoint)
     * Staff can update stock but not manage products fully
     */
    @PutMapping("/product/{id}/stock")
    @ResponseBody
    public ResponseEntity<?> updateProductStock(
            @PathVariable Long id,
            @RequestParam Integer quantity,
            HttpSession session) {

        // Check session role - STAFF or higher
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            Product product = productRepository.findById(id).orElse(null);

            if (product == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Product not found");
                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
            }

            // Update quantity
            product.setStockQuantity(quantity);
            productRepository.save(product);

            // Evaluate alerts based on new stock
            alertService.evaluateStockAlert(product);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock updated successfully");
            response.put("product", product);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Quick stock update endpoint used by staff dashboard.
     */
    @PostMapping("/products/{id}/update-quantity")
    @ResponseBody
    public ResponseEntity<?> updateQuantity(
            @PathVariable Long id,
            @RequestParam Integer quantity,
            HttpSession session) {

        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            Product updatedProduct = productService.updateStock(id, quantity);
            if (updatedProduct == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Product not found");
                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock updated successfully");
            response.put("product", updatedProduct);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Add stock for a product.
     */
    @PutMapping("/products/{id}/add-stock/{quantity}")
    @ResponseBody
    public ResponseEntity<?> addStock(
            @PathVariable Long id,
            @PathVariable Integer quantity,
            HttpSession session) {

        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            String performedBy = (String) session.getAttribute("username");
            Product updatedProduct = productService.stockIn(id, quantity, "Stock added by staff", performedBy);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock added successfully");
            response.put("product", updatedProduct);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Reduce stock for a product.
     */
    @PutMapping("/products/{id}/reduce-stock/{quantity}")
    @ResponseBody
    public ResponseEntity<?> reduceStock(
            @PathVariable Long id,
            @PathVariable Integer quantity,
            HttpSession session) {

        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            String performedBy = (String) session.getAttribute("username");
            Product updatedProduct = productService.stockOut(id, quantity, "Stock reduced by staff", performedBy);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock reduced successfully");
            response.put("product", updatedProduct);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Staff products API.
     */
    @GetMapping("/api/products")
    @ResponseBody
    public ResponseEntity<?> getStaffProducts(HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            List<Product> products = productService.getAllProductsList();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("products", products);
            response.put("count", products.size());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Staff alerts API.
     */
    @GetMapping("/api/alerts")
    @ResponseBody
    public ResponseEntity<?> getStaffAlerts(
            @RequestParam(defaultValue = "ACTIVE") String status,
            @RequestParam(defaultValue = "50") int size,
            HttpSession session) {

        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("STAFF") && !role.equals("MANAGER") && !role.equals("ADMIN"))) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            List<Alert> alerts = alertService.getAllAlerts(Math.max(size, 1));
            if ("ACTIVE".equalsIgnoreCase(status)) {
                alerts = alerts.stream()
                        .filter(a -> a.getStatus() == Alert.AlertStatus.ACTIVE)
                        .collect(Collectors.toList());
            } else if ("RESOLVED".equalsIgnoreCase(status)) {
                alerts = alerts.stream()
                        .filter(a -> a.getStatus() == Alert.AlertStatus.RESOLVED)
                        .collect(Collectors.toList());
            }

            List<AlertResponse> alertResponses = alerts.stream()
                    .map(AlertResponse::fromEntity)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alerts", alertResponses);
            response.put("count", alertResponses.size());
            response.put("status", status.toUpperCase());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Current staff profile details for header/profile dropdown.
     */
    @GetMapping("/profile")
    @ResponseBody
    public ResponseEntity<?> getStaffProfile(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Not authenticated");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        User user = userRepository.findByUsername(username);
        if (user == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "User not found");
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("role", user.getRole());
        response.put("verified", user.isVerified());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}

