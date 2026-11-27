package com.inventra.auth.controller;

import com.inventra.auth.dto.AlertResponse;
import com.inventra.auth.dto.AlertStatsDto;
import com.inventra.auth.entity.Alert;
import com.inventra.auth.entity.Product;
import com.inventra.auth.entity.Supplier;
import com.inventra.auth.entity.Transaction;
import com.inventra.auth.entity.User;
import com.inventra.auth.repository.TransactionRepository;
import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.repository.SupplierRepository;
import com.inventra.auth.repository.UserRepository;
import com.inventra.auth.service.AlertService;
import com.inventra.auth.service.ProductService;
import com.inventra.auth.service.TransactionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Collectors;

/**
 * Controller for Admin dashboard and operations
 * Session role check: ADMIN
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AlertService alertService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Helper method to check session
     */
    private boolean isAdminSession(HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        return role != null && role.equals("ADMIN");
    }

    /**
     * Admin dashboard page - GET /admin/dashboard
     */
    @GetMapping("/dashboard")
    public String adminDashboard(Model model, HttpSession session) {
        if (!isAdminSession(session)) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        // Get dashboard metrics
        long totalProducts = productRepository.count();
        long totalSuppliers = supplierRepository.count();
        long totalUsers = userRepository.count();

        // Calculate total inventory value using correct field names
        List<Product> allProducts = productRepository.findAll();
        BigDecimal totalInventoryValue = allProducts.stream()
                .map(p -> p.getUnitPrice().multiply(new BigDecimal(p.getStockQuantity() != null ? p.getStockQuantity() : 0)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Get alert stats
        AlertStatsDto alertStats = alertService.getAlertStats();

        // Get recent alerts
        List<Alert> recentAlerts = alertService.getRecentAlerts(10);
        List<AlertResponse> alertResponses = recentAlerts.stream()
                .map(AlertResponse::fromEntity)
                .collect(Collectors.toList());

        // Add data to model
        model.addAttribute("user", user);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalSuppliers", totalSuppliers);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalInventoryValue", totalInventoryValue);
        model.addAttribute("alertStats", alertStats);
        model.addAttribute("recentAlerts", alertResponses);

        return "admin-dashboard";
    }

    /**
     * Get admin dashboard data (JSON) - GET /admin/dashboard/data
     */
    @GetMapping("/dashboard/data")
    @ResponseBody
    public ResponseEntity<?> getAdminDashboardData(HttpSession session) {
        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            Map<String, Object> data = new HashMap<>();

            data.put("totalProducts", productRepository.count());
            data.put("totalSuppliers", supplierRepository.count());
            data.put("totalUsers", userRepository.count());
            data.put("totalTransactions", transactionService.getStockInCount() + transactionService.getStockOutCount());
            data.put("totalStockMovements", transactionService.getStockInCount() + transactionService.getStockOutCount());

            List<Product> allProducts = productRepository.findAll();
            BigDecimal totalInventoryValue = allProducts.stream()
                    .map(p -> p.getUnitPrice().multiply(new BigDecimal(p.getStockQuantity() != null ? p.getStockQuantity() : 0)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            data.put("totalInventoryValue", totalInventoryValue);

            data.put("alertStats", alertService.getAlertStats());

            // Low stock and out of stock counts
            data.put("lowStockProducts", productService.getLowStockProducts(org.springframework.data.domain.PageRequest.of(0, 1000)).size());
            data.put("outOfStockProducts", productService.getOutOfStockProducts().size());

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
     * Get current admin profile details (JSON) - GET /admin/api/profile
     */
    @GetMapping("/api/profile")
    @ResponseBody
    public ResponseEntity<?> getAdminProfile(HttpSession session) {
        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            String username = (String) session.getAttribute("username");
            User user = userRepository.findByUsername(username);

            if (user == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "User profile not found");
                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
            }

            Map<String, Object> profile = new HashMap<>();
            profile.put("id", user.getId());
            profile.put("username", user.getUsername());
            profile.put("email", user.getEmail());
            profile.put("role", user.getRole());
            profile.put("verified", user.isVerified());

            Map<String, Object> metrics = new HashMap<>();
            metrics.put("totalProducts", productRepository.count());
            metrics.put("totalSuppliers", supplierRepository.count());
            metrics.put("totalUsers", userRepository.count());
            metrics.put("totalTransactions", transactionService.getTotalTransactionCount());
            metrics.put("activeAlerts", alertService.getAlertStats().getActiveAlerts());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("profile", profile);
            response.put("metrics", metrics);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Update current admin profile - PUT /admin/api/profile
     */
    @PutMapping("/api/profile")
    @ResponseBody
    public ResponseEntity<?> updateAdminProfile(@RequestBody Map<String, String> payload, HttpSession session) {
        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            String currentUsername = (String) session.getAttribute("username");
            User user = userRepository.findByUsername(currentUsername);

            if (user == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "User profile not found");
                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
            }

            String newUsername = payload.getOrDefault("username", "").trim();
            String newEmail = payload.getOrDefault("email", "").trim();
            String currentPassword = payload.getOrDefault("currentPassword", "");
            String newPassword = payload.getOrDefault("newPassword", "");

            if (newUsername.isBlank() || newEmail.isBlank()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Username and email are required");
                return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
            }

            User existingByUsername = userRepository.findByUsername(newUsername);
            if (existingByUsername != null && !existingByUsername.getId().equals(user.getId())) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Username is already in use");
                return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
            }

            User existingByEmail = userRepository.findByEmail(newEmail);
            if (existingByEmail != null && !existingByEmail.getId().equals(user.getId())) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "Email is already in use");
                return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
            }

            user.setUsername(newUsername);
            user.setEmail(newEmail);

            if (!newPassword.isBlank()) {
                if (currentPassword.isBlank()) {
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
                    error.put("error", "New password must be at least 8 characters");
                    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
                }

                user.setPassword(passwordEncoder.encode(newPassword));
            }

            User saved = userRepository.save(user);
            session.setAttribute("username", saved.getUsername());

            Map<String, Object> profile = new HashMap<>();
            profile.put("id", saved.getId());
            profile.put("username", saved.getUsername());
            profile.put("email", saved.getEmail());
            profile.put("role", saved.getRole());
            profile.put("verified", saved.isVerified());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Profile updated successfully");
            response.put("profile", profile);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Manage products page - GET /admin/products
     */
    @GetMapping("/products")
    public String manageProducts(Model model, HttpSession session) {
        if (!isAdminSession(session)) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        return "admin-products";
    }

    /**
     * Manage suppliers page - GET /admin/suppliers
     */
    @GetMapping("/suppliers")
    public String manageSuppliers(Model model, HttpSession session) {
        if (!isAdminSession(session)) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        return "admin-suppliers";
    }

    /**
     * View all alerts - GET /admin/alerts
     */
    @GetMapping("/alerts")
    public String viewAlerts(Model model, HttpSession session) {
        if (!isAdminSession(session)) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        AlertStatsDto alertStats = alertService.getAlertStats();
        List<Alert> allAlerts = alertService.getAllAlerts(50);
        List<AlertResponse> alerts = allAlerts.stream()
                .map(AlertResponse::fromEntity)
                .collect(Collectors.toList());

        model.addAttribute("user", user);
        model.addAttribute("alertStats", alertStats);
        model.addAttribute("alerts", alerts);

        return "admin-alerts";
    }

    /**
     * View reports page - GET /admin/reports
     */
    @GetMapping("/reports")
    public String viewReports(Model model, HttpSession session) {
        if (!isAdminSession(session)) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        return "admin-reports";
    }

    /**
     * Transactions page - GET /admin/transaction
     */
    @GetMapping("/transaction")
    public String viewTransactions(Model model, HttpSession session) {
        if (!isAdminSession(session)) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        return "admin-transaction";
    }

    /**
     * Backward-compatible alias route
     */
    @GetMapping("/transactions")
    public String viewTransactionsAlias() {
        return "redirect:/admin/transaction";
    }

    /**
     * Admin transactions data API - GET /admin/api/transactions
     */
    @GetMapping("/api/transactions")
    @ResponseBody
    public ResponseEntity<?> getAdminTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            HttpSession session) {

        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            org.springframework.data.domain.Pageable pageable =
                    org.springframework.data.domain.PageRequest.of(page, size);
            org.springframework.data.domain.Page<Transaction> txPage = transactionService.getAllTransactions(pageable);

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalTransactions", transactionService.getStockInCount() + transactionService.getStockOutCount());
            stats.put("stockInTransactions", transactionService.getStockInCount());
            stats.put("stockOutTransactions", transactionService.getStockOutCount());
            stats.put("recentTransactions", transactionService.getRecentTransactions(5));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("transactions", txPage.getContent());
            response.put("currentPage", txPage.getNumber());
            response.put("totalItems", txPage.getTotalElements());
            response.put("totalPages", txPage.getTotalPages());
            response.put("stats", stats);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Admin add transaction API - POST /admin/api/transactions
     */
    @PostMapping("/api/transactions")
    @ResponseBody
    public ResponseEntity<?> addAdminTransaction(@RequestBody Transaction transaction, HttpSession session) {
        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            Transaction saved = transactionService.addTransaction(transaction);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transaction added successfully");
            response.put("transaction", saved);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Reports summary API - GET /admin/api/reports/summary
     */
    @GetMapping("/api/reports/summary")
    @ResponseBody
    public ResponseEntity<?> getReportSummary(HttpSession session) {
        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            List<Product> products = productRepository.findAll();
            List<Transaction> transactions = transactionRepository.findAll();

            Map<String, Long> categoryCount = products.stream()
                    .collect(Collectors.groupingBy(
                            p -> (p.getCategory() == null || p.getCategory().isBlank()) ? "Uncategorized" : p.getCategory(),
                            Collectors.counting()));

            Map<String, BigDecimal> monthlySales = new HashMap<>();
            DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM");
            IntStream.rangeClosed(1, 12).forEach(m -> {
                String month = LocalDate.of(LocalDate.now().getYear(), m, 1).format(monthFormatter);
                monthlySales.put(month, BigDecimal.ZERO);
            });

            for (Transaction tx : transactions) {
                if (tx.getCreatedAt() != null && tx.getAmount() != null) {
                    String month = tx.getCreatedAt().toLocalDate().withDayOfMonth(1).format(monthFormatter);
                    monthlySales.put(month, monthlySales.getOrDefault(month, BigDecimal.ZERO).add(tx.getAmount()));
                }
            }

            Map<String, Object> summary = new HashMap<>();
            summary.put("totalStockInCount", transactionService.getStockInCount());
            summary.put("totalStockOutCount", transactionService.getStockOutCount());
            summary.put("totalProducts", productRepository.count());
            summary.put("totalSuppliers", supplierRepository.count());
            summary.put("totalUsers", userRepository.count());
            summary.put("totalAlerts", alertService.getAlertStats().getActiveAlerts());
            summary.put("categoryCount", categoryCount);
            summary.put("monthlySales", monthlySales);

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

    /**
     * Download full admin report as CSV - GET /admin/api/reports/download
     */
    @GetMapping("/api/reports/download")
    @ResponseBody
    public ResponseEntity<?> downloadFullReport(HttpSession session) {
        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            List<String> lines = new ArrayList<>();

            lines.add("INVENTRA ADMIN FULL REPORT");
            lines.add("Generated At," + java.time.LocalDateTime.now());
            lines.add("");

            lines.add("SUMMARY");
            lines.add("Metric,Value");
            lines.add("Total Products," + productRepository.count());
            lines.add("Total Suppliers," + supplierRepository.count());
            lines.add("Total Users," + userRepository.count());
            lines.add("Total Stock In," + transactionService.getStockInCount());
            lines.add("Total Stock Out," + transactionService.getStockOutCount());
            lines.add("Active Alerts," + alertService.getAlertStats().getActiveAlerts());
            lines.add("");

            lines.add("PRODUCTS");
            lines.add("ID,SKU,Name,Category,Unit Price,Stock Quantity,Min Stock,Status");
            for (Product p : productRepository.findAll()) {
                lines.add(csv(
                        String.valueOf(p.getId()),
                        p.getSku(),
                        p.getName(),
                        p.getCategory(),
                        p.getUnitPrice() == null ? "0" : p.getUnitPrice().toString(),
                        p.getStockQuantity() == null ? "0" : p.getStockQuantity().toString(),
                        p.getMinStockLevel() == null ? "0" : p.getMinStockLevel().toString(),
                        p.getStatus()));
            }
            lines.add("");

            lines.add("SUPPLIERS");
            lines.add("ID,Name,Email,Phone,Address,City,Country,Status");
            for (Supplier s : supplierRepository.findAll()) {
                lines.add(csv(
                        String.valueOf(s.getId()),
                        s.getName(),
                        s.getEmail(),
                        s.getPhone(),
                        s.getAddress(),
                        s.getCity(),
                        s.getCountry(),
                        s.getStatus()));
            }
            lines.add("");

            lines.add("TRANSACTION HISTORY");
            lines.add("ID,Transaction ID,Product ID,Quantity,Type,Performed By,Transaction Date,Created At");
            for (Transaction t : transactionRepository.findAll()) {
                lines.add(csv(
                        String.valueOf(t.getId()),
                        t.getTransactionId(),
                        String.valueOf(t.getProduct().getId()),
                        String.valueOf(t.getQuantity()),
                        t.getTransactionType().toString(),
                        t.getPerformedByUser(),
                        t.getTransactionDate().toString(),
                        t.getCreatedAt() == null ? "" : t.getCreatedAt().toString()));
            }
            lines.add("");

            lines.add("ALERTS");
            lines.add("Alert ID,Product ID,Product Name,Alert Type,Severity,Status,Current Stock,Minimum Threshold,Created Date");
            for (AlertResponse a : alertService.getAllAlerts(1000).stream().map(AlertResponse::fromEntity).toList()) {
                lines.add(csv(
                        String.valueOf(a.getAlertId()),
                        String.valueOf(a.getProductId()),
                        a.getProductName(),
                        String.valueOf(a.getAlertType()),
                        String.valueOf(a.getSeverity()),
                        String.valueOf(a.getStatus()),
                        String.valueOf(a.getCurrentStock()),
                        String.valueOf(a.getMinimumThreshold()),
                        String.valueOf(a.getCreatedDate())));
            }
            lines.add("");

            lines.add("USERS");
            lines.add("ID,Username,Email,Role,Verified");
            for (User u : userRepository.findAll()) {
                lines.add(csv(
                        String.valueOf(u.getId()),
                        u.getUsername(),
                        u.getEmail(),
                        u.getRole(),
                        String.valueOf(u.isVerified())));
            }

            byte[] bytes = String.join("\n", lines).getBytes(StandardCharsets.UTF_8);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.set(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=admin-full-report-" + LocalDate.now() + ".csv");

            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    private String csv(String... values) {
        return java.util.Arrays.stream(values)
                .map(v -> v == null ? "" : "\"" + v.replace("\"", "\"\"") + "\"")
                .collect(Collectors.joining(","));
    }

    /**
     * System configuration page - GET /admin/settings
     */
    @GetMapping("/settings")
    public String systemSettings(Model model, HttpSession session) {
        if (!isAdminSession(session)) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        model.addAttribute("user", user);
        return "admin-settings";
    }

    /**
     * User management page - GET /admin/users
     */
    @GetMapping("/users")
    public String manageUsers(Model model, HttpSession session) {
        if (!isAdminSession(session)) {
            return "redirect:/";
        }

        String username = (String) session.getAttribute("username");
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/";
        }

        List<User> allUsers = userRepository.findAll();
        
        model.addAttribute("user", user);
        model.addAttribute("users", allUsers);
        model.addAttribute("totalUsers", allUsers.size());

        return "admin-users";
    }

    /**
     * Get all users (JSON) - GET /admin/api/users
     */
    @GetMapping("/api/users")
    @ResponseBody
    public ResponseEntity<?> getAllUsers(HttpSession session) {
        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            List<User> users = userRepository.findAll();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("users", users);
            response.put("count", users.size());

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get all products (JSON) - GET /admin/api/products
     */
    @GetMapping("/api/products")
    @ResponseBody
    public ResponseEntity<?> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            HttpSession session) {
        
        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("products", productRepository.findAll());
            response.put("lowStockProducts", productService.getLowStockProducts(org.springframework.data.domain.PageRequest.of(0, 1000)));
            response.put("outOfStockProducts", productService.getOutOfStockProducts());

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Resolve alert (JSON) - PUT /admin/api/alerts/{id}/resolve
     */
    @PutMapping("/api/alerts/{id}/resolve")
    @ResponseBody
    public ResponseEntity<?> resolveAlert(@PathVariable Long id, HttpSession session) {
        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            Alert resolved = alertService.resolveAlert(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Alert resolved successfully");
            response.put("alert", resolved);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Evaluate all products for alerts - POST /admin/api/alerts/evaluate-all
     */
    @PostMapping("/api/alerts/evaluate-all")
    @ResponseBody
    public ResponseEntity<?> evaluateAllAlerts(HttpSession session) {
        if (!isAdminSession(session)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Unauthorized access");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        try {
            alertService.evaluateAllProducts();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "All products evaluated for alerts");
            response.put("alertStats", alertService.getAlertStats());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }
}

