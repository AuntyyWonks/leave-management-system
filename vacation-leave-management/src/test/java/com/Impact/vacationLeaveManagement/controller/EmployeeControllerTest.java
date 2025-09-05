package com.Impact.vacationLeaveManagement.controller;

import com.Impact.vacationLeaveManagement.dto.CreateLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.LeaveRequestDTO;
import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import com.Impact.vacationLeaveManagement.security.CustomUserDetails;
import com.Impact.vacationLeaveManagement.service.LeaveRequestService;
import com.Impact.vacationLeaveManagement.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class EmployeeControllerTest {

    @Mock
    private LeaveRequestService leaveRequestService;

    @InjectMocks
    private EmployeeController employeeController;

    private CustomUserDetails mockUser;
    private Employee mockEmployee;
    private LeaveRequestDTO mockLeaveRequest;
    private CreateLeaveRequestDTO createLeaveRequestDTO;

    @BeforeEach
    void setUp() {
        // Create mock employee
        mockEmployee = new Employee();
        mockEmployee.setEmplId("EMP001");
        mockEmployee.setFirstName("John");
        mockEmployee.setLastName("Doe");

        // Create mock user details
        mockUser = mock(CustomUserDetails.class);
        when(mockUser.getEmployee()).thenReturn(mockEmployee);

        // Create mock leave request
        mockLeaveRequest = new LeaveRequestDTO();
        mockLeaveRequest.setLeaveId(1L);
        mockLeaveRequest.setEmployee("EMP001");
        mockLeaveRequest.setVacationStartDate(LocalDate.of(2026, 6, 15));
        mockLeaveRequest.setVacationEndDate(LocalDate.of(2026, 6, 20));
        mockLeaveRequest.setStatus(LeaveStatus.PENDING);
        mockLeaveRequest.setReason("Summer vacation");

        // Create DTO for leave request creation
        createLeaveRequestDTO = new CreateLeaveRequestDTO();
        createLeaveRequestDTO.setVacationStartDate(LocalDate.of(2026, 6, 15));
        createLeaveRequestDTO.setVacationEndDate(LocalDate.of(2026, 6, 20));
        createLeaveRequestDTO.setReason("Summer vacation");
    }

    @Test
    void getMyRequests_ShouldReturnAllRequests_WhenNoStatusFilter() {
        List<LeaveRequestDTO> expectedRequests = Arrays.asList(mockLeaveRequest);
        when(leaveRequestService.getRequestsForEmployee(eq("EMP001"), isNull()))
                .thenReturn(expectedRequests);

        ResponseEntity<List<LeaveRequestDTO>> response = employeeController.getMyRequests(mockUser, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("EMP001", response.getBody().get(0).getEmployee());
        assertEquals(LeaveStatus.PENDING, response.getBody().get(0).getStatus());
        
        verify(leaveRequestService).getRequestsForEmployee("EMP001", null);
    }

    @Test
    void getMyRequests_ShouldReturnFilteredRequests_WhenStatusProvided() {
        List<LeaveRequestDTO> expectedRequests = Arrays.asList(mockLeaveRequest);
        when(leaveRequestService.getRequestsForEmployee("EMP001", LeaveStatus.PENDING))
                .thenReturn(expectedRequests);

        ResponseEntity<List<LeaveRequestDTO>> response = employeeController.getMyRequests(mockUser, LeaveStatus.PENDING);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(LeaveStatus.PENDING, response.getBody().get(0).getStatus());
        
        verify(leaveRequestService).getRequestsForEmployee("EMP001", LeaveStatus.PENDING);
    }

    @Test
    void requestLeave_ShouldCreateLeaveRequest_WhenValidData() {
        when(leaveRequestService.createLeaveRequest(eq("EMP001"), any(CreateLeaveRequestDTO.class)))
                .thenReturn(mockLeaveRequest);

        ResponseEntity<LeaveRequestDTO> response = employeeController.requestLeave(mockUser, createLeaveRequestDTO);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getLeaveId());
        assertEquals("EMP001", response.getBody().getEmployee());
        assertEquals(LeaveStatus.PENDING, response.getBody().getStatus());
        
        verify(leaveRequestService).createLeaveRequest(eq("EMP001"), any(CreateLeaveRequestDTO.class));
    }

    @Test
    void requestLeave_ShouldThrowException_WhenServiceFails() {
        when(leaveRequestService.createLeaveRequest(eq("EMP001"), any(CreateLeaveRequestDTO.class)))
                .thenThrow(new RuntimeException("Insufficient leave balance"));

        assertThrows(RuntimeException.class, () -> {
            employeeController.requestLeave(mockUser, createLeaveRequestDTO);
        });
        
        verify(leaveRequestService).createLeaveRequest(eq("EMP001"), any(CreateLeaveRequestDTO.class));
    }

    @Test
    void cancelLeave_ShouldCancelLeaveRequest_WhenValidId() {
        Long requestId = 1L;
        doNothing().when(leaveRequestService).cancelLeaveRequest("EMP001", requestId);

        ResponseEntity<Map<String, Object>> response = employeeController.cancelLeave(mockUser, requestId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Leave request successfully cancelled", response.getBody().get("message"));
        assertEquals(requestId, response.getBody().get("leaveId"));
        assertEquals("CANCELLED", response.getBody().get("status"));

        verify(leaveRequestService).cancelLeaveRequest("EMP001", requestId);
    }

    @Test
    void cancelLeave_ShouldThrowException_WhenServiceFails() {
        Long requestId = 999L;
        doThrow(new RuntimeException("Request not found"))
                .when(leaveRequestService).cancelLeaveRequest("EMP001", requestId);

        assertThrows(RuntimeException.class, () -> {
            employeeController.cancelLeave(mockUser, requestId);
        });
        
        verify(leaveRequestService).cancelLeaveRequest("EMP001", requestId);
    }

    @Test
    void getRemainingDays_ShouldReturnRemainingVacationDays() {
        int expectedDays = 15;
        when(leaveRequestService.getRemainingVacationDays("EMP001")).thenReturn(expectedDays);

        ResponseEntity<Map<String, String>> response = employeeController.getRemainingDays(mockUser);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("EMP001 has 15 remaining vacation days", response.getBody().get("message"));

        verify(leaveRequestService).getRemainingVacationDays("EMP001");
    }

    @Test
    void getRemainingDays_ShouldThrowException_WhenServiceFails() {
        when(leaveRequestService.getRemainingVacationDays("EMP001"))
                .thenThrow(new RuntimeException("Employee not found"));

        assertThrows(RuntimeException.class, () -> {
            employeeController.getRemainingDays(mockUser);
        });
        verify(leaveRequestService).getRemainingVacationDays("EMP001");
    }

    @Test
    void getMyRequests_ShouldReturnEmptyList_WhenNoRequestsFound() {
        when(leaveRequestService.getRequestsForEmployee("EMP001", null))
                .thenReturn(Arrays.asList());

        ResponseEntity<List<LeaveRequestDTO>> response = employeeController.getMyRequests(mockUser, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        
        verify(leaveRequestService).getRequestsForEmployee("EMP001", null);
    }

        @Test
        void requestLeave_ShouldCallServiceWithCorrectEmployeeId() {
        when(leaveRequestService.createLeaveRequest(eq("EMP001"), any(CreateLeaveRequestDTO.class)))
                .thenReturn(mockLeaveRequest);

        employeeController.requestLeave(mockUser, createLeaveRequestDTO);

        verify(leaveRequestService).createLeaveRequest("EMP001", createLeaveRequestDTO);
        verify(mockUser).getEmployee();
}
}