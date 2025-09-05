package com.Impact.vacationLeaveManagement.exception;

/*
 * This class represents a business exception that can occur within the application.
 * It extends the RuntimeException class to provide a custom exception type.
 * 
 */

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
    
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}