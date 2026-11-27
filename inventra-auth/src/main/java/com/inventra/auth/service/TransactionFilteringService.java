package com.inventra.auth.service;

import com.inventra.auth.entity.Transaction;
import com.inventra.auth.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.inventra.auth.entity.Transaction.TransactionType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TransactionFilteringService {

    @Autowired
    private TransactionRepository transactionRepository;

    public Page<Transaction> filterTransactions(Map<String, Object> filters, Pageable pageable) {
        Specification<Transaction> spec = Specification.where(null);

        if (filters.containsKey("productId")) {
            Long productId = Long.valueOf(filters.get("productId").toString());
            spec = spec.and((root, query, cb) -> cb.equal(root.get("product").get("id"), productId));
        }

        if (filters.containsKey("transactionType")) {
            TransactionType type = TransactionType.valueOf(filters.get("transactionType").toString());
            spec = spec.and((root, query, cb) -> cb.equal(root.get("transactionType"), type));
        }

        if (filters.containsKey("performedByUser")) {
            String user = filters.get("performedByUser").toString();
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("performedByUser")), "%" + user.toLowerCase() + "%"));
        }

        if (filters.containsKey("minQuantity")) {
            Integer minQty = Integer.valueOf(filters.get("minQuantity").toString());
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("quantity"), minQty));
        }

        if (filters.containsKey("startDate") && filters.containsKey("endDate")) {
            LocalDateTime start = LocalDateTime.parse(filters.get("startDate").toString());
            LocalDateTime end = LocalDateTime.parse(filters.get("endDate").toString());
            spec = spec.and((root, query, cb) -> cb.between(root.get("transactionDate"), start, end));
        }

        return transactionRepository.findAll(spec, pageable);
    }
}

