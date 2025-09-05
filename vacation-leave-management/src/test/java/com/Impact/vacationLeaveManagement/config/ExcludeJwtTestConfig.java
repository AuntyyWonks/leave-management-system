package com.Impact.vacationLeaveManagement.config;

import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.Roles;
import com.Impact.vacationLeaveManagement.security.CustomUserDetails;
import com.Impact.vacationLeaveManagement.security.CustomUserDetailsService;
import com.Impact.vacationLeaveManagement.security.JwtAuthenticationFilter;
import com.Impact.vacationLeaveManagement.service.JwtTokenService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.mockito.Mockito;

@TestConfiguration
@EnableWebSecurity
public class ExcludeJwtTestConfig {

    @Bean
    @Primary
    public JwtTokenService jwtTokenService() {
        return Mockito.mock(JwtTokenService.class);
    }

    @Bean
    @Primary
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenService jwtTokenService,
                                                           CustomUserDetailsService userDetailsService) {
        return new JwtAuthenticationFilter(jwtTokenService, userDetailsService);
    }

    @Bean
    @Primary
    public CustomUserDetailsService customUserDetailsService() {
        return Mockito.mock(CustomUserDetailsService.class);
    }

    @Bean
    @Primary
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Primary
    public UserDetailsService testUserDetailsService() {
        return username -> {
            Employee employee = new Employee();
            switch (username) {
                case "manager" -> {
                    employee.setEmplId("MGR001");
                    employee.setFirstName("Naomi");
                    employee.setLastName("Raine");
                    employee.setRole(Roles.MANAGER);
                    employee.setPasswordHash("$2a$10$password");
                }
                case "employee" -> {
                    employee.setEmplId("EMP001");
                    employee.setFirstName("Chloe");
                    employee.setLastName("Evans");
                    employee.setRole(Roles.EMPLOYEE);
                    employee.setPasswordHash("$2a$10$password");
                }
                default -> throw new UsernameNotFoundException("User not found: " + username);
            }
            return new CustomUserDetails(employee);
        };
    }

    @Bean
    @Primary
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Use hasAuthority instead of hasRole because JWT stores full authority names
                        .requestMatchers("/api/manager/**").hasAuthority("MANAGER")
                        .requestMatchers("/api/employee/**").hasAnyAuthority("EMPLOYEE", "MANAGER")
                        .anyRequest().authenticated())
                .build();
    }
}
