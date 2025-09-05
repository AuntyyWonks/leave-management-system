package com.Impact.vacationLeaveManagement.dto;

import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

/*
 * This class represents a leave request.
 * It contains the necessary information for the leave request to be created.
 * It uses Lombok annotations for boilerplate code reduction.
 * 
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveRequestDTO {

    private Long leaveId;
    private String employee;  // This represents the employee ID for the employee making the request
    private String fullName;
    private LeaveStatus status;
    @JsonProperty("resolved_by")
    private String resolvedBy;
    @JsonProperty("request_created_at")
    private Instant requestTimestamp;
    @JsonProperty("vacation_start_date")
    private LocalDate vacationStartDate;
    @JsonProperty("vacation_end_date")
    private LocalDate vacationEndDate;
    private String reason;
    @JsonProperty("resolution_comment")
    private String resolutionComment;
    @JsonProperty("resolved_at")
    private Instant processedDate;
    @JsonProperty("days_requested")
    private int vacationDaysRequested;
    @JsonProperty("days_remaining")
    private int vacationDaysRemaining;

    // This method accurately calculates the number of leave days requested.
    public int getNumberOfLeaveDaysRequested() {
        if (vacationStartDate == null || vacationEndDate == null) return 0;
        return (int) ChronoUnit.DAYS.between(vacationStartDate, vacationEndDate) + 1;
    }

}