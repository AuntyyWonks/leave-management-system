package com.Impact.vacationLeaveManagement.controller;

import com.Impact.vacationLeaveManagement.dto.LeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.ProcessLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import com.Impact.vacationLeaveManagement.security.CustomUserDetails;
import com.Impact.vacationLeaveManagement.service.LeaveRequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/*
 * This class handles manager-related requests.
 * It provides endpoints for managing leave requests.
 * It uses Spring Security for authorization.
 * 
 */

@RestController
@RequestMapping("/api/manager")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('MANAGER')")
@Slf4j
public class ManagerController {

    private final LeaveRequestService leaveRequestService;

    // Endpoint to get all leave requests available - filter by status
    @GetMapping("/requests")
    public ResponseEntity<List<LeaveRequestDTO>> getAllRequests(
            @RequestParam(required = false) LeaveStatus status) {
        List<LeaveRequestDTO> requests = leaveRequestService.getAllRequestsByStatus(status);
        return ResponseEntity.ok(requests);
    }

    // Endpoint to process a leave request by leave ID
    @PutMapping("/requests/{leaveId}/process")
    public ResponseEntity<LeaveRequestDTO> processRequest(
            @PathVariable Long leaveId,
            @Valid @RequestBody ProcessLeaveRequestDTO processDTO,
            @AuthenticationPrincipal CustomUserDetails user) {

        String managerId = user.getEmployee().getEmplId();
        LeaveRequestDTO processedRequest = leaveRequestService.processRequest(leaveId, managerId, processDTO);
        return ResponseEntity.ok(processedRequest);
    }

    // Endpoint to get all leave requests for a specific employee
    @GetMapping("/requests/employee/{employeeId}")
    public ResponseEntity<List<LeaveRequestDTO>> getEmployeeRequests(
            @PathVariable String employeeId,
            @RequestParam(required = false) LeaveStatus status) {

        List<LeaveRequestDTO> requests = leaveRequestService.getRequestsForEmployee(employeeId, status);
        return ResponseEntity.ok(requests);
    }

    // Endpoint to get all overlapping leave requests over a specific period
    @GetMapping("/requests/overlapping")
    public ResponseEntity<List<LeaveRequestDTO>> getOverlappingRequests(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vacationStartDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vacationEndDate) {

        if (vacationStartDate.isAfter(vacationEndDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        List<LeaveRequestDTO> requests = leaveRequestService.getOverlappingRequests(vacationStartDate, vacationEndDate);
        return ResponseEntity.ok(requests);
    }
}