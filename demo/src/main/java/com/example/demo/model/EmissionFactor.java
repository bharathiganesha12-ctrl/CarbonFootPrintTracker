package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "EmissionFactor")
@Data
@NoArgsConstructor
public class EmissionFactor {
    // Primary Key is the activity_type itself (VARCHAR(50))
    @Id
    @Column(length = 50)
    private String activityType;

    // DECIMAL(10, 4) in SQL
    private double co2PerUnit; 

    private String unitOfMeasure;
}