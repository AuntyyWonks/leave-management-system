package com.Impact.vacationLeaveManagement.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/*
 * This class represents an error response that is returned
 * when an exception occurs in the application.
 * It contains information about the error, including the
 * timestamp, status, error message, and request path.
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
}