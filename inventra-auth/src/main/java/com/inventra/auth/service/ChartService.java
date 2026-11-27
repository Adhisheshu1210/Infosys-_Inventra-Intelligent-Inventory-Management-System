package com.inventra.auth.service;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChartService {

    public List<Map<String, Object>> generateBarChart(String title, List<String> labels, List<Number> data) {
        List<Map<String, Object>> chartData = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            Map<String, Object> point = new HashMap<>();
            point.put("label", labels.get(i));
            point.put("value", data.get(i));
            chartData.add(point);
        }
        return chartData;
    }

    public List<Map<String, Object>> generatePieChart(List<String> labels, List<Number> data) {
        List<Map<String, Object>> chartData = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            Map<String, Object> slice = new HashMap<>();
            slice.put("label", labels.get(i));
            slice.put("value", data.get(i));
            slice.put("color", getColor(i));
            chartData.add(slice);
        }
        return chartData;
    }

    public List<Map<String, Object>> generateLineChart(List<String> labels, List<Number> data) {
        List<Map<String, Object>> chartData = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            Map<String, Object> point = new HashMap<>();
            point.put("x", labels.get(i));
            point.put("y", data.get(i));
            chartData.add(point);
        }
        return chartData;
    }

    private String getColor(int index) {
        String[] colors = {"#FF6384", "#36A2EB", "#FFCE56", "#4BC0C0", "#9966FF", "#FF9F40", "#FF6384"};
        return colors[index % colors.length];
    }
}

