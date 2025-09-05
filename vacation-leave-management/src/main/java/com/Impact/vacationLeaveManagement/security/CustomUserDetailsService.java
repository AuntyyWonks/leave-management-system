package com.Impact.vacationLeaveManagement.security;

import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/* This is the CustomUserDetailsService class.
 * It implements UserDetailsService interface and provides user-specific details.
 * It uses EmployeeRepository to fetch user information from the database.
 * It also maps the Employee entity to CustomUserDetails for security purposes.
 * 
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {
    
    private final EmployeeRepository employeeRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user details for: {}", username);
        
        Employee employee = employeeRepository.findByEmplId(username)
            .orElseThrow(() -> {
                log.warn("User not found: {}", username);
                return new UsernameNotFoundException("User not found: " + username);
            });
        
        log.debug("User found: {} with role: {}", username, employee.getRole());
        return new CustomUserDetails(employee);
    }
}