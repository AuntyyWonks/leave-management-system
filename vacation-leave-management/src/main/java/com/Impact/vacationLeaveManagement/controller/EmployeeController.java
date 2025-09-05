package com.Impact.vacationLeaveManagement.controller;

import com.Impact.vacationLeaveManagement.dto.CreateLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.LeaveRequestDTO;
import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import com.Impact.vacationLeaveManagement.security.CustomUserDetails;
import com.Impact.vacationLeaveManagement.service.LeaveRequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * This class handles employee-related requests.
 * It provides endpoints for managing leave requests.
 * It uses Spring Security for authorization.
 * 
 */

@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('EMPLOYEE') or hasAuthority('MANAGER')")
@Slf4j
class EmployeeController {

    private final LeaveRequestService leaveRequestService;

    // Endpoint to get all leave requests for the authenticated employee
    @GetMapping("/my-leave-requests")
    public ResponseEntity<List<LeaveRequestDTO>> getMyRequests(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(required = false) LeaveStatus status) {
        
        String employeeId = user.getEmployee().getEmplId();
        List<LeaveRequestDTO> requests = leaveRequestService.getRequestsForEmployee(employeeId, status);
        return ResponseEntity.ok(requests);
    }

    // Endpoint to request leave
    @PostMapping("/request-leave")
    public ResponseEntity<LeaveRequestDTO> requestLeave(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody CreateLeaveRequestDTO createDTO) {

        String employeeId = user.getEmployee().getEmplId();
        LeaveRequestDTO createdRequest = leaveRequestService.createLeaveRequest(employeeId, createDTO);
        return ResponseEntity.status(201).body(createdRequest);
    }

    // Endpoint to cancel leave
    @DeleteMapping("/cancel-leave/{requestId}")
    public ResponseEntity<Map<String, Object>> cancelLeave(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long requestId) {

        String employeeId = user.getEmployee().getEmplId();
        leaveRequestService.cancelLeaveRequest(employeeId, requestId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Leave request successfully cancelled");
        response.put("leaveId", requestId);
        response.put("status", "CANCELLED");

        return ResponseEntity.ok(response);
    }

    // Endpoint to get remaining vacation days
    @GetMapping("/remaining-days")
    public ResponseEntity<Map<String, String>> getRemainingDays(@AuthenticationPrincipal CustomUserDetails user) {
        String employeeId = user.getEmployee().getEmplId();
        int remainingDays = leaveRequestService.getRemainingVacationDays(employeeId);
        return ResponseEntity.ok(Map.of("message", String.format("%s has %d remaining vacation days", employeeId, remainingDays)));
    }
}
