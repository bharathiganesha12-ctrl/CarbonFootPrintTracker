// File: src/main/java/com/example/demo/service/CarbonCalculationService.java
package com.example.demo.service;
import java.time.LocalDate;
import com.example.demo.model.ActivityLog;
import com.example.demo.model.User;
import com.example.demo.repository.ActivityLogRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.dto.ActivityLogRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarbonCalculationService {
    // Encapsulation: Fields are private and final
    private final ActivityLogRepository logRepository;
    private final UserRepository userRepository;

    // Dependency Injection
    public CarbonCalculationService(ActivityLogRepository logRepository, UserRepository userRepository) {
        this.logRepository = logRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ActivityLog logActivity(final Long userId, ActivityLogRequest request) { 
        
        // 1. Validation check (If @Positive fails, Controller catches IllegalArgumentException)
        if (request.getQuantityLogged() <= 0) {
              throw new IllegalArgumentException("Quantity must be positive.");
        }
        
        // 2. Load the User entity (Data Retrieval Logic)
        @SuppressWarnings("null")
        User user = userRepository.findById(userId)
            // Abstraction: Throws a clean RuntimeException instead of dealing with database specifics
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // 3. Create the persistence entity (Mapping DTO to Entity)
        ActivityLog newLog = new ActivityLog();
        newLog.setUser(user);
        newLog.setLogDate(LocalDate.now()); 
        newLog.setActivityType(request.getActivityType()); 
        newLog.setQuantityLogged(request.getQuantityLogged()); 

        // 4. Save (Data Persistence Logic)
        return logRepository.save(newLog);
    }
}