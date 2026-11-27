package com.inventra.auth.service;

import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.repository.TransactionRepository;
import com.inventra.auth.entity.Transaction.TransactionType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageImpl;
import java.util.Map;

@Service
public class ReportFilteringService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public Page<?> filterData(String reportType, Map<String, Object> filters, Pageable pageable) {
        switch (reportType.toUpperCase()) {
            case "LOW_STOCK":
                // Filter products with low stock
                return new PageImpl<>(productRepository.findLowStockProducts(pageable));
            case "STOCKOUT_FREQUENCY":
                // Filter products with high stock out transactions
                return transactionRepository.findByTransactionType(TransactionType.STOCK_OUT, pageable);
            case "FAST_MOVING":
                // Filter products with high STOCK_OUT count
                return new PageImpl<>(productRepository.findByHighStockOutFrequency(pageable));
            default:
                return transactionRepository.findAll(pageable);
        }
    }
}

