package com.Impact.vacationLeaveManagement.service;

import com.Impact.vacationLeaveManagement.dto.CreateLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.LeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.ProcessLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.exception.BusinessException;
import com.Impact.vacationLeaveManagement.exception.ResourceNotFoundException;
import com.Impact.vacationLeaveManagement.mapper.LeaveRequestMapper;
import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.LeaveRequest;
import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import com.Impact.vacationLeaveManagement.model.Roles;
import com.Impact.vacationLeaveManagement.repository.EmployeeRepository;
import com.Impact.vacationLeaveManagement.repository.LeaveRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/*
 * This test class is for testing the creation and retrieval of leave requests.
 * It uses Mockito to mock dependencies and verify interactions.
 * It covers various scenarios, including successful and unsuccessful leave request processing.
 */

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private LeaveRequestMapper leaveRequestMapper;

    @InjectMocks
    private LeaveRequestService leaveRequestService;

    private Employee employee;
    private LeaveRequest leaveRequest;
    private LeaveRequestDTO leaveRequestDTO;
    private CreateLeaveRequestDTO createLeaveRequestDTO;
    private ProcessLeaveRequestDTO processLeaveRequestDTO;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .id(1L)
                .emplId("EMP001")
                .firstName("Tankiso")
                .lastName("Montse")
                .role(Roles.EMPLOYEE)
                .vacationDaysRemaining(20)
                .build();

        leaveRequest = new LeaveRequest();
        leaveRequest.setLeaveId(1L);
        leaveRequest.setEmployeeId(employee);
        leaveRequest.setVacationStartDate(LocalDate.now().plusDays(1));
        leaveRequest.setVacationEndDate(LocalDate.now().plusDays(5));
        leaveRequest.setDaysRequested(5);
        leaveRequest.setReason("Family vacation");
        leaveRequest.setRequestTimestamp(Instant.now());
        leaveRequest.setStatus(LeaveStatus.PENDING);
        leaveRequest.setRequestTimestamp(Instant.now());

        leaveRequestDTO = new LeaveRequestDTO();
        leaveRequestDTO.setLeaveId(1L);
        leaveRequestDTO.setEmployee("EMP001");
        leaveRequestDTO.setVacationStartDate(LocalDate.now().plusDays(1));
        leaveRequestDTO.setVacationEndDate(LocalDate.now().plusDays(5));
        leaveRequestDTO.setVacationDaysRequested(5);
        leaveRequestDTO.setReason("Family vacation");
        leaveRequestDTO.setStatus(LeaveStatus.PENDING);

        createLeaveRequestDTO = new CreateLeaveRequestDTO();
        createLeaveRequestDTO.setVacationStartDate(LocalDate.now().plusDays(1));
        createLeaveRequestDTO.setVacationEndDate(LocalDate.now().plusDays(5));
        createLeaveRequestDTO.setReason("Family vacation");

        processLeaveRequestDTO = new ProcessLeaveRequestDTO();
        processLeaveRequestDTO.setStatus(LeaveStatus.APPROVED);
        processLeaveRequestDTO.setManagerComments("Approved for family vacation");
    }

    @Test
    @DisplayName("Test getting requests for employee with status filter")
    void testGetRequestsForEmployee_WithStatus() {
        String employeeId = "EMP001";
        LeaveStatus status = LeaveStatus.PENDING;
        List<LeaveRequest> requests = Arrays.asList(leaveRequest);
        List<LeaveRequestDTO> expectedDTOs = Arrays.asList(leaveRequestDTO);

        when(leaveRequestRepository.findByEmployeeEmplIdAndStatusOrderByVacationStartDateDesc(employeeId, status))
                .thenReturn(requests);
        when(leaveRequestMapper.toResponseDTOList(requests)).thenReturn(expectedDTOs);

        List<LeaveRequestDTO> result = leaveRequestService.getRequestsForEmployee(employeeId, status);

        assertThat(result).isEqualTo(expectedDTOs);
        verify(leaveRequestRepository).findByEmployeeEmplIdAndStatusOrderByVacationStartDateDesc(employeeId, status);
        verify(leaveRequestMapper).toResponseDTOList(requests);
    }

    @Test
    @DisplayName("Test getting requests for employee without status filter")
    void testGetRequestsForEmployee_WithoutStatus() {
        String employeeId = "EMP001";
        List<LeaveRequest> requests = Arrays.asList(leaveRequest);
        List<LeaveRequestDTO> expectedDTOs = Arrays.asList(leaveRequestDTO);

        when(leaveRequestRepository.findByEmployeeEmplIdOrderByVacationStartDateDesc(employeeId))
                .thenReturn(requests);
        when(leaveRequestMapper.toResponseDTOList(requests)).thenReturn(expectedDTOs);

        List<LeaveRequestDTO> result = leaveRequestService.getRequestsForEmployee(employeeId, null);

        assertThat(result).isEqualTo(expectedDTOs);
        verify(leaveRequestRepository).findByEmployeeEmplIdOrderByVacationStartDateDesc(employeeId);
        verify(leaveRequestMapper).toResponseDTOList(requests);
    }

    @Test
    @DisplayName("Test getting all requests with status filter")    
    void testGetAllRequestsByStatus_WithStatus() {
        LeaveStatus status = LeaveStatus.APPROVED;
        List<LeaveRequest> requests = Arrays.asList(leaveRequest);
        List<LeaveRequestDTO> expectedDTOs = Arrays.asList(leaveRequestDTO);

        when(leaveRequestRepository.findByStatusOrderByVacationStartDateDesc(status)).thenReturn(requests);
        when(leaveRequestMapper.toResponseDTOList(requests)).thenReturn(expectedDTOs);

        List<LeaveRequestDTO> result = leaveRequestService.getAllRequestsByStatus(status);

        assertThat(result).isEqualTo(expectedDTOs);
        verify(leaveRequestRepository).findByStatusOrderByVacationStartDateDesc(status);
        verify(leaveRequestMapper).toResponseDTOList(requests);
    }

    @Test
    @DisplayName("Test getting all requests without status filter")
    void testGetAllRequestsByStatus_WithoutStatus() {
        List<LeaveRequest> requests = Arrays.asList(leaveRequest);
        List<LeaveRequestDTO> expectedDTOs = Arrays.asList(leaveRequestDTO);

        when(leaveRequestRepository.findAllByOrderByVacationStartDateDesc()).thenReturn(requests);
        when(leaveRequestMapper.toResponseDTOList(requests)).thenReturn(expectedDTOs);

        List<LeaveRequestDTO> result = leaveRequestService.getAllRequestsByStatus(null);

        assertThat(result).isEqualTo(expectedDTOs);
        verify(leaveRequestRepository).findAllByOrderByVacationStartDateDesc();
        verify(leaveRequestMapper).toResponseDTOList(requests);
    }

    @Test
    @DisplayName("Test getting all requests by employee ID")
    void testGetAllRequestsByEmplId() {
        String employeeId = "EMP001";
        List<LeaveRequest> requests = Arrays.asList(leaveRequest);
        List<LeaveRequestDTO> expectedDTOs = Arrays.asList(leaveRequestDTO);

        when(leaveRequestRepository.findByEmployeeEmplIdOrderByVacationStartDateDesc(employeeId))
                .thenReturn(requests);
        when(leaveRequestMapper.toResponseDTOList(requests)).thenReturn(expectedDTOs);

        List<LeaveRequestDTO> result = leaveRequestService.getAllRequestsByEmplId(employeeId);

        assertThat(result).isEqualTo(expectedDTOs);
        verify(leaveRequestRepository).findByEmployeeEmplIdOrderByVacationStartDateDesc(employeeId);
        verify(leaveRequestMapper).toResponseDTOList(requests);
    }

    @Test
    @DisplayName("Test creating leave request successfully")
    void testCreateLeaveRequest_Success() {
        String employeeId = "EMP001";
        LocalDate monday = LocalDate.of(2025, 12, 22); // Monday
        LocalDate friday = LocalDate.of(2025, 12, 26); // Friday
        createLeaveRequestDTO.setVacationStartDate(monday);
        createLeaveRequestDTO.setVacationEndDate(friday);

        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));
        when(leaveRequestRepository.findConflictingRequests(anyString(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);
        when(leaveRequestMapper.toResponseDTO(leaveRequest)).thenReturn(leaveRequestDTO);

        ArgumentCaptor<LeaveRequest> requestCaptor = ArgumentCaptor.forClass(LeaveRequest.class);

        LeaveRequestDTO result = leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO);

        assertThat(result).isEqualTo(leaveRequestDTO);
        
        verify(leaveRequestRepository).save(requestCaptor.capture());
        LeaveRequest savedRequest = requestCaptor.getValue();
        
        assertThat(savedRequest.getEmployeeId()).isEqualTo(employee);
        assertThat(savedRequest.getVacationStartDate()).isEqualTo(createLeaveRequestDTO.getVacationStartDate());
        assertThat(savedRequest.getVacationEndDate()).isEqualTo(createLeaveRequestDTO.getVacationEndDate());
        assertThat(savedRequest.getReason()).isEqualTo(createLeaveRequestDTO.getReason());
        assertThat(savedRequest.getStatus()).isEqualTo(LeaveStatus.PENDING);
        assertThat(savedRequest.getDaysRequested()).isEqualTo(5);
        assertThat(savedRequest.getRequestTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("Test creating leave request with employee not found")
    void testCreateLeaveRequest_EmployeeNotFound() {
        String employeeId = "NONEXISTENT";
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found: NONEXISTENT");

        verify(employeeRepository).findByEmplId(employeeId);
        verify(leaveRequestRepository, never()).save(any(LeaveRequest.class));
    }

    @Test
    @DisplayName("Test creating leave request with start date after end date")
    void testCreateLeaveRequest_StartDateAfterEndDate() {
        String employeeId = "EMP001";
        createLeaveRequestDTO.setVacationStartDate(LocalDate.now().plusDays(10));
        createLeaveRequestDTO.setVacationEndDate(LocalDate.now().plusDays(5));
        
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Start date cannot be after end date");

        verify(leaveRequestRepository, never()).save(any(LeaveRequest.class));
    }

    @Test
    @DisplayName("Test creating leave request with past start date")
    void testCreateLeaveRequest_PastDate() {
        String employeeId = "EMP001";
        createLeaveRequestDTO.setVacationStartDate(LocalDate.now().minusDays(1));
        createLeaveRequestDTO.setVacationEndDate(LocalDate.now().plusDays(3));
        
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Leave request cannot be in the past");

        verify(leaveRequestRepository, never()).save(any(LeaveRequest.class));
    }

    @Test
    @DisplayName("Test creating leave request with insufficient vacation days")
    void testCreateLeaveRequest_InsufficientVacationDays() {
        String employeeId = "EMP001";
        employee.setVacationDaysRemaining(2);

        createLeaveRequestDTO.setVacationStartDate(LocalDate.of(2025, 12, 22));
        createLeaveRequestDTO.setVacationEndDate(LocalDate.of(2025, 12, 26));  

        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Insufficient vacation days remaining. Available days: 2, Requested: 5");

        verify(leaveRequestRepository, never()).save(any(LeaveRequest.class));
    }

    @Test
    @DisplayName("Test creating leave request handles conflicting requests")
    void testCreateLeaveRequest_ConflictingRequest() {
        String employeeId = "EMP001";
        LeaveRequest conflictingRequest = new LeaveRequest();
        
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));
        when(leaveRequestRepository.findConflictingRequests(anyString(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(conflictingRequest));

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Leave request conflicts with existing leave");

        verify(leaveRequestRepository, never()).save(any(LeaveRequest.class));
    }

    @Test
    @DisplayName("Test cancelling leave request successfully")
    void testCancelLeaveRequest_Success() {
        String employeeId = "EMP001";
        Long requestId = 1L;
        
        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(leaveRequest));

        leaveRequestService.cancelLeaveRequest(employeeId, requestId);

        verify(leaveRequestRepository).findById(requestId);
        verify(leaveRequestRepository).delete(leaveRequest);
    }

    @Test
    @DisplayName("Test cancelling leave request - not found")
    void testCancelLeaveRequest_RequestNotFound() {
        String employeeId = "EMP001";
        Long requestId = 999L;
        
        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> leaveRequestService.cancelLeaveRequest(employeeId, requestId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Leave request not found: 999");

        verify(leaveRequestRepository, never()).delete(any(LeaveRequest.class));
    }

    @Test
    @DisplayName("Test cancelling leave request - ensuring employees can't cancel others' requests")
    void testCancelLeaveRequest_WrongEmployee() {
        String employeeId = "EMP002"; // Different employee
        Long requestId = 1L;
        
        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(leaveRequest));

        assertThatThrownBy(() -> leaveRequestService.cancelLeaveRequest(employeeId, requestId))
                .isInstanceOf(BusinessException.class)
                .hasMessage("You do not have a leave request with ID: 1");

        verify(leaveRequestRepository, never()).delete(any(LeaveRequest.class));
    }

    @Test
    @DisplayName("Test processing leave request - approved")
    void testProcessRequest_Approved() {
        Long requestId = 1L;
        String managerId = "MGR001";
        
        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(leaveRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);
        when(leaveRequestMapper.toResponseDTO(leaveRequest)).thenReturn(leaveRequestDTO);

        ArgumentCaptor<LeaveRequest> requestCaptor = ArgumentCaptor.forClass(LeaveRequest.class);
        ArgumentCaptor<Employee> employeeCaptor = ArgumentCaptor.forClass(Employee.class);

        LeaveRequestDTO result = leaveRequestService.processRequest(requestId, managerId, processLeaveRequestDTO);

        assertThat(result).isEqualTo(leaveRequestDTO);
        
        verify(leaveRequestRepository).save(requestCaptor.capture());
        verify(employeeRepository).save(employeeCaptor.capture());
        
        LeaveRequest processedRequest = requestCaptor.getValue();
        assertThat(processedRequest.getStatus()).isEqualTo(LeaveStatus.APPROVED);
        assertThat(processedRequest.getResolvedBy()).isEqualTo(managerId);
        assertThat(processedRequest.getResolutionComment()).isEqualTo("Approved for family vacation");
        assertThat(processedRequest.getProcessedDate()).isNotNull();
        
        Employee updatedEmployee = employeeCaptor.getValue();
        assertThat(updatedEmployee.getVacationDaysRemaining()).isEqualTo(15); // 20 - 5
    }

    @Test
    @DisplayName("Test processing leave request - rejected")
    void testProcessRequest_Rejected() {
        Long requestId = 1L;
        String managerId = "MGR001";
        processLeaveRequestDTO.setStatus(LeaveStatus.REJECTED);
        processLeaveRequestDTO.setManagerComments("Insufficient notice");
        
        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(leaveRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);
        when(leaveRequestMapper.toResponseDTO(leaveRequest)).thenReturn(leaveRequestDTO);

        LeaveRequestDTO result = leaveRequestService.processRequest(requestId, managerId, processLeaveRequestDTO);

        assertThat(result).isEqualTo(leaveRequestDTO);
        
        // Employee vacation days should not be updated for rejected requests
        verify(employeeRepository, never()).save(any(Employee.class));
        
        ArgumentCaptor<LeaveRequest> requestCaptor = ArgumentCaptor.forClass(LeaveRequest.class);
        verify(leaveRequestRepository).save(requestCaptor.capture());
        
        LeaveRequest processedRequest = requestCaptor.getValue();
        assertThat(processedRequest.getStatus()).isEqualTo(LeaveStatus.REJECTED);
        assertThat(processedRequest.getResolvedBy()).isEqualTo(managerId);
        assertThat(processedRequest.getResolutionComment()).isEqualTo("Insufficient notice");
    }

    @Test
    @DisplayName("Test processing leave request not found")
    void testProcessRequest_RequestNotFound() {
        Long requestId = 999L;
        String managerId = "MGR001";
        
        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> leaveRequestService.processRequest(requestId, managerId, processLeaveRequestDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Leave request not found: 999");
    }

    @Test
    @DisplayName("Test processing already processed leave request")
    void testProcessRequest_AlreadyProcessed() {
        Long requestId = 1L;
        String managerId = "MGR001";
        leaveRequest.setStatus(LeaveStatus.APPROVED); // leave already processed

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(leaveRequest));

        assertThatThrownBy(() -> leaveRequestService.processRequest(requestId, managerId, processLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Leave request has already been processed");
    }

    @Test
    @DisplayName("Test getting overlapping leave requests")
    void testGetOverlappingRequests() {
        LocalDate startDate = LocalDate.now().plusDays(7);
        LocalDate endDate = LocalDate.now().plusDays(11);
        List<LeaveRequest> overlappingRequests = Arrays.asList(leaveRequest);
        List<LeaveRequestDTO> expectedDTOs = Arrays.asList(leaveRequestDTO);

        when(leaveRequestRepository.findOverlappingRequests(startDate, endDate)).thenReturn(overlappingRequests);
        when(leaveRequestMapper.toResponseDTOList(overlappingRequests)).thenReturn(expectedDTOs);

        List<LeaveRequestDTO> result = leaveRequestService.getOverlappingRequests(startDate, endDate);

        assertThat(result).isEqualTo(expectedDTOs);
        verify(leaveRequestRepository).findOverlappingRequests(startDate, endDate);
        verify(leaveRequestMapper).toResponseDTOList(overlappingRequests);
    }

    @Test
    @DisplayName("Test getting remaining vacation days for existing employee")
    void testGetRemainingVacationDays_Success() {
        String employeeId = "EMP001";
        int remainingDays = 15;
        
        when(employeeRepository.findVacationDaysRemainingByEmplId(employeeId))
                .thenReturn(Optional.of(remainingDays));

        int result = leaveRequestService.getRemainingVacationDays(employeeId);

        assertThat(result).isEqualTo(remainingDays);
        verify(employeeRepository).findVacationDaysRemainingByEmplId(employeeId);
    }

    @Test
    @DisplayName("Test getting remaining vacation days for non-existent employee")
    void testGetRemainingVacationDays_EmployeeNotFound() {
        String employeeId = "NONEXISTENT";
        
        when(employeeRepository.findVacationDaysRemainingByEmplId(employeeId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> leaveRequestService.getRemainingVacationDays(employeeId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found: NONEXISTENT");
    }

    @Test
    @DisplayName("Test calculating working days for weekdays only")
    void testCalculateWorkingDays_WeekdaysOnly() {
        // Test working day calculation through createLeaveRequest
        // Monday to Friday (5 working days)
        String employeeId = "EMP001";
        LocalDate monday = LocalDate.of(2025, 12, 22);
        LocalDate friday = LocalDate.of(2025, 12, 26); 

        createLeaveRequestDTO.setVacationStartDate(monday);
        createLeaveRequestDTO.setVacationEndDate(friday);
        
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);
        when(leaveRequestMapper.toResponseDTO(leaveRequest)).thenReturn(leaveRequestDTO);

        ArgumentCaptor<LeaveRequest> requestCaptor = ArgumentCaptor.forClass(LeaveRequest.class);

        leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO);

        verify(leaveRequestRepository).save(requestCaptor.capture());
        LeaveRequest savedRequest = requestCaptor.getValue();
        assertThat(savedRequest.getDaysRequested()).isEqualTo(5); // Monday to Friday
    }

    @Test
    @DisplayName("Test calculating working days including weekend")
    void testCalculateWorkingDays_IncludingWeekend() {
        // Test working day calculation including weekend
        // Friday to Monday (2 working days: Friday and Monday)
        String employeeId = "EMP001";
        LocalDate friday = LocalDate.of(2025, 11, 7); // Friday
        LocalDate monday = LocalDate.of(2025, 11, 10); // Following Monday

        createLeaveRequestDTO.setVacationStartDate(friday);
        createLeaveRequestDTO.setVacationEndDate(monday);
        
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);
        when(leaveRequestMapper.toResponseDTO(leaveRequest)).thenReturn(leaveRequestDTO);

        ArgumentCaptor<LeaveRequest> requestCaptor = ArgumentCaptor.forClass(LeaveRequest.class);

        leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO);

        verify(leaveRequestRepository).save(requestCaptor.capture());
        LeaveRequest savedRequest = requestCaptor.getValue();
        assertThat(savedRequest.getDaysRequested()).isEqualTo(2);
    }

    @Test
    @DisplayName("Test creating leave request on a weekend")
    void testCreateLeaveRequest_ZeroWorkingDays() {
        String employeeId = "EMP001";
        LocalDate saturday = LocalDate.of(2025, 11, 8);
        LocalDate sunday = LocalDate.of(2025, 11, 9); 

        createLeaveRequestDTO.setVacationStartDate(saturday);
        createLeaveRequestDTO.setVacationEndDate(sunday);
        
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Leave request must be for at least 1 working day");

        verify(leaveRequestRepository, never()).save(any(LeaveRequest.class));
    }
}