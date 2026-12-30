package com.example.demo.dto;

import java.util.List;

public class ReportResponse {
    private double total;
    private List<CategoryBreakdown> breakdown;

    public ReportResponse(double total, List<CategoryBreakdown> breakdown) {
        this.total = total;
        this.breakdown = breakdown;
    }

    public double getTotal() { return total; }
    public List<CategoryBreakdown> getBreakdown() { return breakdown; }
}
