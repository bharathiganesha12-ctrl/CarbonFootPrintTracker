// File: src/main/java/com/example/demo/dto/ActivityLogRequest.java
package com.example.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive; // Use Positive for quantity

@Data
public class ActivityLogRequest {
    
    @NotNull(message = "Activity type cannot be null.")
    private String activityType;

    @NotNull(message = "Quantity logged cannot be null.")
    @Positive(message = "Quantity must be positive.") // Enforces OOP's validation/integrity
    private double quantityLogged;
}