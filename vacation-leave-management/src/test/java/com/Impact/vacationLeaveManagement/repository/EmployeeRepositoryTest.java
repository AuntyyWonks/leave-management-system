package com.Impact.vacationLeaveManagement.repository;

import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.Roles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/*
 * This test is for verifying the behaviour of the EmployeeRepository.
 * It includes tests for finding employees by ID and checking if an employee exists.
 * It uses an in-memory database for testing purposes.
 */

@DataJpaTest
@ActiveProfiles("test")
class EmployeeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee testEmployee1;
    private Employee testEmployee2;
    private Employee testEmployee3;

    @BeforeEach
    void setUp() {
        // Clear any existing data
        entityManager.clear();

        // Create test employees
        testEmployee1 = Employee.builder()
                .emplId("EMP001")
                .firstName("John")
                .lastName("Doe")
                .passwordHash("password123")
                .role(Roles.EMPLOYEE)
                .vacationDaysRemaining(25)
                .build();

        testEmployee2 = Employee.builder()
                .emplId("EMP002")
                .firstName("Jane")
                .lastName("Smith")
                .passwordHash("password456")
                .role(Roles.MANAGER)
                .vacationDaysRemaining(30)
                .build();

        testEmployee3 = Employee.builder()
                .emplId("EMP003")
                .firstName("Bob")
                .lastName("Johnson")
                .passwordHash("password789")
                .role(Roles.EMPLOYEE)
                .vacationDaysRemaining(0)
                .build();

        // Persist test data
        entityManager.persistAndFlush(testEmployee1);
        entityManager.persistAndFlush(testEmployee2);
        entityManager.persistAndFlush(testEmployee3);
    }

    @Test
    // Find employee by ID (existing)
    void testFindByEmplId_WithExistingEmployee_ShouldReturnEmployee() {
        Optional<Employee> result = employeeRepository.findByEmplId("EMP001");
        assertThat(result).isPresent();

        Employee employee = result.get();
        assertThat(employee.getEmplId()).isEqualTo("EMP001");
        assertThat(employee.getFirstName()).isEqualTo("John");
        assertThat(employee.getLastName()).isEqualTo("Doe");
        assertThat(employee.getRole()).isEqualTo(Roles.EMPLOYEE);
        assertThat(employee.getVacationDaysRemaining()).isEqualTo(25);
    }

    @Test
    // Find employee by ID (non-existing)
    void testFindByEmplId_WithNonExistentEmployee_ShouldReturnEmpty() {
        Optional<Employee> result = employeeRepository.findByEmplId("NONEXISTENT");
        assertThat(result).isEmpty();
    }

    @Test
    // Find employee by ID (null)
    void testFindByEmplId_WithNullEmplId_ShouldReturnEmpty() {
        Optional<Employee> result = employeeRepository.findByEmplId(null);
        assertThat(result).isEmpty();
    }

    @Test
    // Find employee by ID (empty)
    void testFindByEmplId_WithEmptyEmplId_ShouldReturnEmpty() {
        Optional<Employee> result = employeeRepository.findByEmplId("");
        assertThat(result).isEmpty();
    }

    @Test
    // Find employee by ID (whitespace)
    void testFindByEmplId_WithWhitespaceEmplId_ShouldReturnEmpty() {
        Optional<Employee> result = employeeRepository.findByEmplId("   ");
        assertThat(result).isEmpty();
    }

    @Test
    // Find employee by ID (case sensitive)
    void testFindByEmplId_CaseSensitive_ShouldReturnEmpty() {
        Optional<Employee> result = employeeRepository.findByEmplId("emp001"); // lowercase
        assertThat(result).isEmpty();
    }

    @Test
    // Check if employee exists (existing)
    void testExistsByEmplId_WithExistingEmployee_ShouldReturnTrue() {
        boolean exists = employeeRepository.existsByEmplId("EMP001");
        assertThat(exists).isTrue();
    }

    @Test
    // Check if employee exists (non-existing)
    void testExistsByEmplId_WithNonExistentEmployee_ShouldReturnFalse() {
        boolean exists = employeeRepository.existsByEmplId("NONEXISTENT");
        assertThat(exists).isFalse();
    }

    @Test
    // Check if employee exists (null)
    void testExistsByEmplId_WithNullEmplId_ShouldReturnFalse() {
        boolean exists = employeeRepository.existsByEmplId(null);
        assertThat(exists).isFalse();
    }

    @Test
    // Check if employee exists (empty)
    void testExistsByEmplId_WithEmptyEmplId_ShouldReturnFalse() {
        boolean exists = employeeRepository.existsByEmplId("");
        assertThat(exists).isFalse();
    }

    @Test
    // Check if employee exists (case sensitive)
    void testExistsByEmplId_CaseSensitive_ShouldReturnFalse() {
        boolean exists = employeeRepository.existsByEmplId("emp001"); // lowercase
        assertThat(exists).isFalse();
    }

    @Test
    // Check if employee exists with multiple IDs
    void testExistsByEmplId_WithMultipleEmployees_ShouldWorkCorrectly() {
        assertThat(employeeRepository.existsByEmplId("EMP001")).isTrue();
        assertThat(employeeRepository.existsByEmplId("EMP002")).isTrue();
        assertThat(employeeRepository.existsByEmplId("EMP003")).isTrue();
        assertThat(employeeRepository.existsByEmplId("EMP004")).isFalse();
    }

    @Test
    // Check if employee exists (zero vacation days)
    void testFindVacationDaysRemainingByEmplId_WithExistingEmployee_ShouldReturnVacationDays() {
        Optional<Integer> result = employeeRepository.findVacationDaysRemainingByEmplId("EMP001");
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(25);
    }

    @Test
    // Check if employee exists (zero vacation days)
    void testFindVacationDaysRemainingByEmplId_WithZeroVacationDays_ShouldReturnZero() {
        Optional<Integer> result = employeeRepository.findVacationDaysRemainingByEmplId("EMP003");
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(0);
    }

    @Test
    // Check if employee exists (non-existent)
    void testFindVacationDaysRemainingByEmplId_WithNonExistentEmployee_ShouldReturnEmpty() {
        Optional<Integer> result = employeeRepository.findVacationDaysRemainingByEmplId("NONEXISTENT");

        assertThat(result).isEmpty();
    }

    @Test
    // Check if employee exists (null)
    void testFindVacationDaysRemainingByEmplId_WithNullEmplId_ShouldReturnEmpty() {
        Optional<Integer> result = employeeRepository.findVacationDaysRemainingByEmplId(null);

        assertThat(result).isEmpty();
    }

    @Test
    // Check if employee exists (empty)
    void testFindVacationDaysRemainingByEmplId_WithEmptyEmplId_ShouldReturnEmpty() {
        Optional<Integer> result = employeeRepository.findVacationDaysRemainingByEmplId("");
        assertThat(result).isEmpty();
    }

    @Test
    // Check if employee exists (case sensitive)
    void testFindVacationDaysRemainingByEmplId_CaseSensitive_ShouldReturnEmpty() {
        Optional<Integer> result = employeeRepository.findVacationDaysRemainingByEmplId("emp001"); // lowercase
        assertThat(result).isEmpty();
    }

    @Test
    // Test saving and finding employee by ID
    void testSaveAndFindByEmplId_ShouldWorkTogether() {
        Employee newEmployee = Employee.builder()
                .emplId("EMP999")
                .firstName("Test")
                .lastName("User")
                .passwordHash("testpass")
                .role(Roles.EMPLOYEE)
                .vacationDaysRemaining(20)
                .build();

        // Save new employee
        Employee savedEmployee = employeeRepository.save(newEmployee);
        entityManager.flush();

        assertThat(savedEmployee.getEmplId()).isEqualTo("EMP999");

        // Find the saved employee
        Optional<Employee> foundEmployee = employeeRepository.findByEmplId("EMP999");

        assertThat(foundEmployee).isPresent();
        assertThat(foundEmployee.get().getEmplId()).isEqualTo("EMP999");
        assertThat(foundEmployee.get().getFullName()).isEqualTo("Test User");
        assertThat(foundEmployee.get().getVacationDaysRemaining()).isEqualTo(20);
    }

    @Test
    // Test updating vacation days and finding the updated value
    void testUpdateVacationDaysAndFindVacationDaysRemaining_ShouldWorkTogether() {
        Optional<Employee> employeeOpt = employeeRepository.findByEmplId("EMP001");
        assertThat(employeeOpt).isPresent();
        Employee employee = employeeOpt.get();

        employee.setVacationDaysRemaining(15);
        employeeRepository.save(employee);
        entityManager.flush();
        entityManager.clear(); // Clear persistence context to force fresh query

        // Find vacation days using custom query
        Optional<Integer> vacationDays = employeeRepository.findVacationDaysRemainingByEmplId("EMP001");

        assertThat(vacationDays).isPresent();
        assertThat(vacationDays.get()).isEqualTo(15);
    }


    @Test
    void testQueryPerformance_WithMultipleCallsToSameMethod() {
        // This test verifies that multiple calls work consistently
        
        Optional<Integer> result1 = employeeRepository.findVacationDaysRemainingByEmplId("EMP001");
        Optional<Integer> result2 = employeeRepository.findVacationDaysRemainingByEmplId("EMP001");
        Optional<Integer> result3 = employeeRepository.findVacationDaysRemainingByEmplId("EMP001");

        // All results should be consistent
        assertThat(result1).isPresent();
        assertThat(result2).isPresent();
        assertThat(result3).isPresent();
        assertThat(result1.get()).isEqualTo(25);
        assertThat(result2.get()).isEqualTo(25);
        assertThat(result3.get()).isEqualTo(25);
        assertThat(result1.get()).isEqualTo(result2.get()).isEqualTo(result3.get());
    }
}