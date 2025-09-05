package com.Impact.vacationLeaveManagement.model;

import com.Impact.vacationLeaveManagement.dto.CreateLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.LeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.ProcessLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.exception.BusinessException;
import com.Impact.vacationLeaveManagement.exception.ResourceNotFoundException;
import com.Impact.vacationLeaveManagement.mapper.LeaveRequestMapper;
import com.Impact.vacationLeaveManagement.repository.EmployeeRepository;
import com.Impact.vacationLeaveManagement.repository.LeaveRequestRepository;
import com.Impact.vacationLeaveManagement.service.LeaveRequestService;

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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/*
 * This test is to verify the behavior of the LeaveRequest entity
 * Specifically, it aims to test the mapping between LeaveRequest and its DTOs,
 * as well as the service layer interactions.
 */

@ExtendWith(MockitoExtension.class)
class LeaveRequestTest {

    @Mock
    private LeaveRequestMapper leaveRequestMapper;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @InjectMocks
    private LeaveRequestService leaveRequestService;

    private Employee employee;
    private LeaveRequest leaveRequest;
    private LeaveRequestDTO leaveRequestDTO;
    private CreateLeaveRequestDTO createLeaveRequestDTO;
    private ProcessLeaveRequestDTO processLeaveRequestDTO;

    @BeforeEach
    void setUp() {
        // set up the employee for testing
        employee = Employee.builder()
                .emplId("EMP001")
                .firstName("John")
                .lastName("Doe")
                .role(Roles.EMPLOYEE)
                .vacationDaysRemaining(20)
                .build();

        leaveRequest = new LeaveRequest();
        leaveRequest.setLeaveId(1L);
        leaveRequest.setEmployeeId(employee);
        leaveRequest.setVacationStartDate(LocalDate.parse("2026-01-05"));
        leaveRequest.setVacationEndDate(LocalDate.parse("2026-01-08"));
        leaveRequest.setReason("Family vacation");
        leaveRequest.setStatus(LeaveStatus.PENDING);
        leaveRequest.setRequestTimestamp(Instant.now());
        leaveRequest.setDaysRequested(5);

        leaveRequestDTO = new LeaveRequestDTO(); // Mock response DTO

        createLeaveRequestDTO = new CreateLeaveRequestDTO();
        createLeaveRequestDTO.setVacationStartDate(LocalDate.now().plusDays(7));
        createLeaveRequestDTO.setVacationEndDate(LocalDate.now().plusDays(11));
        createLeaveRequestDTO.setReason("Family vacation");
        createLeaveRequestDTO.setDaysRequested(5);

        processLeaveRequestDTO = new ProcessLeaveRequestDTO();
        processLeaveRequestDTO.setStatus(LeaveStatus.APPROVED);
        processLeaveRequestDTO.setManagerComments("Approved for family vacation");
    }

    @Test
    @DisplayName("Create leave request - success")
    void testCreateLeaveRequest_Success() {
        String employeeId = "EMP001";
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);
        when(leaveRequestMapper.toResponseDTO(any(LeaveRequest.class))).thenReturn(leaveRequestDTO);

        ArgumentCaptor<LeaveRequest> requestCaptor = ArgumentCaptor.forClass(LeaveRequest.class);

