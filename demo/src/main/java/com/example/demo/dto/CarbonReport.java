package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarbonReport {
    // Total calculated emissions (corresponds to Grand Total)
    private Double grandTotal;

    // Breakdown of emissions by activity type (corresponds to Breakdown by Category)
    private Map<String, Double> breakdownByCategory;
}
