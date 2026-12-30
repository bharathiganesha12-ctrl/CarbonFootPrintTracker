package com.example.demo.service;

import com.example.demo.dto.CategoryBreakdown;
import com.example.demo.dto.LeaderboardEntry;
import com.example.demo.dto.ReportResponse;
import com.example.demo.model.ActivityLog;
import com.example.demo.repository.ActivityLogRepository;
import com.example.demo.repository.ReportingRepository;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportingService {

    private final ActivityLogRepository logRepository;
    private final ReportingRepository reportingRepository;

    /**
     * Constructor injection for required repositories.
     * @param logRepository Repository for user activity logs.
     * @param reportingRepository Repository for aggregated reporting (like the leaderboard).
     */
    public ReportingService(ActivityLogRepository logRepository, ReportingRepository reportingRepository) {
        this.logRepository = logRepository;
        this.reportingRepository = reportingRepository;
    }

    // ==================== USER REPORT GENERATION =====================
    /**
     * Generates a comprehensive carbon footprint report for a specific user.
     * Includes total emissions and a breakdown by activity type.
     * * @param userId The ID of the user.
     * @return ReportResponse containing the total and category breakdown.
     */
    public ReportResponse generateUserReport(Long userId) {

        // 1. Fetch all activity logs for the user.
        List<ActivityLog> logs = logRepository.findByUserUserId(userId);

        // Defensive check: If no logs are found, return a zeroed-out report.
        if (logs.isEmpty()) {
            // Using Collections.emptyList() is cleaner than List.of() for an empty list.
            return new ReportResponse(0.0, Collections.emptyList()); 
        }

        // Helper function to safely get CO2 value or 0.0 if null.
        java.util.function.ToDoubleFunction<ActivityLog> safeCo2Extractor = 
            log -> log.getCalculatedCo2Kg() != null ? log.getCalculatedCo2Kg() : 0.0;


        // 2. Calculate Total Emissions.
        double total = logs.stream()
                .mapToDouble(safeCo2Extractor)
                .sum();

        // 3. Group and Sum Emissions by Activity Type.
        Map<String, Double> grouped = logs.stream()
                .collect(Collectors.groupingBy(
                        ActivityLog::getActivityType,
                        Collectors.summingDouble(safeCo2Extractor)
                ));

        // 4. Convert the Map to the CategoryBreakdown DTO List.
        List<CategoryBreakdown> breakdown = grouped.entrySet().stream()
                .map(e -> new CategoryBreakdown(e.getKey(), e.getValue()))
                // Using .toList() from Java 16+ is more concise than .collect(Collectors.toList())
                .toList(); 

        // 5. Return the final report response.
        return new ReportResponse(total, breakdown);
    }

    // ==================== GLOBAL LEADERBOARD =====================
    /**
     * Fetches the global lifetime carbon footprint leaderboard data.
     *
     * @return List of LeaderboardEntry DTOs.
     */
    public List<LeaderboardEntry> getLeaderboardData() {

        // 1. Fetch raw data from the custom ReportingRepository (likely a native/JPQL query).
        List<Object[]> raw = reportingRepository.getLifetimeLeaderboard();

        // 2. Map the raw Object[] array results to the LeaderboardEntry DTO.
        return raw.stream()
                .map(row -> new LeaderboardEntry(
                        // Casting to Number and extracting the value is the safest way for JDBC results
                        ((Number) row[0]).longValue(),      // user_id
                        row[1].toString(),                  // username (already String)
                        ((Number) row[2]).doubleValue()     // total CO2
                ))
                .toList();
    }
}