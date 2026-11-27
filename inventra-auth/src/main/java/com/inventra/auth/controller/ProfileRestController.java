package com.inventra.auth.controller;

import com.inventra.auth.dto.ProfileDto;
import com.inventra.auth.dto.UpdateProfileDto;
import com.inventra.auth.entity.User;
import com.inventra.auth.entity.Product;
import com.inventra.auth.repository.UserRepository;
import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.repository.TransactionRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "*")
public class ProfileRestController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @GetMapping
    public ResponseEntity<?> getCurrentProfile(HttpSession session) {
        String username = (String) session.getAttribute("username");
        
        if (username == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Not authenticated"));
        }

        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
        }

        // Get additional statistics
        long totalProducts = productRepository.count();
        long lowStockProducts = productRepository.findLowStockProducts(org.springframework.data.domain.PageRequest.of(0, 1000)).size();
        long totalTransactions = transactionRepository.count();
        
        // Calculate total inventory value
        List<Product> allProducts = productRepository.findAll();
        BigDecimal totalInventoryValue = allProducts.stream()
            .map(p -> p.getUnitPrice().multiply(BigDecimal.valueOf(p.getStockQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> response = new HashMap<>();
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("role", user.getRole());
        response.put("verified", user.isVerified());
        response.put("totalProducts", totalProducts);
        response.put("lowStockProducts", lowStockProducts);
        response.put("totalTransactions", totalTransactions);
        response.put("totalInventoryValue", totalInventoryValue);

        // Add recent products
        List<Product> recentProducts = allProducts.stream()
            .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
            .limit(5)
            .collect(Collectors.toList());
        response.put("recentProducts", recentProducts);

        return ResponseEntity.ok(response);
    }

    @PutMapping
    public ResponseEntity<?> updateProfile(@RequestBody UpdateProfileDto updateDto, HttpSession session) {
        String currentUsername = (String) session.getAttribute("username");
        
        if (currentUsername == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Not authenticated"));
        }

        User user = userRepository.findByUsername(currentUsername);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "User not found"));
        }

        Map<String, Object> response = new HashMap<>();

        // Validate current password if new password is provided
        if (updateDto.getNewPassword() != null && !updateDto.getNewPassword().isEmpty()) {
            if (updateDto.getCurrentPassword() == null || updateDto.getCurrentPassword().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Current password is required to change password"));
            }

            if (!passwordEncoder.matches(updateDto.getCurrentPassword(), user.getPassword())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Current password is incorrect"));
            }

            user.setPassword(passwordEncoder.encode(updateDto.getNewPassword()));
            response.put("passwordChanged", true);
        }

        // Update username if changed and not taken
        if (updateDto.getUsername() != null && !updateDto.getUsername().equals(user.getUsername())) {
            User existingUser = userRepository.findByUsername(updateDto.getUsername());
            if (existingUser != null && !existingUser.getId().equals(user.getId())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Username already taken"));
            }
            user.setUsername(updateDto.getUsername());
            session.setAttribute("username", updateDto.getUsername());
            response.put("usernameChanged", true);
        }

        // Update email if changed and not taken
        if (updateDto.getEmail() != null && !updateDto.getEmail().equals(user.getEmail())) {
            User existingUser = userRepository.findByEmail(updateDto.getEmail());
            if (existingUser != null && !existingUser.getId().equals(user.getId())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Email already registered"));
            }
            user.setEmail(updateDto.getEmail());
            response.put("emailChanged", true);
        }

        userRepository.save(user);

        response.put("success", true);
        response.put("message", "Profile updated successfully");
        response.put("profile", new ProfileDto(user.getUsername(), user.getEmail(), user.getRole(), user.isVerified()));

        return ResponseEntity.ok(response);
    }
}
