// File: src/main/java/com/example/demo/dto/LeaderboardEntry.java

package com.example.demo.dto;

// Note: You may need to add Lombok dependency for @Data, 
// otherwise manually add constructor, getters, and setters.
// import lombok.Data; 

// @Data 
public class LeaderboardEntry {
    
    @SuppressWarnings("unused")
    private Long userId;
    @SuppressWarnings("unused")
    private String name;
    @SuppressWarnings("unused")
    private Double totalCo2Kg; // Use Double to align with calculatedCo2Kg

    // Manually adding required methods if Lombok is not used:
    public LeaderboardEntry(Long userId, String name, Double totalCo2Kg) {
        this.userId = userId;
        this.name = name;
        this.totalCo2Kg = totalCo2Kg;
    }
    
    // Getters and Setters omitted for brevity but required if @Data is not used
    // ...
}
