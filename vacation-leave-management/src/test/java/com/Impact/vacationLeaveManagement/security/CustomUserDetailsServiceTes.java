package com.Impact.vacationLeaveManagement.security;

import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.Roles;
import com.Impact.vacationLeaveManagement.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/*
 * Test cases for loading user details by username
 */

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setEmplId("EMP001");
        employee.setFirstName("Tankiso");
        employee.setLastName("Montse");
        employee.setPasswordHash("$2a$10$hashedPassword");
        employee.setRole(Roles.EMPLOYEE);
    }

    @Test
    void testLoadUserByUsername_UserExists() {
        
        String username = "EMP001";
        when(employeeRepository.findByEmplId(username)).thenReturn(Optional.of(employee));
        
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
        
        assertThat(userDetails).isNotNull();
        assertThat(userDetails).isInstanceOf(CustomUserDetails.class);
        
        CustomUserDetails customUserDetails = (CustomUserDetails) userDetails;
        assertThat(customUserDetails.getUsername()).isEqualTo("EMP001");
        assertThat(customUserDetails.getPassword()).isEqualTo("$2a$10$hashedPassword");
        assertThat(customUserDetails.getEmployee()).isEqualTo(employee);
        
        verify(employeeRepository).findByEmplId(username);
    }

    @Test
    void testLoadUserByUsername_ManagerRole() {
        String username = "MGR001";
        employee.setEmplId("MGR001");
        employee.setRole(Roles.MANAGER);
        when(employeeRepository.findByEmplId(username)).thenReturn(Optional.of(employee));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
        
        assertThat(userDetails).isNotNull();
        CustomUserDetails customUserDetails = (CustomUserDetails) userDetails;
        assertThat(customUserDetails.getEmployee().getRole()).isEqualTo(Roles.MANAGER);
        assertThat(customUserDetails.getAuthorities())
            .extracting("authority")
            .containsExactly("MANAGER");
        
        verify(employeeRepository).findByEmplId(username);
    }

    @Test
    void testLoadUserByUsername_UserNotFound() {
        
        String username = "NONEXISTENT";
        when(employeeRepository.findByEmplId(username)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(username))
            .isInstanceOf(UsernameNotFoundException.class)
            .hasMessage("User not found: NONEXISTENT");
        
        verify(employeeRepository).findByEmplId(username);
    }

    @Test
    void testLoadUserByUsername_NullUsername() {
        
        String username = null;
        when(employeeRepository.findByEmplId(null)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(username))
            .isInstanceOf(UsernameNotFoundException.class)
            .hasMessage("User not found: null");
        
        verify(employeeRepository).findByEmplId(null);
    }

    @Test
    void testLoadUserByUsername_EmptyUsername() {
        
        String username = "";
        when(employeeRepository.findByEmplId("")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(username))
            .isInstanceOf(UsernameNotFoundException.class)
            .hasMessage("User not found: ");
        
        verify(employeeRepository).findByEmplId("");
    }

    @Test
    void testLoadUserByUsername_RepositoryThrowsException() {
        
        String username = "EMP001";
        when(employeeRepository.findByEmplId(username))
            .thenThrow(new RuntimeException("Database connection failed"));

        assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(username))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Database connection failed");
        
        verify(employeeRepository).findByEmplId(username);
    }

    @Test
    void testLoadUserByUsername_VerifyRepositoryInteraction() {
        
        String username = "EMP001";
        when(employeeRepository.findByEmplId(username)).thenReturn(Optional.of(employee));
        
        customUserDetailsService.loadUserByUsername(username);
        
        verify(employeeRepository, times(1)).findByEmplId(username);
        verify(employeeRepository).findByEmplId("EMP001");
    }

    @Test
    void testLoadUserByUsername_MultipleCalls() {
        String username1 = "EMP001";
        String username2 = "EMP002";

        Employee employee2 = new Employee();
        employee2.setEmplId("EMP002");
        employee2.setPasswordHash("$2a$10$anotherHash");
        employee2.setRole(Roles.MANAGER);
        
        when(employeeRepository.findByEmplId(username1)).thenReturn(Optional.of(employee));
        when(employeeRepository.findByEmplId(username2)).thenReturn(Optional.of(employee2));
        
        UserDetails userDetails1 = customUserDetailsService.loadUserByUsername(username1);
        UserDetails userDetails2 = customUserDetailsService.loadUserByUsername(username2);

        assertThat(userDetails1.getUsername()).isEqualTo("EMP001");
        assertThat(userDetails2.getUsername()).isEqualTo("EMP002");
        
        CustomUserDetails customDetails1 = (CustomUserDetails) userDetails1;
        CustomUserDetails customDetails2 = (CustomUserDetails) userDetails2;
        
        assertThat(customDetails1.getEmployee().getRole()).isEqualTo(Roles.EMPLOYEE);
        assertThat(customDetails2.getEmployee().getRole()).isEqualTo(Roles.MANAGER);

        verify(employeeRepository).findByEmplId(username1);
        verify(employeeRepository).findByEmplId(username2);
    }

    @Test
    void testLoadUserByUsername_WithSpecialCharacters() {
        String username = "EMP@001";
        employee.setEmplId("EMP@001");
        when(employeeRepository.findByEmplId(username)).thenReturn(Optional.of(employee));
        
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

        assertThat(userDetails.getUsername()).isEqualTo("EMP@001");
        verify(employeeRepository).findByEmplId(username);
    }

    @Test
    void testImplementsUserDetailsService() {
        // Verify that the service implements the Spring Security interface
        assertThat(customUserDetailsService).isInstanceOf(org.springframework.security.core.userdetails.UserDetailsService.class);
    }

    @Test
    void testLoadUserByUsername_ReturnsCorrectType() {
        String username = "EMP001";
        when(employeeRepository.findByEmplId(username)).thenReturn(Optional.of(employee));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

    
        assertThat(userDetails).isInstanceOf(UserDetails.class);
        assertThat(userDetails).isInstanceOf(CustomUserDetails.class);
        
        assertThat(userDetails.getUsername()).isNotNull();
        assertThat(userDetails.getPassword()).isNotNull();
        assertThat(userDetails.getAuthorities()).isNotNull();
        assertThat(userDetails.isAccountNonExpired()).isTrue();
        assertThat(userDetails.isAccountNonLocked()).isTrue();
        assertThat(userDetails.isCredentialsNonExpired()).isTrue();
        assertThat(userDetails.isEnabled()).isTrue();
    }
}