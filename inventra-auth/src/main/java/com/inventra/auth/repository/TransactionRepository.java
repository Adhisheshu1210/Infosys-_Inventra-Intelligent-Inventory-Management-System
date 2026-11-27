package com.inventra.auth.repository;

import com.inventra.auth.entity.Transaction;
import com.inventra.auth.entity.Transaction.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {
    
    Transaction findByTransactionId(String transactionId);
    
    Page<Transaction> findByProductId(Long productId, Pageable pageable);
    
    Page<Transaction> findByTransactionType(TransactionType type, Pageable pageable);
    
    Page<Transaction> findByPerformedByUser(String performedByUser, Pageable pageable);

    Page<Transaction> findByCustomerNameContainingIgnoreCase(String customerName, Pageable pageable);

    Page<Transaction> findByStatusIgnoreCase(String status, Pageable pageable);

    Page<Transaction> findByPaymentMethodIgnoreCase(String paymentMethod, Pageable pageable);

    Long countByStatusIgnoreCase(String status);
    
    Page<Transaction> findByTransactionDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.quantity >= :minQuantity")
    Page<Transaction> findByQuantityGreaterThanEqual(@Param("minQuantity") Integer minQuantity, Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.product.id = :productId AND t.transactionType = :type")
    Page<Transaction> findByProductIdAndType(@Param("productId") Long productId, @Param("type") TransactionType type, Pageable pageable);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.transactionType = :type")
    Long countByType(@Param("type") TransactionType type);
    
    List<Transaction> findTop10ByOrderByTransactionDateDesc();
}

