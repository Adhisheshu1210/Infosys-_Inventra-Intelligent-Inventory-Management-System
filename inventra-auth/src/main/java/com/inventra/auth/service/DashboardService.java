package com.inventra.auth.service;

import com.inventra.auth.dto.CategoryCountDto;
import com.inventra.auth.dto.DashboardSummaryDto;
import com.inventra.auth.dto.ProductDistributionDto;
import com.inventra.auth.dto.ProfileDto;
import com.inventra.auth.dto.SalesOverviewDto;
import com.inventra.auth.dto.SalesPointDto;
import com.inventra.auth.entity.Product;
import com.inventra.auth.entity.Transaction;
import com.inventra.auth.entity.User;
import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.repository.SupplierRepository;
import com.inventra.auth.repository.TransactionRepository;
import com.inventra.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Month;
import java.time.Year;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class DashboardService {
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Autowired
    public DashboardService(ProductRepository productRepository,
                            SupplierRepository supplierRepository,
                            TransactionRepository transactionRepository,
                            UserRepository userRepository) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    public DashboardSummaryDto getSummary() {
        long totalProducts = productRepository.count();
        long totalSuppliers = supplierRepository.count();
        long totalTransactions = transactionRepository.count();
        BigDecimal totalRevenue = transactionRepository.findAll()
                .stream()
                .map(transaction -> transaction.getAmount() != null ? transaction.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardSummaryDto(totalProducts, totalSuppliers, totalTransactions, totalRevenue);
    }

    public SalesOverviewDto getSalesOverview() {
        int currentYear = Year.now().getValue();
        Map<Month, BigDecimal> totals = new EnumMap<>(Month.class);

        for (Month month : Month.values()) {
            totals.put(month, BigDecimal.ZERO);
        }

        for (Transaction transaction : transactionRepository.findAll()) {
            if (transaction.getCreatedAt() == null) {
                continue;
            }

            if (transaction.getCreatedAt().getYear() != currentYear) {
                continue;
            }

            Month month = transaction.getCreatedAt().getMonth();
            BigDecimal amount = transaction.getAmount() != null ? transaction.getAmount() : BigDecimal.ZERO;
            totals.put(month, totals.get(month).add(amount));
        }

        List<SalesPointDto> points = new ArrayList<>();
        for (Month month : Month.values()) {
            String label = month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            points.add(new SalesPointDto(label, totals.get(month)));
        }

        return new SalesOverviewDto(currentYear, points);
    }

    public ProductDistributionDto getProductDistribution() {
        Map<String, Long> counts = new LinkedHashMap<>();

        for (Product product : productRepository.findAll()) {
            String category = product.getCategory();
            if (category == null || category.trim().isEmpty()) {
                category = "Uncategorized";
            }

            counts.put(category, counts.getOrDefault(category, 0L) + 1L);
        }

        List<CategoryCountDto> categories = new ArrayList<>();
        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            categories.add(new CategoryCountDto(entry.getKey(), entry.getValue()));
        }

        return new ProductDistributionDto(categories);
    }

    public ProfileDto getCurrentUserProfile(jakarta.servlet.http.HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return null;
        }

        User user = userRepository.findByUsername(username);
        if (user == null) {
            return null;
        }

        return new ProfileDto(user.getUsername(), user.getEmail(), user.getRole(), user.isVerified());
    }
}
