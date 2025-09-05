package com.Impact.vacationLeaveManagement.dto;

import org.junit.jupiter.api.Test;

import com.Impact.vacationLeaveManagement.model.LeaveStatus;

import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDate;
import java.util.Set;

class CreateLeaveRequestDTOTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    // valid when all fields are filled
    void testValidCreateLeaveRequest() {
        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.now().plusDays(1))
                .vacationEndDate(LocalDate.now().plusDays(5))
                .reason("Vacation")
                .build();

        Set<ConstraintViolation<CreateLeaveRequestDTO>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
        assertEquals(LeaveStatus.PENDING, request.getStatus());
    }

    @Test
    // throw exception when vacation start date is null
    void testNullVacationStartDate() {
        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder()
                .vacationEndDate(LocalDate.now().plusDays(5))
                .reason("Vacation")
                .build();

        Set<ConstraintViolation<CreateLeaveRequestDTO>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Vacation start date is required", violations.iterator().next().getMessage());
    }

    @Test
    // throw exception when vacation end date is null
    void testNullVacationEndDate() {
        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.now().plusDays(1))
                .reason("Vacation")
                .build();

        Set<ConstraintViolation<CreateLeaveRequestDTO>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Vacation end date is required", violations.iterator().next().getMessage());
    }

    @Test
    // vacation start date can only be from present day to the future
    void testPastVacationStartDate() {
        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.now().minusDays(1))
                .vacationEndDate(LocalDate.now().plusDays(5))
                .reason("Vacation")
                .build();

        Set<ConstraintViolation<CreateLeaveRequestDTO>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Vacation start date must be today or in the future", violations.iterator().next().getMessage());
    }

    @Test
    // vacation dates must be requested for present / future 
    void testPastVacationEndDate() {
        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.now())
                .vacationEndDate(LocalDate.now().minusDays(1))
                .reason("Vacation")
                .build();

        Set<ConstraintViolation<CreateLeaveRequestDTO>> violations = validator.validate(request);
        assertEquals(2, violations.size());
        assertEquals("Vacation end date must be today or in the future", violations.iterator().next().getMessage());
    }

    @Test
    // Valid date range should 
    void testValidDateRangeWithValidDates() {
        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.now())
                .vacationEndDate(LocalDate.now().plusDays(3))
                .build();

        assertTrue(request.isValidDateRange());
    }

    @Test
    // Same day dates should be valid
    void testValidDateRangeWithSameDate() {
        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.now())
                .vacationEndDate(LocalDate.now())
                .build();

        assertTrue(request.isValidDateRange());
    }

    @Test
    // Range invalid when end date is before start date
    void testInvalidDateRangeEndBeforeStart() {
        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.now().plusDays(5))
                .vacationEndDate(LocalDate.now())
                .reason("Vacation")
                .build();

        Set<ConstraintViolation<CreateLeaveRequestDTO>> violations = validator.validate(request);
        assertFalse(request.isValidDateRange());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Vacation end date must be today or in the future")));
    }

    @Test
    // test date range when both dates are null
    void testValidDateRangeWithNullDates() {
        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder().build();
        assertTrue(request.isValidDateRange()); // Should return true for null dates
    }

    @Test
    // Testing whether the builder pattern works as expected
    void testBuilderPattern() {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);
        String reason = "Family vacation";

        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder()
                .vacationStartDate(startDate)
                .vacationEndDate(endDate)
                .reason(reason)
                .status(LeaveStatus.APPROVED)
                .build();

        assertEquals(startDate, request.getVacationStartDate());
        assertEquals(endDate, request.getVacationEndDate());
        assertEquals(reason, request.getReason());
        assertEquals(LeaveStatus.APPROVED, request.getStatus());
    }

    @Test
    // All new requests should default to PENDING status
    void testDefaultStatus() {
        CreateLeaveRequestDTO request = CreateLeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.now())
                .vacationEndDate(LocalDate.now().plusDays(1))
                .build();

        assertEquals(LeaveStatus.PENDING, request.getStatus());
    }

    @Test
    // Test the no-args constructor
    void testNoArgsConstructor() {
        CreateLeaveRequestDTO request = new CreateLeaveRequestDTO();
        assertNull(request.getVacationStartDate());
        assertNull(request.getVacationEndDate());
        assertNull(request.getReason());
        assertEquals(LeaveStatus.PENDING, request.getStatus());
    }

    @Test
    // Test the all-args constructor
    void testAllArgsConstructor() {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(3);
        String reason = "Medical leave";
        LeaveStatus status = LeaveStatus.APPROVED;

        CreateLeaveRequestDTO request = new CreateLeaveRequestDTO(startDate, endDate, reason, status, 4);

        assertEquals(startDate, request.getVacationStartDate());
        assertEquals(endDate, request.getVacationEndDate());
        assertEquals(reason, request.getReason());
        assertEquals(status, request.getStatus());
    }
}
