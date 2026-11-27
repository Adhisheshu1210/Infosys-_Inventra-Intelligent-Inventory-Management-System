package com.inventra.auth.dto;

import java.math.BigDecimal;

public class DashboardSummaryDto {
    private long totalProducts;
    private long totalSuppliers;
    private long totalTransactions;
    private BigDecimal totalRevenue;

    public DashboardSummaryDto() {
    }

    public DashboardSummaryDto(long totalProducts, long totalSuppliers, long totalTransactions, BigDecimal totalRevenue) {
        this.totalProducts = totalProducts;
        this.totalSuppliers = totalSuppliers;
        this.totalTransactions = totalTransactions;
        this.totalRevenue = totalRevenue;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getTotalSuppliers() {
        return totalSuppliers;
    }

    public void setTotalSuppliers(long totalSuppliers) {
        this.totalSuppliers = totalSuppliers;
    }

    public long getTotalTransactions() {
        return totalTransactions;
    }

    public void setTotalTransactions(long totalTransactions) {
        this.totalTransactions = totalTransactions;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}
