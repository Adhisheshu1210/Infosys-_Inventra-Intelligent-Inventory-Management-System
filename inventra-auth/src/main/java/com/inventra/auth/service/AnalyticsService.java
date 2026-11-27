
package com.inventra.auth.service;

import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.entity.Product;
import org.springframework.data.domain.PageRequest;
import com.inventra.auth.repository.TransactionRepository;
import com.inventra.auth.entity.Transaction.TransactionType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public Map<String, Object> calculateInventoryAnalytics() {
        Map<String, Object> analytics = new HashMap<>();

        long totalStockValue = productRepository.findAll().stream()
                .mapToLong(p -> p.getUnitPrice().longValue() * p.getStockQuantity())
                .sum();
        analytics.put("totalStockValue", totalStockValue);

        List<Product> lowStockProducts = productRepository.findLowStockProducts(PageRequest.of(0, 1000));
        List<Product> outOfStockProducts = productRepository.findOutOfStockProducts();
        analytics.put("lowStockCount", lowStockProducts.size());
        analytics.put("outOfStockCount", outOfStockProducts.size());

        // Fast-moving: high stock-out frequency (count STOCK_OUT)
        long fastMovingCount = transactionRepository.countByType(TransactionType.STOCK_OUT);
        // Slow-moving: low transaction activity
        long slowMovingCount = productRepository.findLowTransactionProducts().size();

        analytics.put("fastMovingProducts", fastMovingCount);
        analytics.put("slowMovingProducts", slowMovingCount);

        // Stock-out frequency
        long stockOutFrequency = transactionRepository.countByType(TransactionType.STOCK_OUT);
        analytics.put("stockOutFrequency", stockOutFrequency);

        return analytics;
    }
}

