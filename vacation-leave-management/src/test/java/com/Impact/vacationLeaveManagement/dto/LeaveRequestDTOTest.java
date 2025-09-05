package com.Impact.vacationLeaveManagement.dto;

import org.junit.jupiter.api.Test;

import com.Impact.vacationLeaveManagement.model.LeaveStatus;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.time.Instant;


/*
* This test aims to validate the LeaveRequestDTO class.
* It ensures that all fields are validated according to the specified constraints.
* Additionally, it checks the behavior when certain fields are null or invalid.
*/


class LeaveRequestDTOTest {

    @Test
    void testNoArgsConstructor() {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        assertNull(dto.getLeaveId());
        assertNull(dto.getEmployee());
        assertNull(dto.getFullName());
        assertNull(dto.getStatus());
    }

    @Test
    // valid when all expected args are provided
    void testAllArgsConstructor() {
        Long leaveId = 1L;
        String employee = "EMP001";
        String fullName = "John Doe";
        LeaveStatus status = LeaveStatus.PENDING;
        String resolvedBy = "MAN001";
        Instant requestTimestamp = Instant.now();
        LocalDate vacationStartDate = LocalDate.now();
        LocalDate vacationEndDate = LocalDate.now().plusDays(3);
        String reason = "Vacation";
        String resolutionComment = "Approved";
        Instant processedDate = Instant.now();
        int daysRequested = 4;
        int vacationDaysRemaining = 20;

        LeaveRequestDTO dto = new LeaveRequestDTO(leaveId, employee, fullName, status, resolvedBy,
                requestTimestamp, vacationStartDate, vacationEndDate, reason, resolutionComment, processedDate,
                daysRequested, vacationDaysRemaining);

        assertEquals(leaveId, dto.getLeaveId());
        assertEquals(employee, dto.getEmployee());
        assertEquals(fullName, dto.getFullName());
        assertEquals(status, dto.getStatus());
        assertEquals(resolvedBy, dto.getResolvedBy());
        assertEquals(requestTimestamp, dto.getRequestTimestamp());
        assertEquals(vacationStartDate, dto.getVacationStartDate());
        assertEquals(vacationEndDate, dto.getVacationEndDate());
        assertEquals(reason, dto.getReason());
        assertEquals(resolutionComment, dto.getResolutionComment());
        assertEquals(processedDate, dto.getProcessedDate());
        assertEquals(daysRequested, dto.getVacationDaysRequested());
        assertEquals(vacationDaysRemaining, dto.getVacationDaysRemaining());
    }

    @Test
    // test should pass with valid LeaveRequestDTO
    void testBuilderPattern() {
        LeaveRequestDTO dto = LeaveRequestDTO.builder()
                .leaveId(1L)
                .employee("EMP001")
                .fullName("John Doe")
                .status(LeaveStatus.APPROVED)
                .vacationStartDate(LocalDate.now())
                .vacationEndDate(LocalDate.now().plusDays(2))
                .reason("Personal")
                .vacationDaysRequested(3)
                .vacationDaysRemaining(15)
                .build();

        assertEquals(1L, dto.getLeaveId());
        assertEquals("EMP001", dto.getEmployee());
        assertEquals("John Doe", dto.getFullName());
        assertEquals(LeaveStatus.APPROVED, dto.getStatus());
        assertEquals(3, dto.getVacationDaysRequested());
        assertEquals(15, dto.getVacationDaysRemaining());
    }

    @Test
    // Accurate calculation of leave days requested with valid dates
    void testGetNumberOfLeaveDaysRequestedWithValidDates() {
        LeaveRequestDTO dto = LeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.of(2024, 1, 1))
                .vacationEndDate(LocalDate.of(2024, 1, 5))
                .build();

        assertEquals(5, dto.getNumberOfLeaveDaysRequested());
    }

    @Test
    // Accurate calculation of leave days requested with same start and end date
    void testGetNumberOfLeaveDaysRequestedWithSameDate() {
        LeaveRequestDTO dto = LeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.of(2024, 1, 1))
                .vacationEndDate(LocalDate.of(2024, 1, 1))
                .build();

        assertEquals(1, dto.getNumberOfLeaveDaysRequested());
    }

    @Test
    // no leave days deducted when start date is null 
    void testGetNumberOfLeaveDaysRequestedWithNullStartDate() {
        LeaveRequestDTO dto = LeaveRequestDTO.builder()
                .vacationEndDate(LocalDate.of(2024, 1, 5))
                .build();

        assertEquals(0, dto.getNumberOfLeaveDaysRequested());
    }

    @Test
    // no leave days deducted when end date is null
    void testGetNumberOfLeaveDaysRequestedWithNullEndDate() {
        LeaveRequestDTO dto = LeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.of(2024, 1, 1))
                .build();

        assertEquals(0, dto.getNumberOfLeaveDaysRequested());
    }

    @Test
    // no leave days deducted when both dates are null
    void testGetNumberOfLeaveDaysRequestedWithBothNullDates() {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        assertEquals(0, dto.getNumberOfLeaveDaysRequested());
    }

    @Test
    void testSettersAndGetters() {
        LeaveRequestDTO dto = new LeaveRequestDTO();

        dto.setLeaveId(100L);
        dto.setEmployee("EMP100");
        dto.setFullName("Jane Smith");
        dto.setStatus(LeaveStatus.REJECTED);
        dto.setResolvedBy("MGR001");
        
        assertEquals(100L, dto.getLeaveId());
        assertEquals("EMP100", dto.getEmployee());
        assertEquals("Jane Smith", dto.getFullName());
        assertEquals(LeaveStatus.REJECTED, dto.getStatus());
        assertEquals("MGR001", dto.getResolvedBy());
    }
}