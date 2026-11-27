package com.inventra.auth.controller;

import com.inventra.auth.dto.AlertResponse;
import com.inventra.auth.dto.AlertStatsDto;
import com.inventra.auth.dto.AlertFilterRequest;
import com.inventra.auth.entity.Alert;
import com.inventra.auth.entity.Supplier;
import com.inventra.auth.entity.Product;
import com.inventra.auth.entity.Transaction;
import com.inventra.auth.entity.User;
import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.repository.SupplierRepository;
import com.inventra.auth.repository.TransactionRepository;
import com.inventra.auth.repository.UserRepository;
import com.inventra.auth.service.AlertService;
import com.inventra.auth.service.ProductService;
import com.inventra.auth.service.SupplierService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for Manager dashboard and operations
 */
@Controller
@RequestMapping("/manager")
public class ManagerController {

    @Autowired
    private AlertService alertService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User getAuthorizedUser(HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!"MANAGER".equals(role) && !"ADMIN".equals(role))) {
            return null;
        }

        String username = (String) session.getAttribute("username");
        if (username == null) {
            return null;
        }

        return userRepository.findByUsername(username);
    }

    private ResponseEntity<Map<String, Object>> unauthorizedResponse() {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", "Unauthorized access");
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Manager dashboard page
     */
    @GetMapping("/dashboard")
    public String managerDashboard(Model model, HttpSession session) {
        User user = getAuthorizedUser(session);

        if (user == null) {
            return "redirect:/";
        }

        // Get dashboard metrics
        long totalProducts = productRepository.count();
        long totalSuppliers = supplierRepository.count();

        // Calculate total inventory value
        List<Product> allProducts = productRepository.findAll();
        BigDecimal totalInventoryValue = allProducts.stream()
                .map(p -> p.getPrice().multiply(new BigDecimal(p.getQuantity())))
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
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalSuppliers", totalSuppliers);
        model.addAttribute("totalInventoryValue", totalInventoryValue);
        model.addAttribute("alertStats", alertStats);
        model.addAttribute("recentAlerts", recentAlerts);

        return "manager-dashboard";
    }

    /**
     * Get manager dashboard data (JSON)
     */
    @GetMapping("/dashboard/data")
    @ResponseBody
    public ResponseEntity<?> getManagerDashboardData(HttpSession session) {
        // Check session role - MANAGER or ADMIN
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("MANAGER") && !role.equals("ADMIN"))) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            Map<String, Object> data = new HashMap<>();

            data.put("totalProducts", productRepository.count());
            data.put("totalSuppliers", supplierRepository.count());
                data.put("totalTransactions", transactionRepository.count());

            List<Product> allProducts = productRepository.findAll();
            BigDecimal totalInventoryValue = allProducts.stream()
                    .map(p -> p.getPrice().multiply(new BigDecimal(p.getQuantity() != null ? p.getQuantity() : 0)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            data.put("totalInventoryValue", totalInventoryValue);

            data.put("alertStats", alertService.getAlertStats());
            
            // Get staff count (users with STAFF role)
            List<User> staffUsers = userRepository.findAll().stream()
                .filter(u -> "STAFF".equals(u.getRole()))
                .collect(Collectors.toList());
            data.put("staffCount", staffUsers.size());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", data);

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
        // Check session role - MANAGER or ADMIN
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("MANAGER") && !role.equals("ADMIN"))) {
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
        model.addAttribute("alertStats", alertStats);
        model.addAttribute("alerts", alerts);

        return "manager-alerts";
    }

    /**
     * Manage products page (manager can manage products)
     */
    @GetMapping("/products")
    public String manageProducts(Model model, HttpSession session) {
        // Check session role - MANAGER or ADMIN
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("MANAGER") && !role.equals("ADMIN"))) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        return "manager-products";
    }

    /**
     * Manage suppliers page
     */
    @GetMapping("/suppliers")
    public String manageSuppliers(Model model, HttpSession session) {
        // Check session role - MANAGER or ADMIN
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("MANAGER") && !role.equals("ADMIN"))) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        return "manager-suppliers";
    }

    /**
     * View reports page
     */
    @GetMapping("/reports")
    public String viewReports(Model model, HttpSession session) {
        // Check session role - MANAGER or ADMIN
        String role = (String) session.getAttribute("userRole");
        if (role == null || (!role.equals("MANAGER") && !role.equals("ADMIN"))) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        return "manager-reports";
    }

    @GetMapping("/api/products")
    @ResponseBody
    public ResponseEntity<?> getManagerProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Product> products = productService.getAllProducts(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("products", products.getContent());
            response.put("currentPage", products.getNumber());
            response.put("totalItems", products.getTotalElements());
            response.put("totalPages", products.getTotalPages());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/api/products")
    @ResponseBody
    public ResponseEntity<?> addManagerProduct(@RequestBody Product product, HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            if (product.getSku() == null || product.getSku().isBlank()) {
                product.setSku("MGR-SKU-" + System.currentTimeMillis());
            }
            if (product.getMinStockLevel() == null) {
                product.setMinStockLevel(10);
            }
            if (product.getStockQuantity() == null) {
                product.setStockQuantity(0);
            }
            if (product.getStatus() == null || product.getStatus().isBlank()) {
                product.setStatus("ACTIVE");
            }

            Product saved = productService.addProduct(product);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product created successfully");
            response.put("product", saved);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/api/products/{id}")
    @ResponseBody
    public ResponseEntity<?> updateManagerProduct(@PathVariable Long id, @RequestBody Product product, HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            Product updated = productService.updateProduct(id, product);
            if (updated == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Product not found");
                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product updated successfully");
            response.put("product", updated);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/api/products/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteManagerProduct(@PathVariable Long id, HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            productService.deleteProduct(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product deleted successfully");
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/api/suppliers")
    @ResponseBody
    public ResponseEntity<?> getManagerSuppliers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Supplier> suppliers = supplierService.getAllSuppliers(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("suppliers", suppliers.getContent());
            response.put("currentPage", suppliers.getNumber());
            response.put("totalItems", suppliers.getTotalElements());
            response.put("totalPages", suppliers.getTotalPages());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/api/suppliers")
    @ResponseBody
    public ResponseEntity<?> addManagerSupplier(@RequestBody Supplier supplier, HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            if (supplier.getStatus() == null || supplier.getStatus().isBlank()) {
                supplier.setStatus("ACTIVE");
            }
            Supplier saved = supplierService.addSupplier(supplier);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier created successfully");
            response.put("supplier", saved);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/api/suppliers/{id}")
    @ResponseBody
    public ResponseEntity<?> updateManagerSupplier(@PathVariable Long id, @RequestBody Supplier supplier, HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            Supplier updated = supplierService.updateSupplier(id, supplier);
            if (updated == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Supplier not found");
                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier updated successfully");
            response.put("supplier", updated);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/api/suppliers/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteManagerSupplier(@PathVariable Long id, HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            supplierService.deleteSupplier(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier deleted successfully");
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/api/reports/summary")
    @ResponseBody
    public ResponseEntity<?> getManagerReportSummary(HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            long totalProducts = productRepository.count();
            long totalSuppliers = supplierRepository.count();
            long totalTransactions = transactionRepository.count();

            BigDecimal inventoryValue = productRepository.findAll().stream()
                    .map(p -> {
                        BigDecimal price = p.getUnitPrice() != null ? p.getUnitPrice() : BigDecimal.ZERO;
                        int qty = p.getStockQuantity() != null ? p.getStockQuantity() : 0;
                        return price.multiply(BigDecimal.valueOf(qty));
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalRevenue = transactionRepository.findAll().stream()
                    .map(t -> t.getAmount() != null ? t.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> summary = new HashMap<>();
            summary.put("totalProducts", totalProducts);
            summary.put("totalSuppliers", totalSuppliers);
            summary.put("totalTransactions", totalTransactions);
            summary.put("totalInventoryValue", inventoryValue);
            summary.put("totalRevenue", totalRevenue);
            summary.put("activeAlerts", alertService.getAlertStats().getActiveAlerts());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("summary", summary);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/api/reports/download")
    public ResponseEntity<?> downloadManagerReport(HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            StringBuilder csv = new StringBuilder();
            csv.append("Section,Metric,Value\n");

            long totalProducts = productRepository.count();
            long totalSuppliers = supplierRepository.count();
            long totalTransactions = transactionRepository.count();
            long activeAlerts = alertService.getAlertStats().getActiveAlerts();

            BigDecimal inventoryValue = productRepository.findAll().stream()
                    .map(p -> {
                        BigDecimal price = p.getUnitPrice() != null ? p.getUnitPrice() : BigDecimal.ZERO;
                        int qty = p.getStockQuantity() != null ? p.getStockQuantity() : 0;
                        return price.multiply(BigDecimal.valueOf(qty));
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalRevenue = transactionRepository.findAll().stream()
                    .map(t -> t.getAmount() != null ? t.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            csv.append("Overview,Total Products,").append(totalProducts).append("\n");
            csv.append("Overview,Total Suppliers,").append(totalSuppliers).append("\n");
            csv.append("Overview,Total Transactions,").append(totalTransactions).append("\n");
            csv.append("Overview,Active Alerts,").append(activeAlerts).append("\n");
            csv.append("Financial,Total Inventory Value,").append(inventoryValue).append("\n");
            csv.append("Financial,Total Revenue,").append(totalRevenue).append("\n");

            csv.append("\nProducts\n");
            csv.append("SKU,Name,Category,Stock,Min Level,Unit Price,Status\n");
            for (Product p : productRepository.findAll()) {
                csv.append(value(p.getSku())).append(",")
                        .append(value(p.getName())).append(",")
                        .append(value(p.getCategory())).append(",")
                        .append(value(String.valueOf(p.getStockQuantity()))).append(",")
                        .append(value(String.valueOf(p.getMinStockLevel()))).append(",")
                        .append(value(String.valueOf(p.getUnitPrice()))).append(",")
                        .append(value(p.getStatus())).append("\n");
            }

            csv.append("\nSuppliers\n");
            csv.append("Name,Email,Phone,City,Country,Status\n");
            for (Supplier s : supplierRepository.findAll()) {
                csv.append(value(s.getName())).append(",")
                        .append(value(s.getEmail())).append(",")
                        .append(value(s.getPhone())).append(",")
                        .append(value(s.getCity())).append(",")
                        .append(value(s.getCountry())).append(",")
                        .append(value(s.getStatus())).append("\n");
            }

            csv.append("\nTransactions\n");
            csv.append("Transaction ID,Customer,Type,Amount,Payment Method,Status,Created At\n");
            for (Transaction t : transactionRepository.findAll()) {
                csv.append(value(t.getTransactionId())).append(",")
                        .append(value(t.getCustomerName())).append(",")
                        .append(value(t.getTransactionType() != null ? t.getTransactionType().name() : "")).append(",")
                        .append(value(String.valueOf(t.getAmount()))).append(",")
                        .append(value(t.getPaymentMethod())).append(",")
                        .append(value(t.getStatus())).append(",")
                        .append(value(String.valueOf(t.getCreatedAt()))).append("\n");
            }

            String filename = "manager-report-" + System.currentTimeMillis() + ".csv";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .body(csv.toString());
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/api/alerts")
    @ResponseBody
    public ResponseEntity<?> getManagerAlerts(
            @RequestParam(required = false) Alert.AlertType alertType,
            @RequestParam(required = false) Alert.Severity severity,
            @RequestParam(required = false) Alert.AlertStatus status,
            @RequestParam(required = false) Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            AlertFilterRequest filterRequest = new AlertFilterRequest();
            filterRequest.setAlertType(alertType);
            filterRequest.setSeverity(severity);
            filterRequest.setStatus(status);
            filterRequest.setProductId(productId);
            filterRequest.setPage(page);
            filterRequest.setSize(size);
            filterRequest.setSortBy("createdDate");
            filterRequest.setSortDirection("DESC");

            Page<Alert> alertPage = alertService.getAlerts(filterRequest);
            List<AlertResponse> alerts = alertPage.getContent().stream()
                    .map(AlertResponse::fromEntity)
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("alerts", alerts);
            response.put("currentPage", alertPage.getNumber());
            response.put("totalItems", alertPage.getTotalElements());
            response.put("totalPages", alertPage.getTotalPages());
            response.put("stats", alertService.getAlertStats());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/api/alerts/{alertId}/resolve")
    @ResponseBody
    public ResponseEntity<?> resolveManagerAlert(@PathVariable Long alertId, HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            Alert resolved = alertService.resolveAlert(alertId);
            if (resolved == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Alert not found");
                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Alert resolved successfully");
            response.put("alert", AlertResponse.fromEntity(resolved));
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/api/profile")
    @ResponseBody
    public ResponseEntity<?> getManagerProfile(HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        Map<String, Object> profile = new HashMap<>();
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("email", user.getEmail());
        profile.put("role", user.getRole());
        profile.put("verified", user.isVerified());
        profile.put("managedProducts", productRepository.count());
        profile.put("managedSuppliers", supplierRepository.count());
        profile.put("activeAlerts", alertService.getAlertStats().getActiveAlerts());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("profile", profile);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/api/profile")
    @ResponseBody
    public ResponseEntity<?> updateManagerProfile(@RequestBody Map<String, String> payload, HttpSession session) {
        User user = getAuthorizedUser(session);
        if (user == null) {
            return unauthorizedResponse();
        }

        try {
            String newUsername = payload.get("username");
            String newEmail = payload.get("email");
            String currentPassword = payload.get("currentPassword");
            String newPassword = payload.get("newPassword");

            if (newUsername == null || newUsername.trim().isEmpty() || newEmail == null || newEmail.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Username and email are required");
                return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
            }

            User existingUsername = userRepository.findByUsername(newUsername.trim());
            if (existingUsername != null && !existingUsername.getId().equals(user.getId())) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Username already in use");
                return new ResponseEntity<>(error, HttpStatus.CONFLICT);
            }

            User existingEmail = userRepository.findByEmail(newEmail.trim());
            if (existingEmail != null && !existingEmail.getId().equals(user.getId())) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Email already in use");
                return new ResponseEntity<>(error, HttpStatus.CONFLICT);
            }

            if (newPassword != null && !newPassword.trim().isEmpty()) {
                if (currentPassword == null || currentPassword.isEmpty()) {
                    Map<String, Object> error = new HashMap<>();
                    error.put("success", false);
                    error.put("error", "Current password is required to set a new password");
                    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
                }
                if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                    Map<String, Object> error = new HashMap<>();
                    error.put("success", false);
                    error.put("error", "Current password is incorrect");
                    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
                }
                if (newPassword.length() < 8) {
                    Map<String, Object> error = new HashMap<>();
                    error.put("success", false);
                    error.put("error", "New password must be at least 8 characters long");
                    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
                }
                user.setPassword(passwordEncoder.encode(newPassword));
            }

            user.setUsername(newUsername.trim());
            user.setEmail(newEmail.trim());
            userRepository.save(user);

            session.setAttribute("username", user.getUsername());
            session.setAttribute("userEmail", user.getEmail());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Profile updated successfully");
            response.put("profile", Map.of(
                    "username", user.getUsername(),
                    "email", user.getEmail(),
                    "role", user.getRole()
            ));
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    private String value(String raw) {
        if (raw == null) {
            return "";
        }
        String escaped = raw.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}

