package com.Impact.vacationLeaveManagement.controller;

import com.Impact.vacationLeaveManagement.dto.LeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.ProcessLeaveRequestDTO;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class ManagerControllerTest {

    @Mock
    private LeaveRequestService leaveRequestService;

    @InjectMocks
    private ManagerController managerController;

    private CustomUserDetails mockManager;
    private Employee mockManagerEmployee;
    private LeaveRequestDTO mockLeaveRequest;
    private ProcessLeaveRequestDTO processLeaveRequestDTO;

    @BeforeEach
    void setUp() {
        // Create mock manager employee
        mockManagerEmployee = new Employee();
        mockManagerEmployee.setEmplId("MGR001");
        mockManagerEmployee.setFirstName("Jane");
        mockManagerEmployee.setLastName("Manger");

        // Create mock leave request
        mockLeaveRequest = new LeaveRequestDTO();
        mockLeaveRequest.setLeaveId(1L);
        mockLeaveRequest.setEmployee("EMP001");
        mockLeaveRequest.setVacationStartDate(LocalDate.of(2026, 6, 15));
        mockLeaveRequest.setVacationEndDate(LocalDate.of(2026, 6, 20));
        mockLeaveRequest.setStatus(LeaveStatus.PENDING);
        mockLeaveRequest.setReason("Vacation");

        // Create process DTO
        processLeaveRequestDTO = new ProcessLeaveRequestDTO();
        processLeaveRequestDTO.setStatus(LeaveStatus.APPROVED);
        processLeaveRequestDTO.setManagerComments("Approved for vacation");
    }

    @Test
    void getAllRequests_ShouldReturnAllRequests_WhenNoStatusFilter() {
        List<LeaveRequestDTO> expectedRequests = Arrays.asList(mockLeaveRequest);
        when(leaveRequestService.getAllRequestsByStatus(null)).thenReturn(expectedRequests);

        ResponseEntity<List<LeaveRequestDTO>> response = managerController.getAllRequests(null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("EMP001", response.getBody().get(0).getEmployee());
        
        verify(leaveRequestService).getAllRequestsByStatus(null);
    }

    @Test
    void getAllRequests_ShouldReturnFilteredRequests_WhenStatusProvided() {
        List<LeaveRequestDTO> expectedRequests = Arrays.asList(mockLeaveRequest);
        when(leaveRequestService.getAllRequestsByStatus(LeaveStatus.PENDING)).thenReturn(expectedRequests);
        ResponseEntity<List<LeaveRequestDTO>> response = managerController.getAllRequests(LeaveStatus.PENDING);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(LeaveStatus.PENDING, response.getBody().get(0).getStatus());
        verify(leaveRequestService).getAllRequestsByStatus(LeaveStatus.PENDING);
    }

    @Test
    void getAllRequests_ShouldReturnEmptyList_WhenNoRequestsFound() {
        when(leaveRequestService.getAllRequestsByStatus(null)).thenReturn(Arrays.asList());

        ResponseEntity<List<LeaveRequestDTO>> response = managerController.getAllRequests(null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(leaveRequestService).getAllRequestsByStatus(null);
    }

    @Test
    void processRequest_ShouldProcessRequest_WhenValidData() {
        Employee managerEmployee = new Employee();
        managerEmployee.setEmplId("MGR001");
        managerEmployee.setFirstName("Maryln");
        managerEmployee.setLastName("Monroe");
        mockManager = mock(CustomUserDetails.class);
        when(mockManager.getEmployee()).thenReturn(managerEmployee);

        Long leaveId = 1L;
        LeaveRequestDTO processedRequest = new LeaveRequestDTO();
        processedRequest.setLeaveId(leaveId);
        processedRequest.setStatus(LeaveStatus.APPROVED);
        
        when(leaveRequestService.processRequest(leaveId, "MGR001", processLeaveRequestDTO))
                .thenReturn(processedRequest);

        ResponseEntity<LeaveRequestDTO> response = managerController.processRequest(leaveId, processLeaveRequestDTO, mockManager);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(LeaveStatus.APPROVED, response.getBody().getStatus());
        assertEquals(leaveId, response.getBody().getLeaveId());
        verify(leaveRequestService).processRequest(leaveId, "MGR001", processLeaveRequestDTO);
        verify(mockManager).getEmployee();
    }

    @Test
    void processRequest_ShouldRejectRequest_WhenRejected() {
        Employee managerEmployee = new Employee();
        managerEmployee.setEmplId("MGR001");
        managerEmployee.setFirstName("Maryln");
        managerEmployee.setLastName("Monroe");
        mockManager = mock(CustomUserDetails.class);
        when(mockManager.getEmployee()).thenReturn(managerEmployee);

        Long leaveId = 1L;
        processLeaveRequestDTO.setStatus(LeaveStatus.REJECTED);
        processLeaveRequestDTO.setManagerComments("Insufficient notice provided");
        
        LeaveRequestDTO rejectedRequest = new LeaveRequestDTO();
        rejectedRequest.setLeaveId(leaveId);
        rejectedRequest.setStatus(LeaveStatus.REJECTED);
        when(leaveRequestService.processRequest(leaveId, "MGR001", processLeaveRequestDTO))
                .thenReturn(rejectedRequest);

        ResponseEntity<LeaveRequestDTO> response = managerController.processRequest(leaveId, processLeaveRequestDTO, mockManager);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(LeaveStatus.REJECTED, response.getBody().getStatus());
    
        verify(leaveRequestService).processRequest(leaveId, "MGR001", processLeaveRequestDTO);
    }

    @Test
    void processRequest_ShouldThrowException_WhenServiceFails() {
        Employee managerEmployee = new Employee();
        managerEmployee.setEmplId("MGR001");
        managerEmployee.setFirstName("Maryln");
        managerEmployee.setLastName("Monroe");
        mockManager = mock(CustomUserDetails.class);
        when(mockManager.getEmployee()).thenReturn(managerEmployee);

        Long leaveId = 999L;
        when(leaveRequestService.processRequest(leaveId, "MGR001", processLeaveRequestDTO))
                .thenThrow(new RuntimeException("Leave request not found"));

        assertThrows(RuntimeException.class, () -> {
            managerController.processRequest(leaveId, processLeaveRequestDTO, mockManager);
        });
        
        verify(leaveRequestService).processRequest(leaveId, "MGR001", processLeaveRequestDTO);
    }

    @Test
    void getEmployeeRequests_ShouldReturnEmployeeRequests_WhenNoStatusFilter() {
        String employeeId = "EMP001";
        List<LeaveRequestDTO> expectedRequests = Arrays.asList(mockLeaveRequest);
        when(leaveRequestService.getRequestsForEmployee(employeeId, null)).thenReturn(expectedRequests);

        ResponseEntity<List<LeaveRequestDTO>> response = managerController.getEmployeeRequests(employeeId, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(employeeId, response.getBody().get(0).getEmployee());
        verify(leaveRequestService).getRequestsForEmployee(employeeId, null);
    }

    @Test
    void getEmployeeRequests_ShouldReturnFilteredRequests_WhenStatusProvided() {
        String employeeId = "EMP001";
        List<LeaveRequestDTO> expectedRequests = Arrays.asList(mockLeaveRequest);
        when(leaveRequestService.getRequestsForEmployee(employeeId, LeaveStatus.APPROVED)).thenReturn(expectedRequests);
        ResponseEntity<List<LeaveRequestDTO>> response = managerController.getEmployeeRequests(employeeId, LeaveStatus.APPROVED);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(leaveRequestService).getRequestsForEmployee(employeeId, LeaveStatus.APPROVED);
    }

    @Test
    void getEmployeeRequests_ShouldReturnEmptyList_WhenEmployeeHasNoRequests() {
        String employeeId = "EMP999";
        when(leaveRequestService.getRequestsForEmployee(employeeId, null)).thenReturn(Arrays.asList());

        ResponseEntity<List<LeaveRequestDTO>> response = managerController.getEmployeeRequests(employeeId, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(leaveRequestService).getRequestsForEmployee(employeeId, null);
    }

    @Test
    void getOverlappingRequests_ShouldReturnOverlappingRequests_WhenValidDates() {
        LocalDate startDate = LocalDate.of(2026, 6, 15);
        LocalDate endDate = LocalDate.of(2026, 6, 20);
        List<LeaveRequestDTO> expectedRequests = Arrays.asList(mockLeaveRequest);
        when(leaveRequestService.getOverlappingRequests(startDate, endDate)).thenReturn(expectedRequests);

        ResponseEntity<List<LeaveRequestDTO>> response = managerController.getOverlappingRequests(startDate, endDate);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(leaveRequestService).getOverlappingRequests(startDate, endDate);
    }

    @Test
    void getOverlappingRequests_ShouldReturnEmptyList_WhenNoOverlappingRequests() {
        LocalDate startDate = LocalDate.of(2026, 8, 1);
        LocalDate endDate = LocalDate.of(2026, 8, 5);
        when(leaveRequestService.getOverlappingRequests(startDate, endDate)).thenReturn(Arrays.asList());

        ResponseEntity<List<LeaveRequestDTO>> response = managerController.getOverlappingRequests(startDate, endDate);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        
        verify(leaveRequestService).getOverlappingRequests(startDate, endDate);
    }

    @Test
    void getOverlappingRequests_ShouldThrowException_WhenStartDateAfterEndDate() {
        LocalDate startDate = LocalDate.of(2026, 6, 25);
        LocalDate endDate = LocalDate.of(2026, 6, 20);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            managerController.getOverlappingRequests(startDate, endDate);
        });
        
        assertEquals("Start date cannot be after end date", exception.getMessage());
        
        // Verify service was never called
        verify(leaveRequestService, never()).getOverlappingRequests(any(LocalDate.class), any(LocalDate.class));
    }

    @Test
    void getOverlappingRequests_ShouldWork_WhenSameDateRange() {
        LocalDate sameDate = LocalDate.of(2026, 6, 15);
        List<LeaveRequestDTO> expectedRequests = Arrays.asList(mockLeaveRequest);
        when(leaveRequestService.getOverlappingRequests(sameDate, sameDate)).thenReturn(expectedRequests);

        ResponseEntity<List<LeaveRequestDTO>> response = managerController.getOverlappingRequests(sameDate, sameDate);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(leaveRequestService).getOverlappingRequests(sameDate, sameDate);
    }

    @Test
    void processRequest_ShouldUseCorrectManagerId() {
        Employee differentManager = new Employee();
        differentManager.setEmplId("MGR999");
        CustomUserDetails differentManagerUser = mock(CustomUserDetails.class);
        when(differentManagerUser.getEmployee()).thenReturn(differentManager);
        
        Long leaveId = 1L;
        LeaveRequestDTO processedRequest = new LeaveRequestDTO();
        processedRequest.setLeaveId(leaveId);

        when(leaveRequestService.processRequest(leaveId, "MGR999", processLeaveRequestDTO))
                .thenReturn(processedRequest);

        ResponseEntity<LeaveRequestDTO> response = managerController.processRequest(leaveId, processLeaveRequestDTO, differentManagerUser);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(leaveRequestService).processRequest(leaveId, "MGR999", processLeaveRequestDTO);
        verify(differentManagerUser).getEmployee();
    }

    @Test
    void getAllRequests_ShouldHandleMultipleStatuses() {
        LeaveRequestDTO approvedRequest = new LeaveRequestDTO();
        approvedRequest.setLeaveId(1L);
        approvedRequest.setStatus(LeaveStatus.APPROVED);
        
        LeaveRequestDTO rejectedRequest = new LeaveRequestDTO();
        rejectedRequest.setLeaveId(2L);
        rejectedRequest.setStatus(LeaveStatus.REJECTED);
        
        List<LeaveRequestDTO> mixedRequests = Arrays.asList(approvedRequest, rejectedRequest);
        when(leaveRequestService.getAllRequestsByStatus(null)).thenReturn(mixedRequests);

        ResponseEntity<List<LeaveRequestDTO>> response = managerController.getAllRequests(null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        
        verify(leaveRequestService).getAllRequestsByStatus(null);
    }
}