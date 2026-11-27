package com.inventra.auth.controller;

import com.inventra.auth.dto.ReportDto;
import com.inventra.auth.service.ExportService;
import com.inventra.auth.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private ExportService exportService;

    @PostMapping("/generate")
    public ResponseEntity<?> generateReport(@RequestBody Map<String, Object> request) {
        try {
            String reportType = request.get("reportType").toString();
            Map<String, Object> filters = (Map<String, Object>) request.getOrDefault("filters", new HashMap<>());
            ReportDto report = reportService.generateReport(reportType, filters);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("report", report);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/export/{reportId}/{format}")
    public ResponseEntity<?> exportReport(@PathVariable Long reportId, @PathVariable String format) {
        try {
            // Fetch report by ID (implement as needed)
            ReportDto report = reportService.getReportById(reportId); // Add this method
            
            byte[] data;
            if ("csv".equalsIgnoreCase(format)) {
                data = exportService.exportToCsv(report);
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.parseMediaType("text/csv"));
                headers.set("Content-Disposition", "attachment; filename=report-" + reportId + ".csv");
                return new ResponseEntity<>(data, headers, HttpStatus.OK);
            } else if ("pdf".equalsIgnoreCase(format)) {
                data = exportService.exportToPdf(report);
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_PDF);
                headers.set("Content-Disposition", "attachment; filename=report-" + reportId + ".pdf");
                return new ResponseEntity<>(data, headers, HttpStatus.OK);
            }
            return ResponseEntity.badRequest().body(Map.of("error", "Unsupported format"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

