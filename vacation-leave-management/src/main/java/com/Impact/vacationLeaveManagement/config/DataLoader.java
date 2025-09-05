package com.Impact.vacationLeaveManagement.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.LeaveRequest;
import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import com.Impact.vacationLeaveManagement.model.Roles;
import com.Impact.vacationLeaveManagement.repository.EmployeeRepository;

import java.time.Instant;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {
    
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        if (employeeRepository.count() == 0) {
            initializeDefaultUsers();
        }
    }
    
    private void initializeDefaultUsers() {
        log.info("Initializing default users...");
        
        // Create default manager
        Employee manager = Employee.builder()
                .emplId("MGR001")
                .passwordHash(passwordEncoder.encode("manager123"))
                .firstName("Tankiso")
                .lastName("Montse")
                .role(Roles.MANAGER)
                .vacationDaysRemaining(25)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        
        employeeRepository.save(manager);

        LeaveRequest leaveRequest = LeaveRequest.builder()
                .employeeId(manager)
                .vacationStartDate(LocalDate.now())
                .vacationEndDate(LocalDate.now().plusDays(7))
                .status(LeaveStatus.PENDING)
                .build();

        // Create default employee
        Employee employee = Employee.builder()
                .emplId("EMP001")
                .passwordHash(passwordEncoder.encode("employee123"))
                .firstName("Claudia")
                .lastName("Smith")
                .role(Roles.EMPLOYEE)
                .vacationDaysRemaining(25)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        
        employeeRepository.save(employee);

        LeaveRequest employeeLeaveRequest = LeaveRequest.builder()
                .employeeId(employee)
                .vacationStartDate(LocalDate.now())
                .vacationEndDate(LocalDate.now().plusDays(7))
                .status(LeaveStatus.PENDING)
                .build();
    }
}