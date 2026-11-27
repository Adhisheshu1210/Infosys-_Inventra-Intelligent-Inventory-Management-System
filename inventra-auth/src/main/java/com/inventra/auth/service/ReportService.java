
package com.inventra.auth.service;

import com.inventra.auth.dto.ReportDto;
import com.inventra.auth.repository.ProductRepository;
import com.inventra.auth.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    // Stub for getReportById to fix controller error
    public ReportDto getReportById(Long reportId) {
        // TODO: Implement actual fetching logic
        // For now, return a dummy report
        return new ReportDto("DUMMY", new HashMap<>(), new HashMap<>(), List.of(), List.of());
    }

    @Autowired
    private ReportValidationService validationService;

    @Autowired
    private ReportFilteringService filteringService;

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private ChartService chartService;

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public ReportDto generateReport(String reportType, Map<String, Object> filters) {
        validationService.validateReportRequest(reportType, 
            filters.get("startDate") != null ? LocalDateTime.parse(filters.get("startDate").toString()) : null,
            filters.get("endDate") != null ? LocalDateTime.parse(filters.get("endDate").toString()) : null);

        // Filter data
        // Pageable pageable = ... ; // implement pagination
        // Page filteredData = filteringService.filterData(reportType, filters, pageable);

        // Analytics
        Map<String, Object> analytics = analyticsService.calculateInventoryAnalytics();

        // Charts
        List<Map<String, Object>> chartData = chartService.generatePieChart(
            List.of("Low Stock", "Out of Stock", "Normal"),
            List.of(
                (long) analytics.get("lowStockCount"),
                (long) analytics.get("outOfStockCount"),
                (long) productRepository.count() - (long) analytics.get("lowStockCount") - (long) analytics.get("outOfStockCount")
            )
        );

        // Recommendations
        List<String> recs = recommendationService.generateRecommendations(analytics);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalProducts", productRepository.count());
        summary.put("totalTransactions", transactionRepository.count());
        summary.put("analytics", analytics);

        return new ReportDto(reportType, filters, summary, chartData, recs);
    }
}

