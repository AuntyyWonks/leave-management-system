package com.Impact.vacationLeaveManagement.repository;

import com.Impact.vacationLeaveManagement.model.LeaveRequest;
import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/* This is the LeaveRequestRepository interface.
 * It provides methods to interact with the LeaveRequest entity in the database.
 */

@Repository 
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    
    List<LeaveRequest> findByEmployeeEmplIdOrderByVacationStartDateDesc(String employeeId);
    
    List<LeaveRequest> findByEmployeeEmplIdAndStatusOrderByVacationStartDateDesc(String employeeId, LeaveStatus status);
    
    List<LeaveRequest> findByStatusOrderByVacationStartDateDesc(LeaveStatus status);
    
    List<LeaveRequest> findAllByOrderByVacationStartDateDesc();
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE " +
           "(lr.vacationStartDate BETWEEN :vacationStartDate AND :vacationEndDate) OR " +
           "(lr.vacationEndDate BETWEEN :vacationStartDate AND :vacationEndDate) OR " +
           "(lr.vacationStartDate <= :vacationStartDate AND lr.vacationEndDate >= :vacationEndDate)")
    List<LeaveRequest> findOverlappingRequests(
            @Param("vacationStartDate") LocalDate vacationStartDate,
            @Param("vacationEndDate") LocalDate vacationEndDate
    );
    
    @Query("SELECT SUM(lr.daysRequested) FROM LeaveRequest lr WHERE " +
           "lr.employee.emplId = :emplId AND lr.status = 'APPROVED' AND " +
           "YEAR(lr.vacationStartDate) = YEAR(CURRENT_DATE)")
    Integer findApprovedDaysForCurrentYear(@Param("emplId") String emplId);
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE " +
           "lr.employee.emplId = :emplId AND lr.status IN ('APPROVED', 'PENDING') AND " +
           "((lr.vacationStartDate BETWEEN :vacationStartDate AND :vacationEndDate) OR " +
           "(lr.vacationEndDate BETWEEN :vacationStartDate AND :vacationEndDate) OR " +
           "(lr.vacationStartDate <= :vacationStartDate AND lr.vacationEndDate >= :vacationEndDate))")
    List<LeaveRequest> findConflictingRequests(
            @Param("emplId") String emplId,
            @Param("vacationStartDate") LocalDate vacationStartDate,
            @Param("vacationEndDate") LocalDate vacationEndDate
    );
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE " +
           "lr.employee.emplId = :emplId AND lr.status = 'APPROVED' AND " +
           "(lr.vacationStartDate BETWEEN :vacationStartDate AND :vacationEndDate OR " +
           "lr.vacationEndDate BETWEEN :vacationStartDate AND :vacationEndDate)")
    List<LeaveRequest> findConflictingApprovedRequests(
            @Param("emplId") String emplId,
            @Param("vacationStartDate") LocalDate vacationStartDate,
            @Param("vacationEndDate") LocalDate vacationEndDate
    );
}