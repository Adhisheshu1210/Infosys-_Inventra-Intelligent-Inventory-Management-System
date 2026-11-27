package com.inventra.auth.controller;

import com.inventra.auth.entity.User;
import com.inventra.auth.service.AuthService;
import com.inventra.auth.repository.UserRepository;
import com.inventra.auth.service.EmailService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthPageController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    // ================= LOGIN PAGE =================
    @GetMapping("/")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // ================= SIGNUP PAGE =================
    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    // ================= FORGOT PAGE =================
    @GetMapping("/forgot")
    public String forgotPage() {
        return "forgot-password";
    }

    // ================= DASHBOARD PAGE =================
    @GetMapping("/dashboard")
    public String dashboardPage(jakarta.servlet.http.HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null || userRepository.findByUsername(username) == null) {
            return "redirect:/";
        }
        return redirectByRole((String) session.getAttribute("userRole"));
    }

    // ================= PRODUCTS PAGE =================
    @GetMapping("/products")
    public String productsPage(HttpSession session) {
        if (session.getAttribute("username") == null) {
            return "redirect:/";
        }
        return redirectProductsByRole((String) session.getAttribute("userRole"));
    }

    // ================= SUPPLIERS PAGE =================
    @GetMapping("/suppliers")
    public String suppliersPage(HttpSession session) {
        if (session.getAttribute("username") == null) {
            return "redirect:/";
        }
        return redirectSuppliersByRole((String) session.getAttribute("userRole"));
    }

    // ================= TRANSACTIONS PAGE =================
    @GetMapping("/transactions")
    public String transactionsPage(HttpSession session) {
        if (session.getAttribute("username") == null) {
            return "redirect:/";
        }
        return redirectTransactionsByRole((String) session.getAttribute("userRole"));
    }

    // ================= REPORTS PAGE =================
    @GetMapping("/reports")
    public String reportsPage(HttpSession session) {
        if (session.getAttribute("username") == null) {
            return "redirect:/";
        }
        return redirectReportsByRole((String) session.getAttribute("userRole"));
    }

    private String redirectByRole(String role) {
        if ("ADMIN".equals(role)) {
            return "redirect:/admin/dashboard";
        }
        if ("MANAGER".equals(role)) {
            return "redirect:/manager/dashboard";
        }
        if ("STAFF".equals(role)) {
            return "redirect:/staff/dashboard";
        }
        return "redirect:/";
    }

    private String redirectProductsByRole(String role) {
        if ("ADMIN".equals(role)) {
            return "redirect:/admin/products";
        }
        if ("MANAGER".equals(role)) {
            return "redirect:/manager/products";
        }
        if ("STAFF".equals(role)) {
            return "redirect:/staff/products";
        }
        return "redirect:/";
    }

    private String redirectSuppliersByRole(String role) {
        if ("ADMIN".equals(role)) {
            return "redirect:/admin/suppliers";
        }
        if ("MANAGER".equals(role)) {
            return "redirect:/manager/suppliers";
        }
        return redirectByRole(role);
    }

    private String redirectTransactionsByRole(String role) {
        if ("ADMIN".equals(role)) {
            return "redirect:/admin/transaction";
        }
        if ("MANAGER".equals(role)) {
            return "redirect:/manager/reports";
        }
        return redirectByRole(role);
    }

    private String redirectReportsByRole(String role) {
        if ("ADMIN".equals(role)) {
            return "redirect:/admin/reports";
        }
        if ("MANAGER".equals(role)) {
            return "redirect:/manager/reports";
        }
        return redirectByRole(role);
    }

    // ================= SEND OTP =================
    @PostMapping("/send-otp")
    public String sendOtp(@RequestParam String username,
                          @RequestParam String email,
                          @RequestParam String password,
                          @RequestParam String confirmPassword,
                          @RequestParam String role,
                          RedirectAttributes redirectAttributes) {

        // Validate email format (@gmail.com only)
        if (!email.endsWith("@gmail.com")) {
            redirectAttributes.addFlashAttribute("error", "Email must end with @gmail.com");
            return "redirect:/signup";
        }

        // Validate password length
        if (password.length() < 8) {
            redirectAttributes.addFlashAttribute("error", "Password must be at least 8 characters long");
            return "redirect:/signup";
        }

        // Validate password confirmation
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match!");
            return "redirect:/signup";
        }

        // Check for duplicate email
        String result = authService.checkDuplicateEmail(email);
        if (result.equals("Email already exists")) {
            // Email is verified - cannot use this email
            redirectAttributes.addFlashAttribute("error", "Email already registered! Please use a different email.");
            redirectAttributes.addFlashAttribute("clearForm", true);
            return "redirect:/signup";
        } else if (result.equals("Email not verified")) {
            // Email exists but not verified - user should complete verification instead
            redirectAttributes.addFlashAttribute("error", "⚠️ This email is pending verification. Please verify your email first to complete registration.");
            redirectAttributes.addFlashAttribute("email", email);
            return "redirect:/verify-otp-page";
        }

        // Check for duplicate username
        String usernameResult = authService.checkDuplicateUsername(username);
        if (usernameResult.equals("Username already exists")) {
            redirectAttributes.addFlashAttribute("error", "Username already taken! Please choose a different username.");
            return "redirect:/signup";
        }

        // Create user object
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);

        // Send OTP
        String otpResult = authService.sendOtp(user);
        
        if (otpResult.equals("OTP sent")) {
            redirectAttributes.addFlashAttribute("email", email);
            redirectAttributes.addFlashAttribute("success", "✅ Step 1 Complete! 6-digit verification code sent to " + email);
            return "redirect:/verify-otp-page";
        }

        redirectAttributes.addFlashAttribute("error", otpResult);
        return "redirect:/signup";
    }

    // ================= VERIFY OTP PAGE =================
    @GetMapping("/verify-otp-page")
    public String verifyOtpPage(Model model) {
        return "verify-otp";
    }

    // ================= VERIFY OTP =================
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String email,
                            @RequestParam String otp,
                            RedirectAttributes redirectAttributes) {

        String result = authService.verifyOtp(email, otp);

        if (result.equals("Verified")) {
            redirectAttributes.addFlashAttribute("success", "🎉 Step 2 Complete! Email verified successfully. Your account is now active. Please login!");
            return "redirect:/";
        }

        // Show appropriate error message
        if (result.equals("Invalid OTP. Please register again.")) {
            redirectAttributes.addFlashAttribute("error", "❌ Wrong OTP! Your registration has been cleared. Please register again.");
            return "redirect:/signup";
        }

        redirectAttributes.addFlashAttribute("error", result);
        redirectAttributes.addFlashAttribute("email", email);
        return "redirect:/verify-otp-page";
    }

    // ================= LOGIN =================
    @PostMapping("/do-login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          RedirectAttributes redirectAttributes,
                          jakarta.servlet.http.HttpSession session) {

        String token = authService.authenticateByEmail(email, password);

        if (token.startsWith("ey")) {
            // Successful login - store user info in session
            User user = userRepository.findByEmail(email);
            if (user != null) {
                session.setAttribute("username", user.getUsername());
                session.setAttribute("userId", user.getId());
                session.setAttribute("userEmail", user.getEmail());
                session.setAttribute("userRole", user.getRole());
                
                // Role-based redirect after login
                String role = user.getRole();
                if ("ADMIN".equals(role)) {
                    return "redirect:/admin/dashboard";
                } else if ("MANAGER".equals(role)) {
                    return "redirect:/manager/dashboard";
                } else if ("STAFF".equals(role)) {
                    return "redirect:/staff/dashboard";
                } else {
                    // Default fallback to main dashboard
                    return "redirect:/dashboard";
                }
            }
            return "redirect:/dashboard";
        }

        // Check if user is unverified
        if (token.equals("UNVERIFIED")) {
            // Send new OTP to unverified email
            User user = userRepository.findByEmail(email);
            if (user != null) {
                // Generate new OTP
                String otp = String.valueOf((int)(Math.random()*900000)+100000);
                user.setOtp(otp);
                userRepository.save(user);
                
                // Send OTP via email
                try {
                    emailService.sendOtp(email, otp);
                    System.out.println("\n📧 NEW OTP SENT TO UNVERIFIED EMAIL: " + email);
                    System.out.println("OTP: " + otp);
                    System.out.println("========================================\n");
                } catch (Exception e) {
                    System.out.println("Mail failed: " + e.getMessage());
                }
                
                // Redirect to verify page with email
                redirectAttributes.addFlashAttribute("email", email);
                redirectAttributes.addFlashAttribute("success", "⏳ Your account is pending email verification. A new OTP has been sent to " + email);
                return "redirect:/verify-otp-page";
            }
        }

        // Failed login
        redirectAttributes.addFlashAttribute("error", token);
        return "redirect:/";
    }

    // ================= FORGOT PASSWORD =================
    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestParam String email,
                                  RedirectAttributes redirectAttributes) {

        String result = authService.processForgotPassword(email);

        if (result.equals("Reset link sent")) {
            redirectAttributes.addFlashAttribute("success", "Password reset link sent to your email!");
        } else if (result.equals("Email not found")) {
            redirectAttributes.addFlashAttribute("error", "Email not registered!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to send reset link");
        }

        return "redirect:/forgot";
    }

    // ================= RESET PASSWORD PAGE =================
    @GetMapping("/reset-password/{token}")
    public String resetPasswordPage(@PathVariable String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password";
    }

    // ================= RESET PASSWORD =================
    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token,
                                @RequestParam String newPassword,
                                @RequestParam String confirmPassword,
                                RedirectAttributes redirectAttributes) {

        // Validate password confirmation
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match!");
            return "redirect:/reset-password/" + token;
        }

        String result = authService.resetPassword(token, newPassword);

        if (result.equals("Password reset successful")) {
            redirectAttributes.addFlashAttribute("success", "Password reset successfully! Please login.");
            return "redirect:/";
        }

        redirectAttributes.addFlashAttribute("error", "Invalid or expired reset link");
        return "redirect:/reset-password/" + token;
    }

    // ================= LOGOUT =================
    @GetMapping("/logout")
    public String logout(jakarta.servlet.http.HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("message", "You have been logged out successfully");
        return "redirect:/";
    }

    // ================= TEST PAGE FOR STOCK API =================
    @GetMapping("/test-stock")
    public String testStockPage() {
        return "test-stock";
    }
}
