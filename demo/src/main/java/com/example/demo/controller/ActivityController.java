// File: src/main/java/com/example/demo/controller/ActivityController.java
package com.example.demo.controller;

import com.example.demo.model.ActivityLog;
import com.example.demo.service.CarbonCalculationService;
import com.example.demo.service.ReportingService;
import com.example.demo.dto.ActivityLogRequest;
import com.example.demo.dto.ReportResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/activity")
@CrossOrigin(origins = "http://localhost:8080")
public class ActivityController {

    private final CarbonCalculationService calculationService;
    private final ReportingService reportingService;

    public ActivityController(CarbonCalculationService calculationService,
                              ReportingService reportingService) {
        this.calculationService = calculationService;
        this.reportingService = reportingService;
    }

    // ================================================================
    // OLD ENDPOINT (log activity manually)
    // ================================================================
    @PostMapping("/log/{userId}")
    public ResponseEntity<?> logNewActivity(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> payload) {

        try {
            String category = payload.get("category").toString();
            String subCategory = payload.get("subCategory").toString();
            double value = Double.parseDouble(payload.get("activityValue").toString());
            
            // Create ActivityLogRequest for service
            ActivityLogRequest req = new ActivityLogRequest();
            req.setActivityType(category + "-" + subCategory);
            req.setQuantityLogged(value);
            
            ActivityLog logged = calculationService.logActivity(userId, req);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Activity logged successfully");
            response.put("carbonEmission", logged.getCalculatedCo2Kg());
            response.put("activityId", logged.getLogId());
            
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid input: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to log activity: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    // Test endpoint
    @GetMapping("/test")
    public ResponseEntity<?> test() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "API is working!");
        return ResponseEntity.ok(response);
    }

    // Endpoint moved to TestController to avoid conflicts

    // ================================================================
    // NEW ENDPOINT: /api/activity/report/{userId}
    // Returns: total emissions + category breakdown
    // ================================================================
    @GetMapping("/report/{userId}")
    public ResponseEntity<?> getUserReport(@PathVariable Long userId) {

        try {
            ReportResponse report = reportingService.generateUserReport(userId);
            return ResponseEntity.ok(report);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error generating report: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    // ================================================================
    // GET ACTIVITY CATEGORIES AND UNITS
    // ================================================================
    @GetMapping("/categories")
    public ResponseEntity<?> getActivityCategories() {
        Map<String, Object> categories = new HashMap<>();
        
        Map<String, String> transportation = new HashMap<>();
        transportation.put("Car-Gasoline", "km");
        transportation.put("Car-Diesel", "km");
        transportation.put("Bus", "km");
        transportation.put("Train", "km");
        transportation.put("Flight-Domestic", "km");
        transportation.put("Motorcycle", "km");
        
        Map<String, String> energy = new HashMap<>();
        energy.put("Electricity", "kWh");
        energy.put("Natural-Gas", "m³");
        energy.put("Heating-Oil", "liters");
        energy.put("Solar-Panel", "kWh");
        
        Map<String, String> food = new HashMap<>();
        food.put("Beef", "kg");
        food.put("Chicken", "kg");
        food.put("Fish", "kg");
        food.put("Vegetables", "kg");
        food.put("Dairy", "kg");
        
        Map<String, String> water = new HashMap<>();
        water.put("Tap-Water", "liters");
        water.put("Bottled-Water", "liters");
        water.put("Shower", "minutes");
        water.put("Dishwasher", "cycles");
        
        categories.put("Transportation", transportation);
        categories.put("Energy", energy);
        categories.put("Food", food);
        categories.put("Water", water);
        
        return ResponseEntity.ok(categories);
    }
    
    // ================================================================
    // GET USER ACTIVITY SUMMARY
    // ================================================================
    @GetMapping("/summary/{userId}")
    public ResponseEntity<?> getUserActivitySummary(@PathVariable Long userId) {
        try {
            ReportResponse report = reportingService.generateUserReport(userId);
            
            Map<String, Object> summary = new HashMap<>();
            double totalEmissions = report.getTotal();
            
            summary.put("totalEmissions", totalEmissions);
            summary.put("monthlyEmissions", totalEmissions);
            summary.put("dailyAverage", totalEmissions / 30.0);
            summary.put("carbonSaved", Math.max(0, 100.0 - totalEmissions));
            
            // Convert breakdown list to map and group by main category
            Map<String, Double> categoryMap = new HashMap<>();
            if (report.getBreakdown() != null && !report.getBreakdown().isEmpty()) {
                for (var item : report.getBreakdown()) {
                    String category = item.getCategory();
                    // Extract main category from activity type (e.g., "Transportation-Car" -> "Transportation")
                    if (category.contains("-")) {
                        category = category.split("-")[0];
                    }
                    categoryMap.merge(category, item.getTotalEmissions(), (a, b) -> a + b);
                }
            } else {
                // Return sample data if no activities found
                categoryMap.put("Transportation", 0.0);
                categoryMap.put("Energy", 0.0);
                categoryMap.put("Consumption", 0.0);
            }
            
            summary.put("categoryBreakdown", categoryMap);
            
            System.out.println("Summary response: " + summary); // Debug log
            return ResponseEntity.ok(summary);
            
        } catch (Exception e) {
            System.err.println("Error in getUserActivitySummary: " + e.getMessage());
            e.printStackTrace();
            
            // Return empty but valid structure
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalEmissions", 0.0);
            summary.put("monthlyEmissions", 0.0);
            summary.put("dailyAverage", 0.0);
            summary.put("carbonSaved", 100.0);
            
            Map<String, Double> emptyCategories = new HashMap<>();
            emptyCategories.put("Transportation", 0.0);
            emptyCategories.put("Energy", 0.0);
            emptyCategories.put("Consumption", 0.0);
            summary.put("categoryBreakdown", emptyCategories);
            
            return ResponseEntity.ok(summary);
        }
    }
    
    @GetMapping("/recent/{userId}")
    public ResponseEntity<?> getRecentActivities(@PathVariable Long userId) {
        try {
            // This would typically fetch from ActivityLogRepository
            // For now, return empty list since we don't have the repository injected
            return ResponseEntity.ok(new java.util.ArrayList<Object>());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error fetching activities: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
