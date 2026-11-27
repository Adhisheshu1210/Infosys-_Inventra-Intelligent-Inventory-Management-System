package com.inventra.auth.service;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationService {

    public List<String> generateRecommendations(Map<String, Object> analytics) {
        List<String> recommendations = new ArrayList<>();

        Long stockOutFreq = (Long) analytics.getOrDefault("stockOutFrequency", 0L);
        Long lowStockCount = (Long) analytics.getOrDefault("lowStockCount", 0L);
        Long fastMoving = (Long) analytics.getOrDefault("fastMovingProducts", 0L);
        Long slowMoving = (Long) analytics.getOrDefault("slowMovingProducts", 0L);

        if (stockOutFreq > 5) {
            recommendations.add("High stock-out frequency detected. Increase reorder frequency and safety stock levels for critical items.");
        }

        if (lowStockCount > 10) {
            recommendations.add("Multiple products at low stock. Schedule bulk replenishment and review supplier lead times.");
        }

        if (fastMoving > 3) {
            recommendations.add("Fast-moving products identified. Increase safety stock and reorder points for these items.");
        }

        if (slowMoving > 5) {
            recommendations.add("Slow-moving products detected. Reduce procurement frequency and consider promotional strategies.");
        }

        if (recommendations.isEmpty()) {
            recommendations.add("Inventory levels stable. Continue current management practices.");
        }

        return recommendations;
    }
}

