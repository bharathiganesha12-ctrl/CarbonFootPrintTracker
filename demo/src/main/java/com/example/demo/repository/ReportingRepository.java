package com.example.demo.repository;

import com.example.demo.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ReportingRepository extends JpaRepository<ActivityLog, Long> {
    
    @Query(value = "SELECT activity_type, SUM(calculated_co2_kg) AS total " +
                   "FROM ActivityLog WHERE user_id = ?1 GROUP BY activity_type " +
                   "ORDER BY total DESC LIMIT 1", nativeQuery = true)
    List<Object[]> findHighestImpactActivity(Long userId);
    
    @Query(value = "SELECT u.name, SUM(al.calculated_co2_kg) AS total " +
                   "FROM User u JOIN ActivityLog al ON u.user_id = al.user_id " +
                   "GROUP BY u.user_id ORDER BY total ASC LIMIT 10", nativeQuery = true)
    List<Object[]> getLifetimeLeaderboard();
}
