package com.inventra.auth.service;

import com.inventra.auth.entity.Transaction;
import com.inventra.auth.entity.Product;
import com.inventra.auth.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.inventra.auth.entity.Transaction.TransactionType;

@Service
public class TransactionValidationService {

    @Autowired
    private ProductRepository productRepository;

    public void validateTransaction(Transaction transaction) {
        if (transaction.getProduct() == null || transaction.getProduct().getId() == null) {
            throw new IllegalArgumentException("Product ID must exist");
        }
        
        Product product = productRepository.findById(transaction.getProduct().getId()).orElse(null);
        if (product == null) {
            throw new IllegalArgumentException("Product not found with ID: " + transaction.getProduct().getId());
        }
        
        if (transaction.getQuantity() == null || transaction.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        if (transaction.getTransactionType() == null || 
            (transaction.getTransactionType() != TransactionType.STOCK_IN && transaction.getTransactionType() != TransactionType.STOCK_OUT)) {
            throw new IllegalArgumentException("Transaction type must be STOCK_IN or STOCK_OUT");
        }
        
        if (transaction.getPerformedByUser() == null || transaction.getPerformedByUser().trim().isEmpty()) {
            throw new IllegalArgumentException("Performed by user is required (authentication check)");
        }
    }
}

