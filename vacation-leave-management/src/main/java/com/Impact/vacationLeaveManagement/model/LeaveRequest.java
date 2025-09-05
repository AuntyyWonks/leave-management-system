package com.Impact.vacationLeaveManagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

/* This is the LeaveRequest model class.
 * It represents a leave request in the database.
 */

@Entity
@Table(name = "leave_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long leaveId;

    @Column(name = "employee_name", nullable = false)
    private String fullName;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @NotNull(message = "Employee ID is required")
    private Employee employeeId;

    @Column(name = "start_date", nullable = false)
    @NotNull(message = "Start date is required")
    private LocalDate vacationStartDate;

    @Column(name = "end_date", nullable = false)
    @NotNull(message = "End date is required")
    private LocalDate vacationEndDate;
    
    @Column(name = "days_requested", nullable = false)
    private int daysRequested;
    
    @Column(name = "reason", length = 500)
    private String reason;
    
    @Enumerated(EnumType.STRING)
    private LeaveStatus status;

    @Column(name = "resolved_by")
    private String resolvedBy;
    
    @Column(name = "resolution_comment", length = 500)
    private String resolutionComment;
    
    @Column(name = "request_date", nullable = false)
    private Instant requestTimestamp;

    @Column(name = "processed_date")
    private Instant processedDate;
    
    @PrePersist
    // method to set the request timestamp before persisting the entity
    protected void onCreate() {
        if (requestTimestamp == null) {
            requestTimestamp = Instant.now();
        }
    }
    
    @PreUpdate
    // method to update the timestamp before updating the entity
    protected void onUpdate() {
        if (status != LeaveStatus.PENDING && processedDate == null) {
            processedDate = Instant.now();
        }
    }

    // method to get the full name of the employee
    public String getFullName() {
        return fullName;
    }

}