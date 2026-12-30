package com.example.demo.dto;

import lombok.Data; // <-- REQUIRED IMPORT for getters/setters/constructors
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data // <-- This provides the required getName(), getEmail(), getPassword() methods
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationRequest {
    private String name;
    private String email;
    private String password;
}