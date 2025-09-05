package com.Impact.vacationLeaveManagement.config;

import com.Impact.vacationLeaveManagement.security.CustomUserDetailsService;
import com.Impact.vacationLeaveManagement.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Bean
    // Password encoder bean - for hashing passwords
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    // Authentication provider bean - for authenticating users
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
    
    @Bean
    // Authentication manager bean - for managing authentication
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {        
        return config.getAuthenticationManager();
    }
    
    @Bean
    // Security filter chain bean - for configuring security filters
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                // Public endpoints
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                
                // Employee endpoints
                .requestMatchers(HttpMethod.GET, "/api/employee/**").hasAnyAuthority("EMPLOYEE", "MANAGER")
                .requestMatchers(HttpMethod.POST, "/api/employee/**").hasAnyAuthority("EMPLOYEE", "MANAGER")
                .requestMatchers(HttpMethod.PUT, "/api/employee/**").hasAnyAuthority("EMPLOYEE", "MANAGER")
                // Manager endpoints
                .requestMatchers(HttpMethod.GET, "/api/manager/**").hasAuthority("MANAGER")
                .requestMatchers(HttpMethod.POST, "/api/manager/**").hasAuthority("MANAGER")
                .requestMatchers(HttpMethod.PUT, "/api/manager/**").hasAuthority("MANAGER")
                .requestMatchers(HttpMethod.DELETE, "/api/manager/**").hasAuthority("MANAGER")

                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        // For H2 Console access
        http.headers(headers -> headers.frameOptions().disable());
        return http.build();
    }
}