        LeaveRequestDTO result = leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO);

        verify(leaveRequestRepository).save(requestCaptor.capture());
        LeaveRequest savedRequest = requestCaptor.getValue();

        assertThat(result).isEqualTo(leaveRequestDTO);
        assertThat(savedRequest.getEmployeeId()).isEqualTo(employee);
        assertThat(savedRequest.getVacationStartDate()).isEqualTo(createLeaveRequestDTO.getVacationStartDate());
        assertThat(savedRequest.getVacationEndDate()).isEqualTo(createLeaveRequestDTO.getVacationEndDate());
        assertThat(savedRequest.getReason()).isEqualTo(createLeaveRequestDTO.getReason());
        assertThat(savedRequest.getStatus()).isEqualTo(LeaveStatus.PENDING);
        assertThat(savedRequest.getDaysRequested()).isEqualTo(5);
        assertThat(savedRequest.getRequestTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("Create leave request - employee not found")
    void testCreateLeaveRequest_EmployeeNotFound() {
        String employeeId = "NONEXISTENT";
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found: NONEXISTENT");

        verify(employeeRepository).findByEmplId(employeeId);
        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create leave request - start date after end date")
    void testCreateLeaveRequest_StartDateAfterEndDate() {
        String employeeId = "EMP001";
        createLeaveRequestDTO.setVacationStartDate(LocalDate.now().plusDays(10));
        createLeaveRequestDTO.setVacationEndDate(LocalDate.now().plusDays(5));
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Start date cannot be after end date");

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    // ensures that leave dates are requested for the future for planning
    void testCreateLeaveRequest_PastDate() {
        String employeeId = "EMP001";
        createLeaveRequestDTO.setVacationStartDate(LocalDate.of(2025, 8, 11));
        createLeaveRequestDTO.setVacationEndDate(LocalDate.of(2025, 8, 15));
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Leave request cannot be in the past");

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create leave request - insufficient vacation days")
    void testCreateLeaveRequest_InsufficientVacationDays() {
        String employeeId = "EMP001";
        employee.setVacationDaysRemaining(2);
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Insufficient vacation days remaining. Available days: 2, Requested: 5");

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create leave request - conflicting request")
    void testCreateLeaveRequest_ConflictingRequest() {
        String employeeId = "EMP001";
        LeaveRequest conflictingRequest = new LeaveRequest();
        when(employeeRepository.findByEmplId(employeeId)).thenReturn(Optional.of(employee));
        when(leaveRequestRepository.findConflictingRequests(anyString(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(conflictingRequest));

        assertThatThrownBy(() -> leaveRequestService.createLeaveRequest(employeeId, createLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Leave request conflicts with existing leave");

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Process leave request - approved")
    void testProcessRequest_Approved() {
        Long requestId = 1L;
        String managerId = "MGR001";

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(leaveRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);
        when(leaveRequestMapper.toResponseDTO(any(LeaveRequest.class))).thenReturn(leaveRequestDTO);

        LeaveRequestDTO result = leaveRequestService.processRequest(requestId, managerId, processLeaveRequestDTO);

        assertThat(result).isEqualTo(leaveRequestDTO);
        assertThat(leaveRequest.getStatus()).isEqualTo(LeaveStatus.APPROVED);
        assertThat(leaveRequest.getResolvedBy()).isEqualTo(managerId);
        assertThat(leaveRequest.getResolutionComment()).isEqualTo("Approved for family vacation");
        assertThat(leaveRequest.getProcessedDate()).isNotNull();
    }

    @Test
    @DisplayName("Process leave request - rejected")
    void testProcessRequest_Rejected() {
        Long requestId = 1L;
        String managerId = "MGR001";
        processLeaveRequestDTO.setStatus(LeaveStatus.REJECTED);
        processLeaveRequestDTO.setManagerComments("Insufficient notice");

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(leaveRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);
        when(leaveRequestMapper.toResponseDTO(any(LeaveRequest.class))).thenReturn(leaveRequestDTO);

        LeaveRequestDTO result = leaveRequestService.processRequest(requestId, managerId, processLeaveRequestDTO);

        assertThat(result).isEqualTo(leaveRequestDTO);
        assertThat(leaveRequest.getStatus()).isEqualTo(LeaveStatus.REJECTED);
        assertThat(leaveRequest.getResolvedBy()).isEqualTo(managerId);
        assertThat(leaveRequest.getResolutionComment()).isEqualTo("Insufficient notice");
    }

    @Test
    @DisplayName("Process leave request - request not found")
    void testProcessRequest_RequestNotFound() {
        Long requestId = 999L;
        String managerId = "MGR001";

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> leaveRequestService.processRequest(requestId, managerId, processLeaveRequestDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Leave request not found: 999");
    }

    @Test
    @DisplayName("Process leave request - already processed")
    void testProcessRequest_AlreadyProcessed() {
        Long requestId = 1L;
        String managerId = "MGR001";
        leaveRequest.setStatus(LeaveStatus.APPROVED);

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(leaveRequest));

        assertThatThrownBy(() -> leaveRequestService.processRequest(requestId, managerId, processLeaveRequestDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Leave request has already been processed");
    }
}
