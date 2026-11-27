package com.inventra.auth.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ReportDto {
    private Long reportId;
    private String reportType; // LOW_STOCK, FAST_MOVING, TREND, etc.
    private LocalDateTime generatedDate;
    private Map<String, Object> filtersApplied;
    private Map<String, Object> dataSummary;
    private List<Map<String, Object>> chartData;
    private List<String> recommendations;

    // Constructors
    public ReportDto() {}

    public ReportDto(String reportType, Map<String, Object> filtersApplied, 
                     Map<String, Object> dataSummary, List<Map<String, Object>> chartData, 
                     List<String> recommendations) {
        this.reportId = System.currentTimeMillis();
        this.reportType = reportType;
        this.generatedDate = LocalDateTime.now();
        this.filtersApplied = filtersApplied;
        this.dataSummary = dataSummary;
        this.chartData = chartData;
        this.recommendations = recommendations;
    }

    // Getters and Setters
    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public LocalDateTime getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(LocalDateTime generatedDate) { this.generatedDate = generatedDate; }

    public Map<String, Object> getFiltersApplied() { return filtersApplied; }
    public void setFiltersApplied(Map<String, Object> filtersApplied) { this.filtersApplied = filtersApplied; }

    public Map<String, Object> getDataSummary() { return dataSummary; }
    public void setDataSummary(Map<String, Object> dataSummary) { this.dataSummary = dataSummary; }

    public List<Map<String, Object>> getChartData() { return chartData; }
    public void setChartData(List<Map<String, Object>> chartData) { this.chartData = chartData; }

    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
}

