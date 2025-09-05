package com.Impact.vacationLeaveManagement.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.Impact.vacationLeaveManagement.model.Roles;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

/*
 * This class tests the validation constraints on the RegisterRequest DTO.
 * It ensures that all fields are validated according to the specified constraints.
 * Additionally, it checks the behavior when certain fields are null or invalid.
 */

class RegisterRequestTest {

    private Validator validator;

    @BeforeEach
    // Initialize the validator before each test
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    // Test valid registration request
    void testValidRegisterRequest() {
        RegisterRequest request = new RegisterRequest("EMP001", "John", "Doe", 
                "password123", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    // Test blank employee ID
    void testBlankEmployeeId() {
        RegisterRequest request = new RegisterRequest(null, "John", "Doe", 
                "password123", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Employee ID is required", violations.iterator().next().getMessage());
    }

    @Test
    // Test employee ID shorter that required length
    void testEmployeeIdTooShort() {
        RegisterRequest request = new RegisterRequest("AB", "Emily", "Rue", 
                "password123", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Employee ID must be between 3 and 20 characters", violations.iterator().next().getMessage());
    }

    @Test
    // Test employee ID longer than required length
    void testEmployeeIdTooLong() {
        RegisterRequest request = new RegisterRequest("A".repeat(21), "Emily", "Rue", 
                "password123", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Employee ID must be between 3 and 20 characters", violations.iterator().next().getMessage());
    }

    @Test
    // Test employee ID at minimum length
    void testEmployeeIdAtMinLength() {
        RegisterRequest request = new RegisterRequest("ABC", "John", "Martin", 
                "password123", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    // Test employee ID at maximum length
    void testEmployeeIdAtMaxLength() {
        RegisterRequest request = new RegisterRequest("A".repeat(20), "John", "Doe", 
                "password123", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    // test should fail when first name is blank
    void testBlankFirstName() {
        RegisterRequest request = new RegisterRequest("EMP001", "", "Doe", 
                "password123", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("First name is required", violations.iterator().next().getMessage());
    }

    @Test
    // test should fail when first name is too long
    void testFirstNameTooLong() {
        RegisterRequest request = new RegisterRequest("EMP001", "A".repeat(101), "Doe", 
                "password123", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("First name cannot exceed 100 characters", violations.iterator().next().getMessage());
    }

    @Test
    // test should fail when last name is blank
    void testBlankLastName() {
        RegisterRequest request = new RegisterRequest("EMP001", "John", "", 
                "password123", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Last name is required", violations.iterator().next().getMessage());
    }

    @Test
    // test should fail when last name is too long
    void testLastNameTooLong() {
        RegisterRequest request = new RegisterRequest("EMP001", "John", "A".repeat(101), 
                "password123", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Last name cannot exceed 100 characters", violations.iterator().next().getMessage());
    }

    @Test
    // test should fail when password is too short
    void testPasswordTooShort() {
        RegisterRequest request = new RegisterRequest("EMP001", "John", "Doe", 
                "pass", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Password must be at least 6 characters long", violations.iterator().next().getMessage());
    }

    @Test
    // test should pass when password is at minimum length
    void testPasswordAtMinLength() {
        RegisterRequest request = new RegisterRequest("EMP001", "John", "Doe", 
                "pass12", Roles.EMPLOYEE);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    // test should fail when role is null
    void testNullRole() {
        RegisterRequest request = new RegisterRequest("EMP001", "John", "Doe", 
                "password123", null);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Role is required", violations.iterator().next().getMessage());
    }


    @Test
    // testing validators when multiple required fields are missing
    void testMultipleValidationErrors() {
        RegisterRequest request = new RegisterRequest("", "", "",
                "", null);

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(7, violations.size());  
    }

    @Test
    // Test no-args constructor
    void testNoArgsConstructor() {
        RegisterRequest request = new RegisterRequest();
        assertNull(request.getEmplId());
        assertNull(request.getFirstName());
        assertNull(request.getLastName());
        assertNull(request.getPassword());
        assertNull(request.getRole());
    }

    @Test
    // Test setters and getters
    void testSettersAndGetters() {
        RegisterRequest request = new RegisterRequest();
        request.setEmplId("EMP123");
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setPassword("newPass123");
        request.setRole(Roles.MANAGER);

        assertEquals("EMP123", request.getEmplId());
        assertEquals("Jane", request.getFirstName());
        assertEquals("Smith", request.getLastName());
        assertEquals("newPass123", request.getPassword());
        assertEquals(Roles.MANAGER, request.getRole());
    }
}