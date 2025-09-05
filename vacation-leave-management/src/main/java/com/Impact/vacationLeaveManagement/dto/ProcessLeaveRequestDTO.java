package com.Impact.vacationLeaveManagement.dto;

import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
 * This class represents a request to process a leave request.
 * It contains the necessary information for the processing of the leave request.
 * It uses Lombok annotations for boilerplate code reduction.
 * 
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessLeaveRequestDTO {
    
    @NotNull(message = "Status is required")
    private LeaveStatus status;

    @Size(max = 500, message = "Manager comment (Max 500 characters)")
    private String managerComments;
}