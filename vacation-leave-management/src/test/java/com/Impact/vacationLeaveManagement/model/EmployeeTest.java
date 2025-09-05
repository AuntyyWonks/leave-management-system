package com.Impact.vacationLeaveManagement.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/*
 * This test aims to verify the behavior of the Employee entity
 * Specifically, it aims to test the mapping between Employee and its DTOs,
 * as well as the service layer interactions.
 */

@DisplayName("Employee Model Tests")
class EmployeeTest {

    private ValidatorFactory validatorFactory;
    private Validator validator;

    @BeforeEach
    void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @Nested
    @DisplayName("Builder Pattern Tests")
    class BuilderPatternTests {

        @Test
        @DisplayName("Should create employee with builder")
        void shouldCreateEmployeeWithBuilder() {
            Instant now = Instant.now();

            Employee employee = Employee.builder()
                    .id(1L)
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("$2a$10$hashedPassword")
                    .role(Roles.EMPLOYEE)
                    .vacationDaysRemaining(25)
                    .createdAt(now)
                    .build();

            assertThat(employee.getId()).isEqualTo(1L);
            assertThat(employee.getFirstName()).isEqualTo("John");
            assertThat(employee.getLastName()).isEqualTo("Doe");
            assertThat(employee.getEmplId()).isEqualTo("EMP001");
            assertThat(employee.getPasswordHash()).isEqualTo("$2a$10$hashedPassword");
            assertThat(employee.getRole()).isEqualTo(Roles.EMPLOYEE);
            assertThat(employee.getVacationDaysRemaining()).isEqualTo(25);
            assertThat(employee.getCreatedAt()).isEqualTo(now);
        }

        @Test
        // Should set default values with builder
        void shouldSetDefaultValuesWithBuilder() {
            // When
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("$2a$10$hashedPassword")
                    .role(Roles.EMPLOYEE)
                    .build();

            assertThat(employee.getVacationDaysRemaining()).isEqualTo(30);
            assertThat(employee.getLeaveRequests()).isNotNull();
            assertThat(employee.getLeaveRequests()).isEmpty();
        }

        @Test
        // Should create employee with all roles
        void shouldCreateEmployeeWithAllRoles() {
            // Test EMPLOYEE role
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();
            assertThat(employee.getRole()).isEqualTo(Roles.EMPLOYEE);

            // Test MANAGER role
            Employee manager = Employee.builder()
                    .firstName("Jane")
                    .lastName("Smith")
                    .emplId("MGR001")
                    .passwordHash("password")
                    .role(Roles.MANAGER)
                    .build();
            assertThat(manager.getRole()).isEqualTo(Roles.MANAGER);
        }
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        // Should validate successfully with all required fields
        void shouldValidateSuccessfullyWithAllRequiredFields() {
            // Given
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("$2a$10$hashedPassword")
                    .role(Roles.EMPLOYEE)
                    .build();

            Set<ConstraintViolation<Employee>> violations = validator.validate(employee);

            assertThat(violations).isEmpty();
        }

        @Test
        // Should fail validation when first name is blank
        void shouldFailValidationWhenFirstNameIsBlank() {
            Employee employee = Employee.builder()
                    .firstName("")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            Set<ConstraintViolation<Employee>> violations = validator.validate(employee);

            assertThat(violations).hasSize(1);
            assertThat(violations.iterator().next().getMessage())
                    .isEqualTo("First name is required");
        }

        @Test
        // Should fail validation when first name is null
        void shouldFailValidationWhenFirstNameIsNull() {
            Employee employee = Employee.builder()
                    .firstName(null)
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            Set<ConstraintViolation<Employee>> violations = validator.validate(employee);

            assertThat(violations).hasSize(1);
            assertThat(violations.iterator().next().getMessage())
                    .isEqualTo("First name is required");
        }

        @Test
        // Should fail validation when last name is blank
        void shouldFailValidationWhenLastNameIsBlank() {
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            Set<ConstraintViolation<Employee>> violations = validator.validate(employee);

            assertThat(violations).hasSize(1);
            assertThat(violations.iterator().next().getMessage())
                    .isEqualTo("Last name is required");
        }

