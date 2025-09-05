package com.Impact.vacationLeaveManagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
 * This class represents a request for user login.
 * It contains the necessary information for the login process.
 * It uses Lombok annotations for boilerplate code reduction.
 * 
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    
    @NotBlank(message = "Employee ID is required")
    private String emplId;
    
    @NotBlank(message = "Password is required")
    private String password;
}