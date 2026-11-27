package com.inventra.auth.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@Service
public class ReportValidationService {

    private static final String[] VALID_REPORT_TYPES = {"LOW_STOCK", "FAST_MOVING", "SLOW_MOVING", "STOCK_TRENDS", "CATEGORY_DISTRIBUTION", "STOCKOUT_FREQUENCY"};

    public void validateReportRequest(String reportType, LocalDateTime startDate, LocalDateTime endDate) {
        // Validate report type
        boolean validType = false;
        for (String type : VALID_REPORT_TYPES) {
            if (type.equals(reportType)) {
                validType = true;
                break;
            }
        }
        if (!validType) {
            throw new IllegalArgumentException("Invalid report type. Valid types: " + String.join(", ", VALID_REPORT_TYPES));
        }

        // Validate date range
        if (startDate != null && endDate != null) {
            if (startDate.isAfter(endDate)) {
                throw new IllegalArgumentException("Start date cannot be after end date");
            }
            if (endDate.isBefore(LocalDateTime.now().minusYears(1))) {
                throw new IllegalArgumentException("Date range cannot be older than 1 year");
            }
        }
    }
}

