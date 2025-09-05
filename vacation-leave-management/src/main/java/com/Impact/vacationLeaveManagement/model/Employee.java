package com.Impact.vacationLeaveManagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/*
 * This is the Employee model class.
 * It represents an employee in the database.
 */

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "First name is required")
    private String firstName;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Last name is required")
    private String lastName;

    @Column(name = "empl_id", nullable = false, unique = true)
    @NotBlank(message = "Employee ID is required")
    private String emplId;
     
    @Column(name = "password_hash", nullable = false)
    @NotBlank(message = "Password is required")
    private String passwordHash; 

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "Role is required")
    private Roles role;

    @Builder.Default
    @Column(name = "vacation_days_remaining", nullable = false) 
    private int vacationDaysRemaining = 30; 

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
    
    @Builder.Default
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<LeaveRequest> leaveRequests = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }
    
    @PreUpdate
    // method to update the timestamp before updating the entity
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    // method to get the full name of the employee
    public String getFullName() {
        if (firstName == null || lastName == null) {
            return "";
        }
        return capitalizeFirstLetter(firstName) + " " + capitalizeFirstLetter(lastName);
    }

    // method to format the employee's name
    private String capitalizeFirstLetter(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }

    public int getLeaveDaysAvailable() {
        return vacationDaysRemaining;
    }
}