package com.example.demo.repository;

import com.example.demo.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    // ✔ REQUIRED for generateUserReport() — fetch logs for a specific user
    List<ActivityLog> findByUserUserId(Long userId);

    // ✔ Highest impact activity query (optional but correct)
    @Query(value = "SELECT activity_type, SUM(calculated_co2_kg) AS total " +
                   "FROM ActivityLog WHERE user_id = ?1 " +
                   "GROUP BY activity_type " +
                   "ORDER BY total DESC LIMIT 1",
           nativeQuery = true)
    List<Object[]> findHighestImpactActivity(Long userId);
}
