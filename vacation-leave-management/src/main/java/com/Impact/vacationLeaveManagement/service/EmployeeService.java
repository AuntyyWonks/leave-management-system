package com.Impact.vacationLeaveManagement.service;

import com.Impact.vacationLeaveManagement.dto.RegisterRequest;
import com.Impact.vacationLeaveManagement.exception.EmployeeAlreadyExistsException;
import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/*
 * Service class for managing employees.
 * Provides methods for creating and retrieving employee records.
 * Handles employee-related business logic.
 * 
 */

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates a new employee.
     *
     * @param registerRequest the registration request containing employee details
     * @return the created employee
     * @throws EmployeeAlreadyExistsException if an employee with the same ID already exists
     */

    public Employee createEmployee(RegisterRequest registerRequest) {
        if (employeeRepository.findByEmplId(registerRequest.getEmplId()).isPresent()) {
            throw new EmployeeAlreadyExistsException("Employee ID already exists: " + registerRequest.getEmplId());
        }

        Employee employee = Employee.builder()
                .emplId(registerRequest.getEmplId())
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .role(registerRequest.getRole())
                .vacationDaysRemaining(30)
                .passwordHash(passwordEncoder.encode(registerRequest.getPassword()))
                .build();

        return employeeRepository.save(employee);
    }

    /**
     * Finds an employee by their employee ID.
     *
     * @param emplId the employee ID
     * @return an Optional containing the employee if found, or empty if not found
     */
    @Transactional(readOnly = true)
    public Optional<Employee> findByEmplId(String emplId) {
        return employeeRepository.findByEmplId(emplId);
    }
}