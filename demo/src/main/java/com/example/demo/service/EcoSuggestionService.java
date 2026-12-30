package com.example.demo.service;

import com.example.demo.repository.ReportingRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EcoSuggestionService {
    private final ReportingRepository reportingRepository;

    public EcoSuggestionService(ReportingRepository reportingRepository) {
        this.reportingRepository = reportingRepository;
    }

    public String getPersonalizedSuggestion(Long userId) {
        try {
            if (userId == null) {
                return "Invalid user ID provided.";
            }
            
            List<Object[]> results = reportingRepository.findHighestImpactActivity(userId);
            
            if (results == null || results.isEmpty()) {
                return "Log some activities to get personalized tips!";
            }
            
            String topActivityType = (String) results.get(0)[0];
            return getDefaultSuggestion(topActivityType);
        } catch (Exception e) {
            return "Unable to generate suggestions at this time.";
        }
    }
    
    private String getDefaultSuggestion(String activityType) {
        return switch (activityType.toLowerCase()) {
            case "driving" -> "Consider carpooling or using public transport to reduce emissions.";
            case "electricity" -> "Switch to LED bulbs and unplug devices when not in use.";
            case "heating" -> "Lower your thermostat by 1-2 degrees to save energy.";
            default -> "Great job tracking your activities! Keep it up.";
        };
    }
}