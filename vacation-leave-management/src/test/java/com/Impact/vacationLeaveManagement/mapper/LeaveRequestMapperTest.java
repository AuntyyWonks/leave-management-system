package com.Impact.vacationLeaveManagement.mapper;

import com.Impact.vacationLeaveManagement.dto.CreateLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.LeaveRequestDTO;
import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.LeaveRequest;
import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import com.Impact.vacationLeaveManagement.model.Roles;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/*
 * This test aims to verify the mapping between LeaveRequest and LeaveRequestDTO objects.
 * It ensures that all relevant fields are correctly mapped.
 * Additionally, it checks the behavior when certain fields are null or absent.
 */

@ExtendWith(MockitoExtension.class)
class LeaveRequestMapperTest {

    @InjectMocks
    private LeaveRequestMapper leaveRequestMapper;

    private Employee testEmployee;
    private Employee resolverEmployee;
    private LeaveRequest testLeaveRequest;
    private CreateLeaveRequestDTO testCreateDTO;
    private Instant testInstant;

    @BeforeEach
    void setUp() {
        // Create test employee
        testEmployee = Employee.builder()
                .id(1L)
                .emplId("EMP001")
                .firstName("John")
                .lastName("Doe")
                .role(Roles.EMPLOYEE)
                .build();

        // Create manager to resolve leave requests
        resolverEmployee = Employee.builder()
                .id(2L)
                .emplId("MGR001")
                .firstName("Jane")
                .lastName("Smith")
                .role(Roles.MANAGER)
                .build();

        testInstant = Instant.now().truncatedTo(ChronoUnit.SECONDS);

        // Create test a leave request
        testLeaveRequest = LeaveRequest.builder()
                .leaveId(1L)
                .fullName("John Doe")
                .employeeId(testEmployee)
                .vacationStartDate(LocalDate.now().plusDays(1))
                .vacationEndDate(LocalDate.now().plusDays(5))
                .reason("Family vacation")
                .status(LeaveStatus.PENDING)
                .requestTimestamp(testInstant)
                .resolvedBy("MGR001")
                .processedDate(testInstant.plusSeconds(3600))
                .resolutionComment("Approved for vacation")
                .build();

        // Create a test DTO
        testCreateDTO = CreateLeaveRequestDTO.builder()
                .vacationStartDate(LocalDate.now().plusDays(1))
                .vacationEndDate(LocalDate.now().plusDays(5))
                .reason("Family vacation")
                .status(LeaveStatus.PENDING)
                .build();
    }

    @Test
    // Leave requests must be mapped correctly to the DTO
    void testToResponseDTO_WithValidLeaveRequest_ShouldMapCorrectly() {
        LeaveRequestDTO result = leaveRequestMapper.toResponseDTO(testLeaveRequest);

        assertNotNull(result);
        assertEquals(testLeaveRequest.getLeaveId(), result.getLeaveId());
        assertEquals(testLeaveRequest.getFullName(), result.getFullName());
        assertEquals(testLeaveRequest.getEmployeeId().getEmplId(), result.getEmployee());
        assertEquals(testLeaveRequest.getStatus(), result.getStatus());
        assertEquals(testLeaveRequest.getResolvedBy(), result.getResolvedBy());
        assertEquals(testLeaveRequest.getRequestTimestamp(), result.getRequestTimestamp());
        assertEquals(testLeaveRequest.getProcessedDate(), result.getProcessedDate());
        assertEquals(testLeaveRequest.getVacationStartDate(), result.getVacationStartDate());
        assertEquals(testLeaveRequest.getVacationEndDate(), result.getVacationEndDate());
        assertEquals(testLeaveRequest.getReason(), result.getReason());
        assertEquals(testLeaveRequest.getResolutionComment(), result.getResolutionComment());
    }

    @Test
    // If no manager has resolved the request, it should be reflected in the DTO
    void testToResponseDTO_WithNullResolvedBy_ShouldMapCorrectly() {
        testLeaveRequest.setResolvedBy(null);
        
        LeaveRequestDTO result = leaveRequestMapper.toResponseDTO(testLeaveRequest);
        assertNotNull(result);
        assertNull(result.getResolvedBy());
        assertEquals(testLeaveRequest.getLeaveId(), result.getLeaveId());
        assertEquals(testLeaveRequest.getFullName(), result.getFullName());
    }

    @Test
    // Should map null input to null output
    void testToResponseDTO_WithNullInput_ShouldReturnNull() {
        LeaveRequestDTO result = leaveRequestMapper.toResponseDTO(null);
        assertNull(result);
    }

    @Test
    // Should map minimal leave request to DTO correctly
    void testToResponseDTO_WithMinimalLeaveRequest_ShouldMapCorrectly() {
        LeaveRequest minimalRequest = LeaveRequest.builder()
                .leaveId(1L)
                .fullName("John Doe")
                .employeeId(testEmployee)
                .status(LeaveStatus.PENDING)
                .build();

        
        LeaveRequestDTO result = leaveRequestMapper.toResponseDTO(minimalRequest);

        
        assertNotNull(result);
        assertEquals(1L, result.getLeaveId());
        assertEquals("John Doe", result.getFullName());
        assertEquals("EMP001", result.getEmployee());
        assertEquals(LeaveStatus.PENDING, result.getStatus());
        assertNull(result.getResolvedBy());
        assertNull(result.getRequestTimestamp());
        assertNull(result.getVacationStartDate());
        assertNull(result.getVacationEndDate());
        assertNull(result.getReason());
    }

