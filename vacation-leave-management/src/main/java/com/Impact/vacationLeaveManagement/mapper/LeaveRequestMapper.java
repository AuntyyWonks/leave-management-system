package com.Impact.vacationLeaveManagement.mapper;

import com.Impact.vacationLeaveManagement.dto.CreateLeaveRequestDTO;
import com.Impact.vacationLeaveManagement.dto.LeaveRequestDTO;
import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.LeaveRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/*
 * Maps a LeaveRequest entity to LeaveRequestDTO
 * and all its fields.
 * Also maps a list of LeaveRequest entities to LeaveRequestDTOs.
 */

@Component
@RequiredArgsConstructor
@Slf4j
public class LeaveRequestMapper {

    private Employee employee;

    // Maps a LeaveRequest entity to LeaveRequestDTO
    public LeaveRequestDTO toResponseDTO(LeaveRequest request) {
        if (request == null) return null;

        return LeaveRequestDTO.builder()
                .leaveId(request.getLeaveId())
                .fullName(request.getFullName())
                .employee(request.getEmployeeId().getEmplId())
                .status(request.getStatus())
                .resolvedBy(request.getResolvedBy() != null ? request.getResolvedBy() : null)
                .requestTimestamp(request.getRequestTimestamp())
                .processedDate(request.getProcessedDate())
                .vacationStartDate(request.getVacationStartDate())
                .vacationEndDate(request.getVacationEndDate())
                .reason(request.getReason())
                .resolutionComment(request.getResolutionComment())
                .vacationDaysRequested(request.getDaysRequested())
                .build();
    }

    // Maps a list of LeaveRequest entities to LeaveRequestDTOs
    public List<LeaveRequestDTO> toResponseDTOList(List<LeaveRequest> requests) {
        return Optional.ofNullable(requests)
                .map(list -> list.stream()
                        .map(this::toResponseDTO)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()))
                .orElse(Collections.emptyList());
    }

    // Maps CreateLeaveRequestDTO to LeaveRequest entity
    public LeaveRequest toEntity(CreateLeaveRequestDTO dto, Employee author) {
        if (dto == null || author == null) {
            throw new IllegalArgumentException("DTO and author cannot be null");
        }

        return LeaveRequest.builder()
                .fullName(author.getFullName())
                .employeeId(author)
                .vacationStartDate(dto.getVacationStartDate())
                .vacationEndDate(dto.getVacationEndDate())
                .reason(dto.getReason())
                .status(dto.getStatus())
                .requestTimestamp(Instant.now())
                .build();
    }

}