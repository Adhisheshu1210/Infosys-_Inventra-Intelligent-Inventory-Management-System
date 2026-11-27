package com.inventra.auth.service;

import com.inventra.auth.entity.Transaction;
import com.inventra.auth.entity.Product;
import com.inventra.auth.repository.TransactionRepository;
import com.inventra.auth.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.inventra.auth.entity.Transaction.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class TransactionService {

    public Long getCompletedTransactionCount() {
        return transactionRepository.countByStatusIgnoreCase("COMPLETED");
    }

    public Long getPendingTransactionCount() {
        return transactionRepository.countByStatusIgnoreCase("PENDING");
    }

    public BigDecimal getTotalTransactionAmount() {
        return transactionRepository.findAll().stream()
                .map(transaction -> transaction.getAmount() != null ? transaction.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TransactionValidationService validationService;

    public Transaction addTransaction(Transaction transaction) {
        validationService.validateTransaction(transaction);
        return transactionRepository.save(transaction);
    }

    public Transaction getTransaction(Long id) {
        return transactionRepository.findById(id).orElse(null);
    }

    public Page<Transaction> getAllTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable);
    }

    public Transaction updateTransaction(Long id, Transaction transaction) {
        Optional<Transaction> existing = transactionRepository.findById(id);
        if (existing.isPresent()) {
            Transaction trans = existing.get();
            trans.setProduct(transaction.getProduct());
            trans.setQuantity(transaction.getQuantity());
            trans.setTransactionType(transaction.getTransactionType());
            trans.setTransactionDate(transaction.getTransactionDate());
            trans.setPerformedByUser(transaction.getPerformedByUser());
            validationService.validateTransaction(trans);
            return transactionRepository.save(trans);
        }
        return null;
    }

    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }

    // Filtering methods
    public Page<Transaction> getTransactionsByProduct(Long productId, Pageable pageable) {
        return transactionRepository.findByProductId(productId, pageable);
    }

    public Page<Transaction> getTransactionsByType(TransactionType type, Pageable pageable) {
        return transactionRepository.findByTransactionType(type, pageable);
    }

    public Page<Transaction> getTransactionsByUser(String performedByUser, Pageable pageable) {
        return transactionRepository.findByPerformedByUser(performedByUser, pageable);
    }

    public Page<Transaction> getTransactionsByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return transactionRepository.findByTransactionDateBetween(start, end, pageable);
    }

    public Page<Transaction> getTransactionsByMinQuantity(Integer minQuantity, Pageable pageable) {
        return transactionRepository.findByQuantityGreaterThanEqual(minQuantity, pageable);
    }


    public Long getStockInCount() {
        return transactionRepository.countByType(TransactionType.STOCK_IN);
    }

    public Long getStockOutCount() {
        return transactionRepository.countByType(TransactionType.STOCK_OUT);
    }

    // Added for AdminController metrics
    public Long getTotalTransactionCount() {
        return transactionRepository.count();
    }

    public List<Transaction> getRecentTransactions(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by("transactionDate").descending());
        return transactionRepository.findAll(pageable).getContent();
    }

    // Integration method for ProductService
    public Transaction logStockTransaction(Long productId, Integer quantity, TransactionType type, String performedByUser, String notes) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        Transaction transaction = new Transaction();
        transaction.setProduct(product);
        transaction.setQuantity(quantity);
        transaction.setTransactionType(type);
        transaction.setPerformedByUser(performedByUser);
        transaction.setCustomerName(performedByUser != null ? performedByUser : "System");
        transaction.setAmount(product.getUnitPrice() != null
                ? product.getUnitPrice().multiply(BigDecimal.valueOf(quantity != null ? quantity : 0))
                : BigDecimal.ZERO);
        transaction.setPaymentMethod("INTERNAL");
        transaction.setStatus("COMPLETED");
        transaction.setDescription(notes != null ? notes : type.name() + " - Quantity: " + quantity);
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setCreatedAt(LocalDateTime.now());
        return addTransaction(transaction);
    }

    public Page<Transaction> searchTransactions(String customerName, Pageable pageable) {
        if (customerName == null || customerName.isBlank()) {
            return transactionRepository.findAll(pageable);
        }
        return transactionRepository.findByCustomerNameContainingIgnoreCase(customerName.trim(), pageable);
    }

    public Page<Transaction> getTransactionsByStatus(String status, Pageable pageable) {
        if (status == null || status.isBlank()) {
            return transactionRepository.findAll(pageable);
        }
        return transactionRepository.findByStatusIgnoreCase(status.trim(), pageable);
    }

    public Page<Transaction> getTransactionsByPaymentMethod(String paymentMethod, Pageable pageable) {
        if (paymentMethod == null || paymentMethod.isBlank()) {
            return transactionRepository.findAll(pageable);
        }
        return transactionRepository.findByPaymentMethodIgnoreCase(paymentMethod.trim(), pageable);
    }
}

