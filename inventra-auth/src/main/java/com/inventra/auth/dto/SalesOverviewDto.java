package com.inventra.auth.dto;

import java.util.List;

public class SalesOverviewDto {
    private int year;
    private List<SalesPointDto> points;

    public SalesOverviewDto() {
    }

    public SalesOverviewDto(int year, List<SalesPointDto> points) {
        this.year = year;
        this.points = points;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public List<SalesPointDto> getPoints() {
        return points;
    }

    public void setPoints(List<SalesPointDto> points) {
        this.points = points;
    }
}
