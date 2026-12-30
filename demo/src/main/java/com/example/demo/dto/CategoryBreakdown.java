package com.example.demo.dto;

public class CategoryBreakdown {
    private String category;
    private double totalEmissions;

    public CategoryBreakdown(String category, double totalEmissions) {
        this.category = category;
        this.totalEmissions = totalEmissions;
    }

    public String getCategory() { return category; }
    public double getTotalEmissions() { return totalEmissions; }
}
