package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer; 

/**
 * Main configuration class for Spring Security.
 */
@Configuration
// @EnableWebSecurity // Temporarily disabled
public class SecurityConfig {

    // ==================== 1. SECURITY FILTER CHAIN (Authorization) ====================
    
    /**
     * Defines the security rules for HTTP requests.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/**", "/health", "/**/*.html", "/css/**", "/js/**", "/static/**").permitAll()
                .anyRequest().permitAll() // Temporarily allow all requests
            )
            .formLogin(form -> form
                .loginPage("/login.html")
                .permitAll()
                .defaultSuccessUrl("/index.html", true)
            );
            
        return http.build();
    }
    
    // ==================== 2. AUTHENTICATION MANAGER (Login Processor) ====================

    /**
     * Exposes the AuthenticationManager bean, which is used in AuthController 
     * to perform the actual login (username/password check).
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
    
    // ==================== 3. PASSWORD ENCODER (Hashing) ====================
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}