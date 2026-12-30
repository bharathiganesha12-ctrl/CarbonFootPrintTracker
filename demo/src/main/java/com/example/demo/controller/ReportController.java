package com.example.demo.controller;

import java.security.Principal; // Import for authentication details
import java.util.List;
 

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LeaderboardEntry;
import com.example.demo.dto.ReportResponse; // <-- NEW IMPORT
import com.example.demo.service.EcoSuggestionService;
import com.example.demo.service.ReportingService;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:8080")
public class ReportController {
    
    private final ReportingService reportingService;
    @SuppressWarnings("unused")
    private final EcoSuggestionService suggestionService;

    // Constructor injection
    public ReportController(ReportingService reportingService, EcoSuggestionService suggestionService) {
        this.reportingService = reportingService;
        this.suggestionService = suggestionService;
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<LeaderboardEntry>> getLeaderboard() { 
        try {
            List<LeaderboardEntry> leaderboard = reportingService.getLeaderboardData();
            // This ensures a clean JSON array is returned even if empty
            return ResponseEntity.ok(leaderboard); 
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Endpoint to fetch the carbon footprint summary report for the logged-in user.
     * @param principal Provides details about the currently logged-in user.
     * @return The carbon report (total CO2 and category breakdown).
     */
    @GetMapping("/summary")
    // 1. Update return type to use the ReportResponse DTO
    public ResponseEntity<ReportResponse> getSummary(Principal principal) { 
        try {
            // NOTE: You must implement actual logic to get the user ID from the principal.
            // Assuming your principal name is the username, you'd look it up, 
            // but for now, we use a placeholder or assume the user is logged in.
            // Example Placeholder (replace this with real security logic):
            // Long userId = 1L; 
            
            // To be more correct, if your security system provides the ID directly:
            // Long userId = Long.valueOf(principal.getName()); 
            
            // TEMPORARY: Assuming user ID 1 for quick testing.
            Long userId = 1L;


            // 2. Call the service method
            ReportResponse report = reportingService.generateUserReport(userId); 

            // 3. Return the structured DTO
            return ResponseEntity.ok(report);

        } catch (Exception e) {
            // Log the error for debugging
            e.printStackTrace(); 
            // Return an error response
            return ResponseEntity.internalServerError().build();
        }
    }

    // (Existing Suggestions method remains here)// ...
}