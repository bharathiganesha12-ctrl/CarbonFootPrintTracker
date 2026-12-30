package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data; //
import java.time.LocalDate;

@Entity
@Table(name = "ActivityLog")
@Data
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer logId;

    // Foreign Key mapping to User
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private LocalDate logDate;

    // Maps to the activity_type column (the FK to EmissionFactor's PK)
    @Column(name = "activity_type", nullable = false) 
    private String activityType;

    private double quantityLogged;

    // This value is calculated and set by the MySQL BEFORE INSERT TRIGGER
    private Double calculatedCo2Kg; 
}