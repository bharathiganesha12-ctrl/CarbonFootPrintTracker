package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.HashMap;

@RestController
@CrossOrigin(origins = "http://localhost:8080")
public class TestController {

    private final com.example.demo.service.CarbonCalculationService calculationService;

    public TestController(com.example.demo.service.CarbonCalculationService calculationService) {
        this.calculationService = calculationService;
    }

    @GetMapping("/api/test")
    public ResponseEntity<?> test() {
        Map<String, String> response = new HashMap<String, String>();
        response.put("message", "API is working!");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/activity/calculate")
    public ResponseEntity<?> calculate(@RequestBody Map<String, Object> payload) {
        try {
            String category = payload.get("category").toString();
            String subCategory = payload.get("subCategory").toString();
            double value = Double.parseDouble(payload.get("activityValue").toString());
            
            // Create ActivityLogRequest for service
            com.example.demo.dto.ActivityLogRequest req = new com.example.demo.dto.ActivityLogRequest();
            req.setActivityType(category + "-" + subCategory);
            req.setQuantityLogged(value);
            
            // Use real service with default user ID
            com.example.demo.model.ActivityLog result = calculationService.logActivity(1L, req);
            
            Map<String, Object> response = new HashMap<String, Object>();
            response.put("message", "Activity logged successfully");
            response.put("carbonEmission", result.getCalculatedCo2Kg());
            response.put("activityId", result.getLogId());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<String, String>();
            error.put("error", "Failed to log activity: " + e.getMessage());
            return ResponseEntity.status(org.springframework.http.HttpStatus.BAD_REQUEST).body(error);
        }
    }
}