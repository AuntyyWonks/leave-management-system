package com.Impact.vacationLeaveManagement.service;

import com.Impact.vacationLeaveManagement.dto.CreateLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.LeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.ProcessLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.exception.*;
import com.Impact.vacationLeaveManagement.mapper.LeaveRequestMapper;
import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.LeaveRequest;
import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import com.Impact.vacationLeaveManagement.repository.EmployeeRepository;
import com.Impact.vacationLeaveManagement.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/* Service class for managing leave requests.
 * Provides methods for creating, retrieving, and processing leave requests.
 * Handles leave request-related business logic.
 */

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LeaveRequestService {
    
    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveRequestMapper leaveRequestMapper;

    /**
     * Retrieves leave requests for a specific employee.
     *
     * @param employeeId the ID of the employee
     * @param status     the status of the leave requests to retrieve
     * @return a list of leave request DTOs
     */

    @Transactional(readOnly = true)
    public List<LeaveRequestDTO> getRequestsForEmployee(String employeeId, LeaveStatus status) {
        log.debug("Fetching leave requests for employee: {} with status: {}", employeeId, status);

        List<LeaveRequest> requests = (status != null)
            ? leaveRequestRepository.findByEmployeeEmplIdAndStatusOrderByVacationStartDateDesc(employeeId, status)
            : leaveRequestRepository.findByEmployeeEmplIdOrderByVacationStartDateDesc(employeeId);

        return leaveRequestMapper.toResponseDTOList(requests);
    }

    /**
     * Retrieves all leave requests with a specific status.
     *
     * @param status the status of the leave requests to retrieve
     * @return a list of leave request DTOs
     */

    @Transactional(readOnly = true)
    public List<LeaveRequestDTO> getAllRequestsByStatus(LeaveStatus status) {
        log.debug("Fetching all leave requests with status: {}", status);
        
        List<LeaveRequest> requests = (status != null)
            ? leaveRequestRepository.findByStatusOrderByVacationStartDateDesc(status)
            : leaveRequestRepository.findAllByOrderByVacationStartDateDesc();

        return leaveRequestMapper.toResponseDTOList(requests);
    }

    /**
     * Retrieves all leave requests for a specific employee.
     *
     * @param employeeId the ID of the employee
     * @return a list of leave request DTOs
     */

    @Transactional(readOnly = true)
    public List<LeaveRequestDTO> getAllRequestsByEmplId(String employeeId) {
        log.debug("Fetching all leave requests for employee: {}", employeeId);
        
        List<LeaveRequest> requests = leaveRequestRepository.findByEmployeeEmplIdOrderByVacationStartDateDesc(employeeId);
        return leaveRequestMapper.toResponseDTOList(requests);
    }

    /**
     * Creates a new leave request for an employee.
     *
     * @param employeeId the ID of the employee
     * @param createDTO  the leave request data
     * @return the created leave request DTO
     */

    public LeaveRequestDTO createLeaveRequest(String employeeId, CreateLeaveRequestDTO createDTO) {
        log.info("Creating leave request for employee: {}", employeeId);
        
        Employee employee = employeeRepository.findByEmplId(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + employeeId));
        
        validateLeaveRequest(employee, createDTO);
        
        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setEmployeeId(employee);
        leaveRequest.setFullName(employee.getFullName());
        leaveRequest.setVacationStartDate(createDTO.getVacationStartDate());
        leaveRequest.setVacationEndDate(createDTO.getVacationEndDate());
        leaveRequest.setDaysRequested(calculateWorkingDays(createDTO.getVacationStartDate(), createDTO.getVacationEndDate()));
        leaveRequest.setReason(createDTO.getReason());
        leaveRequest.setStatus(LeaveStatus.PENDING);
        leaveRequest.setRequestTimestamp(Instant.now());
        
        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);
        log.info("Leave request created with ID: {} for employee: {}", savedRequest.getLeaveId(), employeeId);

        return leaveRequestMapper.toResponseDTO(savedRequest);
    }

    /**
     * Cancels a leave request for an employee.
     *
     * @param employeeId the ID of the employee
     * @param requestId  the ID of the leave request to cancel
     */

    public void cancelLeaveRequest(String employeeId, Long requestId) {
    LeaveRequest request = leaveRequestRepository.findById(requestId)
        .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + requestId));

    if (request.getEmployeeId() == null || !request.getEmployeeId().getEmplId().equals(employeeId)) {
        throw new BusinessException("You do not have a leave request with ID: " + requestId);
    }

    leaveRequestRepository.delete(request);
    log.info("Leave request ID: {} canceled by employee: {}", requestId, employeeId);
}


    /**
     * Processes a leave request by a manager.
     *
     * @param requestId the ID of the leave request to process
     * @param managerId the ID of the manager processing the request
     * @param processDTO the process leave request data
     * @return the processed leave request DTO
     */

    public LeaveRequestDTO processRequest(Long requestId, String managerId, ProcessLeaveRequestDTO processDTO) {
        log.info("Processing leave request ID: {} by manager: {}", requestId, managerId);
        
        LeaveRequest request = leaveRequestRepository.findById(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + requestId));

        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException("Leave request has already been processed");
        }

        request.setStatus(processDTO.getStatus());
        request.setResolvedBy(managerId);
        request.setResolutionComment(processDTO.getManagerComments());
        request.setProcessedDate(Instant.now());

        log.debug("Process DTO received - Status: {}, Comment: {}", 
          processDTO.getStatus(), processDTO.getManagerComments());

        
        if (processDTO.getStatus() == LeaveStatus.APPROVED) {
            updateEmployeeVacationDays(request.getEmployeeId(), request.getDaysRequested());
        }
        
        LeaveRequest updatedRequest = leaveRequestRepository.save(request);
        log.info("Leave request ID: {} processed as: {} by manager: {}", requestId, processDTO.getStatus(), managerId);
        
        return leaveRequestMapper.toResponseDTO(updatedRequest);
    }
    
    /**
     * Retrieves overlapping leave requests for a given date range.
     *
     * @param startDate the start date of the range
     * @param endDate   the end date of the range
     * @return a list of overlapping leave request DTOs
     */
    @Transactional(readOnly = true)
    public List<LeaveRequestDTO> getOverlappingRequests(LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching overlapping requests between {} and {}", startDate, endDate);
        
        List<LeaveRequest> overlappingRequests = leaveRequestRepository.findOverlappingRequests(startDate, endDate);
        return leaveRequestMapper.toResponseDTOList(overlappingRequests);
    }
    

    /**
     * Retrieves the remaining vacation days for an employee.
     *
     * @param employeeId the ID of the employee
     * @return the number of remaining vacation days
     */
    @Transactional(readOnly = true)
    public int getRemainingVacationDays(String employeeId) {
        log.debug("Fetching remaining vacation days for employee: {}", employeeId);
        
        return employeeRepository.findVacationDaysRemainingByEmplId(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + employeeId));
    }

    /**
     * Validates the leave request details.
     *
     * @param employee the employee making the request
     * @param createDTO the leave request data
     */

    private void validateLeaveRequest(Employee employee, CreateLeaveRequestDTO createDTO) {
        LocalDate vacationStartDate = createDTO.getVacationStartDate();
        LocalDate vacationEndDate = createDTO.getVacationEndDate();

        // Validate dates 
        if (vacationStartDate.isAfter(vacationEndDate)) {
            throw new BusinessException("Start date cannot be after end date");
        }

        if (vacationStartDate.isBefore(LocalDate.now())) {
            throw new BusinessException("Leave request cannot be in the past");
        }
        
        // Leave duration must be at least a day
        int daysRequested = calculateWorkingDays(vacationStartDate, vacationEndDate);
        if (daysRequested <= 0) {
            throw new BusinessException("Leave request must be for at least 1 working day");
        }
        
        // Check if employee has enough vacation days
        if (employee.getVacationDaysRemaining() < daysRequested) {
            throw new BusinessException("Insufficient vacation days remaining. Available days: " 
                + employee.getVacationDaysRemaining() + ", Requested: " + daysRequested);
        }
        
        // Check for conflicting approved requests
        List<LeaveRequest> conflictingRequests = leaveRequestRepository
            .findConflictingRequests(employee.getEmplId(), vacationStartDate, vacationEndDate);
        
        if (!conflictingRequests.isEmpty()) {
            throw new BusinessException("Leave request conflicts with existing leave");
        }

        // Calculate total pending + approved days for current year
        Integer approvedDays = leaveRequestRepository.findApprovedDaysForCurrentYear(employee.getEmplId());
        if (approvedDays == null) approvedDays = 0;

        // Get pending days
        List<LeaveRequest> pendingRequests = leaveRequestRepository
            .findByEmployeeEmplIdAndStatusOrderByVacationStartDateDesc(employee.getEmplId(), LeaveStatus.PENDING);

        int pendingDays = pendingRequests.stream()
            .mapToInt(LeaveRequest::getDaysRequested)
            .sum();

        int totalCommittedDays = approvedDays + pendingDays + daysRequested;

        if (totalCommittedDays > employee.getVacationDaysRemaining() + approvedDays) {
            throw new BusinessException("Total pending and requested days exceed available vacation balance");
        }
    }

    /**
     * Calculates the number of working days between two dates.
     *
     * @param startDate the start date
     * @param endDate   the end date
     * @return the number of working days
     */

    public int calculateWorkingDays(LocalDate startDate, LocalDate endDate) {
        int workingDays = 0;
        LocalDate current = startDate;
        
        while (!current.isAfter(endDate)) {
            if (current.getDayOfWeek().getValue() <= 5) {
                workingDays++;
            }
            current = current.plusDays(1);
        }
        return workingDays;
    }

    /**
     * Updates the employee's remaining vacation days.
     *
     * @param employee    the employee to update
     * @param daysToDeduct the number of days to deduct
     */
    private void updateEmployeeVacationDays(Employee employee, int daysToDeduct) {
        int currentDays = employee.getVacationDaysRemaining();
        employee.setVacationDaysRemaining(currentDays - daysToDeduct);
        employeeRepository.save(employee);
        
        log.info("Updated vacation days for employee {}: Current Leave Balance {}", 
            employee.getEmplId(), employee.getVacationDaysRemaining());
    }  
}