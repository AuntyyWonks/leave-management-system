package com.Impact.vacationLeaveManagement.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

/*
 * This test aims to validate the LoginRequest class.
 * It ensures that all fields are validated according to the specified constraints.
 * Additionally, it checks the behavior when certain fields are null or invalid.
 */

class LoginRequestTest {

    private Validator validator;

    @BeforeEach
    // set up validator before each test
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    // should pass with valid employee ID and password
    void testValidLoginRequest() {
        LoginRequest request = new LoginRequest("EMP001", "password123");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    // should throw exception when employee ID is blank
    void testBlankEmployeeId() {
        LoginRequest request = new LoginRequest("", "password123");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Employee ID is required", violations.iterator().next().getMessage());
    }

    @Test
    // should throw exception when employee ID is null
    void testNullEmployeeId() {
        LoginRequest request = new LoginRequest(null, "password123");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Employee ID is required", violations.iterator().next().getMessage());
    }

    @Test
    // should throw exception when password is blank
    void testBlankPassword() {
        LoginRequest request = new LoginRequest("EMP001", "");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Password is required", violations.iterator().next().getMessage());
    }

    @Test
    // should throw exception when password is null
    void testNullPassword() {
        LoginRequest request = new LoginRequest("EMP001", null);

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Password is required", violations.iterator().next().getMessage());
    }

    @Test
    // should throw exception when employee ID is whitespace
    void testWhitespaceOnlyEmployeeId() {
        LoginRequest request = new LoginRequest("   ", "password123");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Employee ID is required", violations.iterator().next().getMessage());
    }

    @Test
    // should throw exception when password is whitespace
    void testWhitespaceOnlyPassword() {
        LoginRequest request = new LoginRequest("EMP001", "   ");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Password is required", violations.iterator().next().getMessage());
    }

    @Test
    // Testing the no-args constructor
    void testNoArgsConstructor() {
        LoginRequest request = new LoginRequest();
        assertNull(request.getEmplId());
        assertNull(request.getPassword());
    }

    @Test
    // Testing the setters and getters
    void testSettersAndGetters() {
        LoginRequest request = new LoginRequest();
        request.setEmplId("EMP123");
        request.setPassword("newPassword");

        assertEquals("EMP123", request.getEmplId());
        assertEquals("newPassword", request.getPassword());
    }
}
