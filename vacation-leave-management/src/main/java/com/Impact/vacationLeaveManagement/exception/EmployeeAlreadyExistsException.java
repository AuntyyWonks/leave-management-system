package com.Impact.vacationLeaveManagement.exception;

/*
 * This class represents an exception that is thrown when an employee
 * with the same ID already exists in the system.
 */

public class EmployeeAlreadyExistsException extends RuntimeException {
    public EmployeeAlreadyExistsException(String message) {
        super(message);
    }
    
    public EmployeeAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}