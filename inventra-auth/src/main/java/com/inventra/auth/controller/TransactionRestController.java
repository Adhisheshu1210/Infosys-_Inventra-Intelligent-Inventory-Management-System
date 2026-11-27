package com.inventra.auth.controller;

import com.inventra.auth.entity.Transaction;
import com.inventra.auth.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionRestController {
    @Autowired
    private TransactionService transactionService;

    @PostMapping
    public ResponseEntity<?> addTransaction(@RequestBody Transaction transaction) {
        try {
            Transaction savedTransaction = transactionService.addTransaction(transaction);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Transaction added successfully");
            response.put("transaction", savedTransaction);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTransaction(@PathVariable Long id, @RequestBody Transaction transaction) {
        try {
            Transaction updatedTransaction = transactionService.updateTransaction(id, transaction);
            if (updatedTransaction != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Transaction updated successfully");
                response.put("transaction", updatedTransaction);
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", "Transaction not found"); }}, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTransaction(@PathVariable Long id) {
        try {
            transactionService.deleteTransaction(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Transaction deleted successfully");
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTransaction(@PathVariable Long id) {
        Transaction transaction = transactionService.getTransaction(id);
        if (transaction != null) {
            return new ResponseEntity<>(transaction, HttpStatus.OK);
        }
        return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", "Transaction not found"); }}, HttpStatus.NOT_FOUND);
    }

    @GetMapping
    public ResponseEntity<?> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Transaction> transactions = transactionService.getAllTransactions(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("transactions", transactions.getContent());
            response.put("currentPage", page);
            response.put("totalItems", transactions.getTotalElements());
            response.put("totalPages", transactions.getTotalPages());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/search/{customerName}")
    public ResponseEntity<?> searchTransactions(@PathVariable String customerName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Transaction> transactions = transactionService.searchTransactions(customerName, pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("transactions", transactions.getContent());
            response.put("totalItems", transactions.getTotalElements());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<?> getTransactionsByStatus(@PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Transaction> transactions = transactionService.getTransactionsByStatus(status, pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("transactions", transactions.getContent());
            response.put("totalItems", transactions.getTotalElements());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/type/{transactionType}")
    public ResponseEntity<?> getTransactionsByType(@PathVariable String transactionType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Transaction> transactions = transactionService.getTransactionsByType(com.inventra.auth.entity.Transaction.TransactionType.valueOf(transactionType), pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("transactions", transactions.getContent());
            response.put("totalItems", transactions.getTotalElements());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/payment-method/{paymentMethod}")
    public ResponseEntity<?> getTransactionsByPaymentMethod(@PathVariable String paymentMethod,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Transaction> transactions = transactionService.getTransactionsByPaymentMethod(paymentMethod, pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("transactions", transactions.getContent());
            response.put("totalItems", transactions.getTotalElements());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalTransactions", transactionService.getTotalTransactionCount());
            stats.put("completedTransactions", transactionService.getCompletedTransactionCount());
            stats.put("pendingTransactions", transactionService.getPendingTransactionCount());
            stats.put("totalAmount", transactionService.getTotalTransactionAmount());
            return new ResponseEntity<>(stats, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new HashMap<String, String>() {{ put("error", e.getMessage()); }}, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/init-sample")
    public ResponseEntity<?> initializeSampleTransactions() {
        try {
            if (transactionService.getTotalTransactionCount() > 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Sample transactions already exist");
                return new ResponseEntity<>(response, HttpStatus.OK);
            }

            java.math.BigDecimal amount1 = new java.math.BigDecimal("5000.00");
            java.math.BigDecimal amount2 = new java.math.BigDecimal("3250.75");
            java.math.BigDecimal amount3 = new java.math.BigDecimal("12500.00");
            java.math.BigDecimal amount4 = new java.math.BigDecimal("1850.50");

            Transaction t1 = new Transaction();
            t1.setTransactionId("TXN-" + System.currentTimeMillis());
            t1.setCustomerName("Acme Corp");
            t1.setTransactionType(com.inventra.auth.entity.Transaction.TransactionType.STOCK_OUT);
            t1.setAmount(amount1);
            t1.setPaymentMethod("CREDIT_CARD");
            t1.setStatus("COMPLETED");
            t1.setDescription("Bulk order of electronics");
            transactionService.addTransaction(t1);

            Transaction t2 = new Transaction();
            t2.setTransactionId("TXN-" + (System.currentTimeMillis() + 1));
            t2.setCustomerName("Tech Innovations");
            t2.setTransactionType(com.inventra.auth.entity.Transaction.TransactionType.STOCK_IN);
            t2.setAmount(amount2);
            t2.setPaymentMethod("BANK_TRANSFER");
            t2.setStatus("COMPLETED");
            t2.setDescription("Raw materials purchase");
            transactionService.addTransaction(t2);

            Transaction t3 = new Transaction();
            t3.setTransactionId("TXN-" + (System.currentTimeMillis() + 2));
            t3.setCustomerName("Global Distributors");
            t3.setTransactionType(com.inventra.auth.entity.Transaction.TransactionType.STOCK_OUT);
            t3.setAmount(amount3);
            t3.setPaymentMethod("CREDIT_CARD");
            t3.setStatus("PENDING");
            t3.setDescription("Large wholesale order");
            transactionService.addTransaction(t3);

            Transaction t4 = new Transaction();
            t4.setTransactionId("TXN-" + (System.currentTimeMillis() + 3));
            t4.setCustomerName("Local Retailer");
            t4.setTransactionType(com.inventra.auth.entity.Transaction.TransactionType.STOCK_OUT);
            t4.setAmount(amount4);
            t4.setPaymentMethod("CREDIT_CARD");
            t4.setStatus("COMPLETED");
            t4.setDescription("Return of defective items");
            transactionService.addTransaction(t4);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Sample transactions initialized successfully");
            response.put("transactionsAdded", 4);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }
}
