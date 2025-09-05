package com.Impact.vacationLeaveManagement.controller;

import com.Impact.vacationLeaveManagement.dto.LoginRequest;
import com.Impact.vacationLeaveManagement.dto.RegisterRequest;
import com.Impact.vacationLeaveManagement.security.CustomUserDetails;
import com.Impact.vacationLeaveManagement.service.EmployeeService;
import com.Impact.vacationLeaveManagement.exception.EmployeeAlreadyExistsException;
import com.Impact.vacationLeaveManagement.service.JwtTokenService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
 * This class handles authentication-related requests.
 * It provides endpoints for user login and registration.
 * It uses Spring Security for authentication and authorization.
 * 
 */

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final EmployeeService employeeService;
    private final JwtTokenService jwtTokenService;

    // Login endpoint
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmplId(),
                            loginRequest.getPassword()
                    )
            );
            // Get user details from the authentication object
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String token = jwtTokenService.generateToken(userDetails);

            // The token for the user is returned in the response
            return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "employeeId", loginRequest.getEmplId(),
                    "token", token,
                    "roles", userDetails.getEmployee().getRole()
            ));

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid login credentials"));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Authentication failed"));
        }
    }

    // Registration endpoint
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            employeeService.createEmployee(registerRequest); // Create a new employee

            return ResponseEntity.ok(Map.of(
                    "message", "Employee registered successfully",
                    "employeeId", registerRequest.getEmplId()
            ));

        // Using custom exceptions to handle registration errors
        } catch (EmployeeAlreadyExistsException e) {
            return ResponseEntity.status(409).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Registration failed: {}", registerRequest.getEmplId(), e);
            return ResponseEntity.status(500).body(Map.of("error", "Registration failed: An unexpected error occurred"));
        }
    } 
}
