package com.Impact.vacationLeaveManagement.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.Impact.vacationLeaveManagement.model.LeaveStatus;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

/*
 * This test aims to validate the ProcessLeaveRequestDTO class.
 * It ensures that all fields are validated according to the specified constraints.
 * Additionally, it checks the behavior when certain fields are null or invalid.
 */
class ProcessLeaveRequestDTOTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    // test should pass with valid status and comments
    void testValidProcessLeaveRequest() {
        ProcessLeaveRequestDTO dto = new ProcessLeaveRequestDTO(LeaveStatus.APPROVED, "Looks good");

        Set<ConstraintViolation<ProcessLeaveRequestDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    // test should fail when status is null - (but auto-assigned as Default Pending)
    void testNullStatus() {
        ProcessLeaveRequestDTO dto = new ProcessLeaveRequestDTO(null, "Comment");

        Set<ConstraintViolation<ProcessLeaveRequestDTO>> violations = validator.validate(dto);
        assertEquals(1, violations.size());
        assertEquals("Status is required", violations.iterator().next().getMessage());
    }

    @Test
    // Ensure that manager comments are validated correctly
    void testValidManagerComments() {
        String comment = "This request has been reviewed and approved.";
        ProcessLeaveRequestDTO dto = new ProcessLeaveRequestDTO(LeaveStatus.APPROVED, comment);

        Set<ConstraintViolation<ProcessLeaveRequestDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
        assertEquals(comment, dto.getManagerComments());
    }

    @Test
    // test should fail when manager comments exceed max length
    void testManagerCommentsExceedsMaxLength() {
        String longComment = "a".repeat(501); // 501 characters
        ProcessLeaveRequestDTO dto = new ProcessLeaveRequestDTO(LeaveStatus.REJECTED, longComment);

        Set<ConstraintViolation<ProcessLeaveRequestDTO>> violations = validator.validate(dto);
        assertEquals(1, violations.size());
        assertEquals("Manager comment (Max 500 characters)", violations.iterator().next().getMessage());
    }

    @Test
    // comments can be exactly 500 characters long
    void testManagerCommentsAtMaxLength() {
        String maxComment = "a".repeat(500); // Exactly 500 characters
        ProcessLeaveRequestDTO dto = new ProcessLeaveRequestDTO(LeaveStatus.APPROVED, maxComment);

        Set<ConstraintViolation<ProcessLeaveRequestDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    // Comments can be null when updating the leave request status
    void testNullManagerComments() {
        ProcessLeaveRequestDTO dto = new ProcessLeaveRequestDTO(LeaveStatus.APPROVED, null);

        Set<ConstraintViolation<ProcessLeaveRequestDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    // It is optional for manager to leave comments
    void testEmptyManagerComments() {
        ProcessLeaveRequestDTO dto = new ProcessLeaveRequestDTO(LeaveStatus.REJECTED, "");

        Set<ConstraintViolation<ProcessLeaveRequestDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty()); // Empty comments should be allowed
    }

    @Test
    void testNoArgsConstructor() {
        ProcessLeaveRequestDTO dto = new ProcessLeaveRequestDTO();
        assertNull(dto.getStatus());
        assertNull(dto.getManagerComments());
    }

    @Test
    void testSettersAndGetters() {
        ProcessLeaveRequestDTO dto = new ProcessLeaveRequestDTO();
        dto.setStatus(LeaveStatus.PENDING);
        dto.setManagerComments("Under review");

        assertEquals(LeaveStatus.PENDING, dto.getStatus());
        assertEquals("Under review", dto.getManagerComments());
    }
}