        @Test
        // Should fail validation when employee ID is blank
        void shouldFailValidationWhenEmployeeIdIsBlank() {
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
            assertThat(violations).hasSize(1);
            assertThat(violations.iterator().next().getMessage())
                    .isEqualTo("Employee ID is required");
        }

        @Test
        // Should fail validation when password hash is blank
        void shouldFailValidationWhenPasswordHashIsBlank() {
            // Given
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("")
                    .role(Roles.EMPLOYEE)
                    .build();

            Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
            assertThat(violations).hasSize(1);
            assertThat(violations.iterator().next().getMessage())
                    .isEqualTo("Password is required");
        }

        @Test
        // Should fail validation when role is null"
        void shouldFailValidationWhenRoleIsNull() {
            // Given
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(null)
                    .build();

            Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
            assertThat(violations).hasSize(1);
            assertThat(violations.iterator().next().getMessage())
                    .isEqualTo("Role is required");
        }

        @Test
        // Should fail validation with multiple missing fields
        void shouldFailValidationWithMultipleMissingFields() {
            Employee employee = Employee.builder()
                    .firstName("")
                    .lastName("")
                    .emplId("")
                    .passwordHash("")
                    .role(null)
                    .build();

            Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
            assertThat(violations).hasSize(5);
        }
    }

    @Nested
    @DisplayName("Full Name Method Tests")
    class FullNameMethodTests {

