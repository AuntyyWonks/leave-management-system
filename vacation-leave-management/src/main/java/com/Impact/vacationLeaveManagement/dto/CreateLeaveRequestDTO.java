package com.Impact.vacationLeaveManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

/*
 * This class represents a request to create a new leave request.
 * It contains the necessary information for the leave request.
 * It uses Lombok annotations for boilerplate code reduction.
 * 
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLeaveRequestDTO {
    @NotNull(message = "Vacation start date is required")
    @FutureOrPresent(message = "Vacation start date must be today or in the future")
    @JsonProperty("vacation_start_date")
    private LocalDate vacationStartDate;

    @NotNull(message = "Vacation end date is required")
    @FutureOrPresent(message = "Vacation end date must be today or in the future")
    @JsonProperty("vacation_end_date")
    private LocalDate vacationEndDate;

    private String reason;

    // Default status is PENDING
    @Builder.Default
    private LeaveStatus status = LeaveStatus.PENDING;

    private int daysRequested;

    @AssertTrue(message = "Vacation end date must be today or in the future")
    public boolean isValidDateRange() {
        if (vacationStartDate == null || vacationEndDate == null) {
            return true;
        }
        return !vacationEndDate.isBefore(vacationStartDate);
    }

    public void setDaysRequested(int i) {
        this.daysRequested = i;
    }

}