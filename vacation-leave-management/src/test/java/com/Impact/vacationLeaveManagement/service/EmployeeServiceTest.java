package com.Impact.vacationLeaveManagement.service;

import com.Impact.vacationLeaveManagement.dto.RegisterRequest;
import com.Impact.vacationLeaveManagement.exception.EmployeeAlreadyExistsException;
import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.Roles;
import com.Impact.vacationLeaveManagement.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeService employeeService;

    private RegisterRequest registerRequest;
    private Employee existingEmployee;

    @BeforeEach
    void setUp() {
        // Registering a new employee for the test
        registerRequest = RegisterRequest.builder()
                .emplId("EMP001")
                .firstName("Tankiso")
                .lastName("Montse")
                .password("password123")
                .role(Roles.EMPLOYEE)
                .build();

        existingEmployee = Employee.builder()
                .emplId("EMP001")
                .firstName("Tankiso")
                .lastName("Montse")
                .role(Roles.EMPLOYEE)
                .vacationDaysRemaining(30)
                .passwordHash("encodedPassword")
                .build();
    }

    @Test
    @DisplayName("Test creating employee successfully")
    void testCreateEmployee_Success() {

        // if the employee does not exist in the database
        String encodedPassword = "encodedPassword123";
        when(employeeRepository.findByEmplId(registerRequest.getEmplId())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn(encodedPassword);
        when(employeeRepository.save(any(Employee.class))).thenReturn(existingEmployee);

        // When the employee is created
        Employee result = employeeService.createEmployee(registerRequest);

        // Then the employee should be successfully created
        assertThat(result).isNotNull();
        assertThat(result.getEmplId()).isEqualTo("EMP001");
        assertThat(result.getFirstName()).isEqualTo("Tankiso");
        assertThat(result.getLastName()).isEqualTo("Montse");
        assertThat(result.getRole()).isEqualTo(Roles.EMPLOYEE);
        assertThat(result.getVacationDaysRemaining()).isEqualTo(30);

        // Verify that the correct methods were called
        verify(employeeRepository).findByEmplId("EMP001");
        verify(passwordEncoder).encode("password123");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    @DisplayName("Test creating employee verifies employee building")
    void testCreateEmployee_VerifyEmployeeBuilding() {
        // if that the employee does not exist in the database
        String encodedPassword = "encodedPassword123";
        when(employeeRepository.findByEmplId(registerRequest.getEmplId())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn(encodedPassword);
        when(employeeRepository.save(any(Employee.class))).thenReturn(existingEmployee);

        ArgumentCaptor<Employee> employeeCaptor = ArgumentCaptor.forClass(Employee.class);

        // When the employee is created
        employeeService.createEmployee(registerRequest);

        // Then the employee should be successfully created
        verify(employeeRepository).save(employeeCaptor.capture());
        Employee capturedEmployee = employeeCaptor.getValue();

        assertThat(capturedEmployee.getEmplId()).isEqualTo("EMP001");
        assertThat(capturedEmployee.getFirstName()).isEqualTo("Tankiso");
        assertThat(capturedEmployee.getLastName()).isEqualTo("Montse");
        assertThat(capturedEmployee.getRole()).isEqualTo(Roles.EMPLOYEE);
        assertThat(capturedEmployee.getVacationDaysRemaining()).isEqualTo(30);
        assertThat(capturedEmployee.getPasswordHash()).isEqualTo("encodedPassword123");
    }

    @Test
    @DisplayName("Test creating employee handles already existing employee")
    void testCreateEmployee_EmployeeAlreadyExists() {
        // if that the employee already exists in the database
        when(employeeRepository.findByEmplId(registerRequest.getEmplId())).thenReturn(Optional.of(existingEmployee));

        // When the employee is created, it should throw an exception 
        assertThatThrownBy(() -> employeeService.createEmployee(registerRequest))
                .isInstanceOf(EmployeeAlreadyExistsException.class)
                .hasMessage("Employee ID already exists: EMP001");

        // Verify that password encoding and save are not called when employee exists
        verify(employeeRepository).findByEmplId("EMP001");
        verify(passwordEncoder, never()).encode(anyString());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    @DisplayName("Test creating employee ensures password is encoded")
    void testCreateEmployee_PasswordEncoding() {
        // If the employee does not exist in the database
        String rawPassword = "mySecretPassword";
        String encodedPassword = "$2a$10$encodedPasswordHash";
        registerRequest.setPassword(rawPassword);
        
        when(employeeRepository.findByEmplId(registerRequest.getEmplId())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(employeeRepository.save(any(Employee.class))).thenReturn(existingEmployee);
        ArgumentCaptor<Employee> employeeCaptor = ArgumentCaptor.forClass(Employee.class);
        employeeService.createEmployee(registerRequest);

        // The password should be encoded
        verify(passwordEncoder).encode(rawPassword);
        verify(employeeRepository).save(employeeCaptor.capture());
        Employee savedEmployee = employeeCaptor.getValue();
        assertThat(savedEmployee.getPasswordHash()).isEqualTo(encodedPassword);
    }

    @Test
    void testCreateEmployee_DefaultValues() {
        // if the employee does not exist in the database
        when(employeeRepository.findByEmplId(registerRequest.getEmplId())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(employeeRepository.save(any(Employee.class))).thenReturn(existingEmployee);
        ArgumentCaptor<Employee> employeeCaptor = ArgumentCaptor.forClass(Employee.class);
        employeeService.createEmployee(registerRequest);

        // Then the employee should be saved with default values
        verify(employeeRepository).save(employeeCaptor.capture());
        Employee savedEmployee = employeeCaptor.getValue();
        assertThat(savedEmployee.getVacationDaysRemaining()).isEqualTo(30);
    }

    @Test
    @DisplayName("Test creating employee with different names")
    void testCreateEmployee_WithDifferentNames() {
        // if the employee does not exist in the database
        RegisterRequest customRequest = RegisterRequest.builder()
                .emplId("EMP999")
                .firstName("Tarryn")
                .lastName("Arendse")
                .password("password456")
                .role(Roles.EMPLOYEE)
                .build();

        when(employeeRepository.findByEmplId("EMP999")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password456")).thenReturn("encodedPassword456");
        when(employeeRepository.save(any(Employee.class))).thenReturn(existingEmployee);

        ArgumentCaptor<Employee> employeeCaptor = ArgumentCaptor.forClass(Employee.class);
        employeeService.createEmployee(customRequest);

        // Then the employee should be saved with the correct values
        verify(employeeRepository).save(employeeCaptor.capture());
        Employee savedEmployee = employeeCaptor.getValue();

        assertThat(savedEmployee.getEmplId()).isEqualTo("EMP999");
        assertThat(savedEmployee.getFirstName()).isEqualTo("Tarryn");
        assertThat(savedEmployee.getLastName()).isEqualTo("Arendse");
        assertThat(savedEmployee.getPasswordHash()).isEqualTo("encodedPassword456");
        assertThat(savedEmployee.getRole()).isEqualTo(Roles.EMPLOYEE);
    }

    @Test
    @DisplayName("Test finding employee by ID when user exists")
    void testFindByEmplId_UserExists() {
        String emplId = "EMP001";
        when(employeeRepository.findByEmplId(emplId)).thenReturn(Optional.of(existingEmployee));

        Optional<Employee> result = employeeService.findByEmplId(emplId);

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(existingEmployee);
        assertThat(result.get().getEmplId()).isEqualTo("EMP001");

        verify(employeeRepository).findByEmplId(emplId);
    }

    @Test
    @DisplayName("Test finding employee by ID when user does not exist")
    void testFindByEmplId_UserNotFound() {
        String emplId = "NONEXISTENT";
        when(employeeRepository.findByEmplId(emplId)).thenReturn(Optional.empty());

        Optional<Employee> result = employeeService.findByEmplId(emplId);
        assertThat(result).isEmpty();
        verify(employeeRepository).findByEmplId(emplId);
    }

    @Test
    @DisplayName("Test finding employee by ID with null or empty ID")
    void testFindByEmplId_NullId() {
        String emplId = null;
        when(employeeRepository.findByEmplId(null)).thenReturn(Optional.empty());

        Optional<Employee> result = employeeService.findByEmplId(emplId);
        assertThat(result).isEmpty();
        verify(employeeRepository).findByEmplId(null);
    }

    @Test
    @DisplayName("Test finding employee by ID with empty ID")
    void testFindByEmplId_EmptyId() {
        String emplId = "";
        when(employeeRepository.findByEmplId("")).thenReturn(Optional.empty());

        Optional<Employee> result = employeeService.findByEmplId(emplId);
        assertThat(result).isEmpty();
        verify(employeeRepository).findByEmplId("");
    }

    @Test
    @DisplayName("Test creating employee when repository throws exception")
    void testCreateEmployee_RepositoryThrowsException() {
        when(employeeRepository.findByEmplId(registerRequest.getEmplId())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(employeeRepository.save(any(Employee.class))).thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() -> employeeService.createEmployee(registerRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");

        verify(employeeRepository).findByEmplId("EMP001");
        verify(passwordEncoder).encode("password123");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    @DisplayName("Test creating employee when password encoder throws exception")
    void testCreateEmployee_PasswordEncoderThrowsException() {
        // if the employee does not exist
        when(employeeRepository.findByEmplId(registerRequest.getEmplId())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenThrow(new RuntimeException("Encoding error"));

        // Then the employee should not be saved
        assertThatThrownBy(() -> employeeService.createEmployee(registerRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Encoding error");

        verify(employeeRepository).findByEmplId("EMP001");
        verify(passwordEncoder).encode("password123");
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    @DisplayName("Test service annotations")
    void testServiceAnnotations() {
        assertThat(employeeService).isNotNull();
    }

    @Test
    @DisplayName("Test finding employee by ID with multiple calls")
    void testFindByEmplId_MultipleCallsIndependent() {
        String emplId1 = "EMP001";
        String emplId2 = "MGR002";
        
        Employee employee2 = Employee.builder()
                .emplId("MGR002")
                .firstName("Kagiso")
                .lastName("Kubu")
                .role(Roles.MANAGER)
                .build();

        when(employeeRepository.findByEmplId(emplId1)).thenReturn(Optional.of(existingEmployee));
        when(employeeRepository.findByEmplId(emplId2)).thenReturn(Optional.of(employee2));

        Optional<Employee> result1 = employeeService.findByEmplId(emplId1);
        Optional<Employee> result2 = employeeService.findByEmplId(emplId2);

        assertThat(result1).isPresent();
        assertThat(result1.get().getEmplId()).isEqualTo("EMP001");
        assertThat(result1.get().getRole()).isEqualTo(Roles.EMPLOYEE);

        assertThat(result2).isPresent();
        assertThat(result2.get().getEmplId()).isEqualTo("MGR002");
        assertThat(result2.get().getRole()).isEqualTo(Roles.MANAGER);

        verify(employeeRepository).findByEmplId(emplId1);
        verify(employeeRepository).findByEmplId(emplId2);
    }
}