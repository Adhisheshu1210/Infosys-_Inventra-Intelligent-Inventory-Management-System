package com.inventra.auth.controller;

import com.inventra.auth.entity.Transaction;
import com.inventra.auth.service.TransactionService;
import com.inventra.auth.service.TransactionFilteringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import com.inventra.auth.entity.Transaction.TransactionType;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/transaction-history")
@CrossOrigin(origins = "*")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionFilteringService filteringService;

    @GetMapping
    public ResponseEntity<?> getTransactions(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String transactionType,
            @RequestParam(required = false) String performedByUser,
            @RequestParam(required = false) Integer minQuantity,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Map<String, Object> filters = new HashMap<>();
            if (productId != null) filters.put("productId", productId);
            if (transactionType != null) filters.put("transactionType", transactionType);
            if (performedByUser != null) filters.put("performedByUser", performedByUser);
            if (minQuantity != null) filters.put("minQuantity", minQuantity);
            if (startDate != null && endDate != null) {
                filters.put("startDate", startDate);
                filters.put("endDate", endDate);
            }
            Page<Transaction> transactions = filteringService.filterTransactions(filters, pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("transactions", transactions.getContent());
            response.put("total", transactions.getTotalElements());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/stock-in-count")
    public ResponseEntity<?> getStockInCount() {
        Long count = transactionService.getStockInCount();
        return ResponseEntity.ok(Map.of("stockInCount", count));
    }

    @GetMapping("/stock-out-count")
    public ResponseEntity<?> getStockOutCount() {
        Long count = transactionService.getStockOutCount();
        return ResponseEntity.ok(Map.of("stockOutCount", count));
    }

    @GetMapping("/recent")
    public ResponseEntity<?> getRecentTransactions() {
        List<Transaction> recent = transactionService.getRecentTransactions(10);
        return ResponseEntity.ok(recent);
    }
}

