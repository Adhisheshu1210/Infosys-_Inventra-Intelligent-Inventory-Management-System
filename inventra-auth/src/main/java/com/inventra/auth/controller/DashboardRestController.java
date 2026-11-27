package com.inventra.auth.controller;

import com.inventra.auth.dto.DashboardSummaryDto;
import com.inventra.auth.dto.ProductDistributionDto;
import com.inventra.auth.dto.ProfileDto;
import com.inventra.auth.dto.SalesOverviewDto;
import com.inventra.auth.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/legacy-dashboard")
@CrossOrigin(origins = "*")
public class DashboardRestController {
    private final DashboardService dashboardService;

    @Autowired
    public DashboardRestController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDto> getSummary() {
        return new ResponseEntity<>(dashboardService.getSummary(), HttpStatus.OK);
    }

    @GetMapping("/sales-overview")
    public ResponseEntity<SalesOverviewDto> getSalesOverview() {
        return new ResponseEntity<>(dashboardService.getSalesOverview(), HttpStatus.OK);
    }

    @GetMapping("/product-distribution")
    public ResponseEntity<ProductDistributionDto> getProductDistribution() {
        return new ResponseEntity<>(dashboardService.getProductDistribution(), HttpStatus.OK);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(jakarta.servlet.http.HttpSession session) {
        ProfileDto profile = dashboardService.getCurrentUserProfile(session);
        if (profile == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Profile not available");
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        return new ResponseEntity<>(profile, HttpStatus.OK);
    }
}
