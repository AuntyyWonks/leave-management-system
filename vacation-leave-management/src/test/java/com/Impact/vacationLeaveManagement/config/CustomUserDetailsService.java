package com.Impact.vacationLeaveManagement.config;

import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.Roles;
import com.Impact.vacationLeaveManagement.repository.EmployeeRepository;
import com.Impact.vacationLeaveManagement.security.CustomUserDetails;
import com.Impact.vacationLeaveManagement.security.CustomUserDetailsService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/*
 * Unit tests for CustomUserDetailsService
 * These tests verify the behavior of authentication-related methods.
 */

class CustomUserDetailsServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private Employee mockEmployee;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        mockEmployee = new Employee();
        mockEmployee.setEmplId("EMP001");
        mockEmployee.setFirstName("Chloe");
        mockEmployee.setLastName("Evans");
        mockEmployee.setRole(Roles.EMPLOYEE);
        mockEmployee.setPasswordHash("$2a$10$password");
    }

    @Test
    void loadUserByUsername_existingUser_returnsCustomUserDetails() {
        when(employeeRepository.findByEmplId("EMP001")).thenReturn(Optional.of(mockEmployee));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("EMP001");

        assertThat(userDetails).isInstanceOf(CustomUserDetails.class);
        assertThat(userDetails.getUsername()).isEqualTo(mockEmployee.getEmplId());
        assertThat(userDetails.getPassword()).isEqualTo(mockEmployee.getPasswordHash());
        verify(employeeRepository, times(1)).findByEmplId("EMP001");
    }

    @Test
    void loadUserByUsername_nonExistingUser_throwsUsernameNotFoundException() {
        when(employeeRepository.findByEmplId("UNKNOWN")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("UNKNOWN")
        );

        assertThat(exception.getMessage()).isEqualTo("User not found: UNKNOWN");
        verify(employeeRepository, times(1)).findByEmplId("UNKNOWN");
    }
}