    @Test
    void testToResponseDTOList_WithValidList_ShouldMapAllItems() {
        
        LeaveRequest secondRequest = LeaveRequest.builder()
                .leaveId(2L)
                .fullName("Jane Smith")
                .employeeId(resolverEmployee)
                .status(LeaveStatus.APPROVED)
                .build();

        List<LeaveRequest> requests = Arrays.asList(testLeaveRequest, secondRequest);

        
        List<LeaveRequestDTO> result = leaveRequestMapper.toResponseDTOList(requests);

        
        assertNotNull(result);
        assertEquals(2, result.size());
        
        LeaveRequestDTO firstDto = result.get(0);
        assertEquals(testLeaveRequest.getLeaveId(), firstDto.getLeaveId());
        assertEquals(testLeaveRequest.getFullName(), firstDto.getFullName());
        assertEquals(testLeaveRequest.getEmployeeId().getEmplId(), firstDto.getEmployee());

        LeaveRequestDTO secondDto = result.get(1);
        assertEquals(secondRequest.getLeaveId(), secondDto.getLeaveId());
        assertEquals(secondRequest.getFullName(), secondDto.getFullName());
        assertEquals(secondRequest.getEmployeeId().getEmplId(), secondDto.getEmployee());
    }

    @Test
    void testToResponseDTOList_WithEmptyList_ShouldReturnEmptyList() {
        
        List<LeaveRequestDTO> result = leaveRequestMapper.toResponseDTOList(Collections.emptyList());

        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testToResponseDTOList_WithNullList_ShouldReturnEmptyList() {
        
        List<LeaveRequestDTO> result = leaveRequestMapper.toResponseDTOList(null);

        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testToResponseDTOList_WithListContainingNullElements_ShouldFilterOutNulls() {
        
        List<LeaveRequest> requests = Arrays.asList(testLeaveRequest, null, testLeaveRequest);

        
        List<LeaveRequestDTO> result = leaveRequestMapper.toResponseDTOList(requests);

        
        assertNotNull(result);
        assertEquals(2, result.size()); 
        result.forEach(dto -> {
            assertNotNull(dto);
            assertEquals(testLeaveRequest.getLeaveId(), dto.getLeaveId());
        });
    }

    @Test
    void testToEntity_WithNullDTO_ShouldThrowException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            leaveRequestMapper.toEntity(null, testEmployee);
        });

        assertEquals("DTO and author cannot be null", exception.getMessage());
    }

    @Test
    void testToEntity_WithNullAuthor_ShouldThrowException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            leaveRequestMapper.toEntity(testCreateDTO, null);
        });

        assertEquals("DTO and author cannot be null", exception.getMessage());
    }

    @Test
    void testToEntity_WithBothNullDTOAndAuthor_ShouldThrowException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            leaveRequestMapper.toEntity(null, null);
        });

        assertEquals("DTO and author cannot be null", exception.getMessage());
    }


    @Test
    void testToResponseDTO_WithAllPossibleStatuses_ShouldMapCorrectly() {
        // Test with all possible leave statuses
        LeaveStatus[] statuses = {LeaveStatus.PENDING, LeaveStatus.APPROVED, LeaveStatus.REJECTED};
        
        for (LeaveStatus status : statuses) {
            
            testLeaveRequest.setStatus(status);
            
            
            LeaveRequestDTO result = leaveRequestMapper.toResponseDTO(testLeaveRequest);
            
            
            assertNotNull(result);
            assertEquals(status, result.getStatus());
        }
    }

    @Test
    void testToResponseDTO_WithDifferentDateScenarios_ShouldMapCorrectly() {
        // Test with past dates
        testLeaveRequest.setVacationStartDate(LocalDate.now().minusDays(5));
        testLeaveRequest.setVacationEndDate(LocalDate.now().minusDays(1));
        
        LeaveRequestDTO result = leaveRequestMapper.toResponseDTO(testLeaveRequest);
        
        assertNotNull(result);
        assertEquals(LocalDate.now().minusDays(5), result.getVacationStartDate());
        assertEquals(LocalDate.now().minusDays(1), result.getVacationEndDate());
        
        // Test with future dates
        testLeaveRequest.setVacationStartDate(LocalDate.now().plusDays(10));
        testLeaveRequest.setVacationEndDate(LocalDate.now().plusDays(15));
        
        result = leaveRequestMapper.toResponseDTO(testLeaveRequest);
        
        assertNotNull(result);
        assertEquals(LocalDate.now().plusDays(10), result.getVacationStartDate());
        assertEquals(LocalDate.now().plusDays(15), result.getVacationEndDate());
    }

    @Test
    void testToResponseDTO_WithLongReason_ShouldMapCorrectly() {
        // Test with a very long reason
        String longReason = "This is a very long reason for taking leave that exceeds normal expectations and includes detailed information about the leave request";
        testLeaveRequest.setReason(longReason);
        
        LeaveRequestDTO result = leaveRequestMapper.toResponseDTO(testLeaveRequest);
        
        assertNotNull(result);
        assertEquals(longReason, result.getReason());
    }

    @Test
    void testToResponseDTO_WithEmptyStrings_ShouldMapCorrectly() {
        // Test with empty strings
        testLeaveRequest.setReason("");
        testLeaveRequest.setResolutionComment("");
        testLeaveRequest.setResolvedBy("");
        
        LeaveRequestDTO result = leaveRequestMapper.toResponseDTO(testLeaveRequest);
        
        assertNotNull(result);
        assertEquals("", result.getReason());
        assertEquals("", result.getResolutionComment());
        assertEquals("", result.getResolvedBy());
    }
}