        @Test
        // Should return properly formatted full name
        void shouldReturnProperlyFormattedFullName() {
            Employee employee = Employee.builder()
                    .firstName("john")
                    .lastName("doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            String fullName = employee.getFullName();
            assertThat(fullName).isEqualTo("John Doe");
        }

        @Test
        // Should capitalize first letter of each name
        void shouldCapitalizeFirstLetterOfEachName() {
            Employee employee = Employee.builder()
                    .firstName("JOHN")
                    .lastName("DOE")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            String fullName = employee.getFullName();
            assertThat(fullName).isEqualTo("John Doe");
        }

        @Test
        // Should handle mixed case names
        void shouldHandleMixedCaseNames() {
            Employee employee = Employee.builder()
                    .firstName("jOhN")
                    .lastName("dOe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            String fullName = employee.getFullName();
            assertThat(fullName).isEqualTo("John Doe");
        }

        @Test
        // Should handle single character names
        void shouldHandleSingleCharacterNames() {
            Employee employee = Employee.builder()
                    .firstName("j")
                    .lastName("d")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            String fullName = employee.getFullName();
            assertThat(fullName).isEqualTo("J D");
        }

        @Test
        // Should return empty string when first name is null
        void shouldReturnEmptyStringWhenFirstNameIsNull() {
            Employee employee = Employee.builder()
                    .firstName(null)
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            String fullName = employee.getFullName();
            assertThat(fullName).isEmpty();
        }

        @Test
        // Should return empty string when last name is null
        void shouldReturnEmptyStringWhenLastNameIsNull() {
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName(null)
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            String fullName = employee.getFullName();
            assertThat(fullName).isEmpty();
        }

        @Test
        // Should return empty string when both names are null
        void shouldReturnEmptyStringWhenBothNamesAreNull() {
            Employee employee = Employee.builder()
                    .firstName(null)
                    .lastName(null)
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            String fullName = employee.getFullName();
            assertThat(fullName).isEmpty();
        }

        @Test
        // Should handle empty string names
        void shouldHandleEmptyStringNames() {
            Employee employee = Employee.builder()
                    .firstName("")
                    .lastName("")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            String fullName = employee.getFullName();
            assertThat(fullName.trim()).isEmpty();
        }
    }

    @Nested
    @DisplayName("JPA Lifecycle Tests")
    class JpaLifecycleTests {

        @Test
        // Should set timestamps on prePersist
        void shouldSetTimestampsOnPrePersist() {
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            Instant beforePersist = Instant.now();
            employee.onCreate(); // Simulate @PrePersist

            assertThat(employee.getCreatedAt()).isNotNull();
            assertThat(employee.getUpdatedAt()).isNotNull();
            assertThat(employee.getCreatedAt()).isAfterOrEqualTo(beforePersist);
            assertThat(employee.getUpdatedAt()).isAfterOrEqualTo(beforePersist);
            assertThat(employee.getCreatedAt()).isEqualTo(employee.getUpdatedAt());
        }

        @Test
        // Should update timestamp on preUpdate
        void shouldUpdateTimestampOnPreUpdate() throws InterruptedException {
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            employee.onCreate(); // Simulate initial persist
            Instant originalCreatedAt = employee.getCreatedAt();
            Instant originalUpdatedAt = employee.getUpdatedAt();

            // Small delay to ensure different timestamps
            Thread.sleep(10);
            employee.onUpdate(); // Simulate @PreUpdate

            assertThat(employee.getCreatedAt()).isEqualTo(originalCreatedAt); // Should not change
            assertThat(employee.getUpdatedAt()).isAfter(originalUpdatedAt); // Should be updated
        }
    }

    @Nested
    @DisplayName("Default Values Tests")
    class DefaultValuesTests {

        @Test
        // Should set default vacation days to 30
        void shouldSetDefaultVacationDaysTo30() {
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            assertThat(employee.getVacationDaysRemaining()).isEqualTo(30);
        }

        @Test
        // Should initialize empty leave requests list
        void shouldInitializeEmptyLeaveRequestsList() {
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            assertThat(employee.getLeaveRequests()).isNotNull();
            assertThat(employee.getLeaveRequests()).isEmpty();
            assertThat(employee.getLeaveRequests()).isInstanceOf(ArrayList.class);
        }

        @Test
        // Should allow overriding default vacation days
        void shouldAllowOverridingDefaultVacationDays() {       
            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .vacationDaysRemaining(25)
                    .build();

            assertThat(employee.getVacationDaysRemaining()).isEqualTo(25);
        }

        @Test
        // Should allow overriding default leave requests list
        void shouldAllowOverridingDefaultLeaveRequestsList() {
            List<LeaveRequest> customList = new ArrayList<>();

            Employee employee = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .leaveRequests(customList)
                    .build();

            assertThat(employee.getLeaveRequests()).isSameAs(customList);
        }
    }

    @Nested
    @DisplayName("Equality and Hash Tests")
    class EqualityAndHashTests {

        @Test
        // Should be equal when all fields are equal
        void shouldBeEqualWhenAllFieldsAreEqual() {
            Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
            
            Employee employee1 = Employee.builder()
                    .id(1L)
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .vacationDaysRemaining(25)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();

            Employee employee2 = Employee.builder()
                    .id(1L)
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .vacationDaysRemaining(25)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();

            // Then
            assertThat(employee1).isEqualTo(employee2);
            assertThat(employee1.hashCode()).isEqualTo(employee2.hashCode());
        }

        @Test
        // Should not be equal when IDs differ
        void shouldNotBeEqualWhenIdsDiffer() {
            Employee employee1 = Employee.builder()
                    .id(1L)
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            Employee employee2 = Employee.builder()
                    .id(2L)
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            assertThat(employee1).isNotEqualTo(employee2);
        }

        @Test
        // Should not be equal when employee IDs differ
        void shouldNotBeEqualWhenEmployeeIdsDiffer() {
            Employee employee1 = Employee.builder()
                    .id(1L)
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            Employee employee2 = Employee.builder()
                    .id(1L)
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP002")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .build();

            assertThat(employee1).isNotEqualTo(employee2);
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        // Should include all fields in toString
        void shouldIncludeAllFieldsInToString() {
            Employee employee = Employee.builder()
                    .id(1L)
                    .firstName("John")
                    .lastName("Doe")
                    .emplId("EMP001")
                    .passwordHash("password")
                    .role(Roles.EMPLOYEE)
                    .vacationDaysRemaining(25)
                    .build();

            String toString = employee.toString();

            assertThat(toString).contains("id=1");
            assertThat(toString).contains("firstName=John");
            assertThat(toString).contains("lastName=Doe");
            assertThat(toString).contains("emplId=EMP001");
            assertThat(toString).contains("role=EMPLOYEE");
            assertThat(toString).contains("vacationDaysRemaining=25");

    }
    }   
}