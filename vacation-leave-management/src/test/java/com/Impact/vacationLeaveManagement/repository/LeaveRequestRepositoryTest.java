package com.Impact.vacationLeaveManagement.repository;

import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.LeaveRequest;
import com.Impact.vacationLeaveManagement.model.LeaveStatus;
import com.Impact.vacationLeaveManagement.model.Roles;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/*
 * Test class to verify the behavior of LeaveRequestRepository
 * Managing leave conflicts and approvals
 */

@DataJpaTest
@ActiveProfiles("test")
public class LeaveRequestRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    private Employee employee1;
    private Employee employee2;
    private LeaveRequest leaveRequest1;
    private LeaveRequest leaveRequest2;
    private LeaveRequest leaveRequest3;
    private LeaveRequest leaveRequest4;

    @BeforeEach
    void setUp() {
        // Create test employees with all required fields
        employee1 = new Employee();
        employee1.setEmplId("EMP001");
        employee1.setFirstName("John");
        employee1.setLastName("Doe");
        employee1.setPasswordHash("hashedpassword123"); 
        employee1.setRole(Roles.EMPLOYEE); 
        entityManager.persistAndFlush(employee1);

        employee2 = new Employee();
        employee2.setEmplId("EMP002");
        employee2.setFirstName("Jimmy");
        employee2.setLastName("Lou");
        employee2.setPasswordHash("hashedpassword123");
        employee2.setRole(Roles.EMPLOYEE);
        entityManager.persistAndFlush(employee2);

        // Create test leave requests
        leaveRequest1 = new LeaveRequest();
        leaveRequest1.setEmployeeId(employee1);
        leaveRequest1.setFullName("John Doe");
        leaveRequest1.setVacationStartDate(LocalDate.of(2024, 6, 1));
        leaveRequest1.setVacationEndDate(LocalDate.of(2024, 6, 5));
        leaveRequest1.setDaysRequested(5);
        leaveRequest1.setStatus(LeaveStatus.PENDING);
        leaveRequest1.setReason("Summer vacation");
        entityManager.persistAndFlush(leaveRequest1);

        leaveRequest2 = new LeaveRequest();
        leaveRequest2.setEmployeeId(employee1);
        leaveRequest2.setFullName("John Doe");
        leaveRequest2.setVacationStartDate(LocalDate.of(2024, 8, 15));
        leaveRequest2.setVacationEndDate(LocalDate.of(2024, 8, 20));
        leaveRequest2.setDaysRequested(6);
        leaveRequest2.setStatus(LeaveStatus.APPROVED);
        leaveRequest2.setReason("Family time");
        entityManager.persistAndFlush(leaveRequest2);

        leaveRequest3 = new LeaveRequest();
        leaveRequest3.setEmployeeId(employee2);
        leaveRequest3.setFullName("Jimmy Lou");
        leaveRequest3.setVacationStartDate(LocalDate.of(2024, 7, 10));
        leaveRequest3.setVacationEndDate(LocalDate.of(2024, 7, 15));
        leaveRequest3.setDaysRequested(6);
        leaveRequest3.setStatus(LeaveStatus.APPROVED);
        leaveRequest3.setReason("Personal leave");
        entityManager.persistAndFlush(leaveRequest3);

        leaveRequest4 = new LeaveRequest();
        leaveRequest4.setEmployeeId(employee1);
        leaveRequest4.setFullName("John Doe");
        leaveRequest4.setVacationStartDate(LocalDate.of(2024, 3, 1));
        leaveRequest4.setVacationEndDate(LocalDate.of(2024, 3, 3));
        leaveRequest4.setDaysRequested(3);
        leaveRequest4.setStatus(LeaveStatus.REJECTED);
        leaveRequest4.setReason("Sick leave");
        entityManager.persistAndFlush(leaveRequest4);
    }

    @Test
    // Find leave requests by employee ID, ordered by vacation start date (descending order)
    void testFindByEmployeeEmplIdOrderByVacationStartDateDesc() {
        String employeeId = "EMP001";

        List<LeaveRequest> requests = leaveRequestRepository.findByEmployeeEmplIdOrderByVacationStartDateDesc(employeeId);

        assertThat(requests).hasSize(3);
        assertThat(requests.get(0)).isEqualTo(leaveRequest2);  // August
        assertThat(requests.get(1)).isEqualTo(leaveRequest1);  // June
        assertThat(requests.get(2)).isEqualTo(leaveRequest4);  // March
    }

    @Test
    // Find leave requests by employee ID and status, ordered by vacation start date (descending order)
    void testFindByEmployeeEmplIdAndStatusOrderByVacationStartDateDesc() {
        String employeeId = "EMP001";
        LeaveStatus status = LeaveStatus.APPROVED;

        List<LeaveRequest> requests = leaveRequestRepository.findByEmployeeEmplIdAndStatusOrderByVacationStartDateDesc(employeeId, status);

        assertThat(requests).hasSize(1);
        assertThat(requests.get(0)).isEqualTo(leaveRequest2);
        assertThat(requests.get(0).getStatus()).isEqualTo(LeaveStatus.APPROVED);
    }

    @Test
    // Find leave requests by status, ordered by vacation start date (descending order)
    void testFindByStatusOrderByVacationStartDateDesc() {
        LeaveStatus status = LeaveStatus.APPROVED;

        List<LeaveRequest> requests = leaveRequestRepository.findByStatusOrderByVacationStartDateDesc(status);

        assertThat(requests).hasSize(2);
        assertThat(requests.get(0)).isEqualTo(leaveRequest2); // August
        assertThat(requests.get(1)).isEqualTo(leaveRequest3); // July
        requests.forEach(request -> assertThat(request.getStatus()).isEqualTo(LeaveStatus.APPROVED));
    }

    @Test
    // Find all leave requests, ordered by vacation start date (descending order)
    void testFindAllByOrderByVacationStartDateDesc() {
        List<LeaveRequest> requests = leaveRequestRepository.findAllByOrderByVacationStartDateDesc();

        assertThat(requests).hasSize(4);
        assertThat(requests.get(0)).isEqualTo(leaveRequest2); // August
        assertThat(requests.get(1)).isEqualTo(leaveRequest3); // July
        assertThat(requests.get(2)).isEqualTo(leaveRequest1); // June
        assertThat(requests.get(3)).isEqualTo(leaveRequest4); // March
    }

    @Test
    // Find overlapping leave requests (complete overlap)
    void testFindOverlappingRequests_CompleteOverlap() {
        LocalDate startDate = LocalDate.of(2024, 6, 1);
        LocalDate endDate = LocalDate.of(2024, 6, 5);

        List<LeaveRequest> overlappingRequests = leaveRequestRepository.findOverlappingRequests(startDate, endDate);
        assertThat(overlappingRequests).hasSize(1);
        assertThat(overlappingRequests.get(0)).isEqualTo(leaveRequest1);
    }

    @Test
    // Find overlapping leave requests (partial overlap)
    void testFindOverlappingRequests_PartialOverlap() {
        LocalDate startDate = LocalDate.of(2024, 6, 3);
        LocalDate endDate = LocalDate.of(2024, 6, 10);

        List<LeaveRequest> overlappingRequests = leaveRequestRepository.findOverlappingRequests(startDate, endDate);
        assertThat(overlappingRequests).hasSize(1);
        assertThat(overlappingRequests.get(0)).isEqualTo(leaveRequest1);
    }

    @Test
    // Find overlapping leave requests (contains existing request)
    void testFindOverlappingRequests_ContainsExistingRequest() {
        LocalDate startDate = LocalDate.of(2024, 5, 25);
        LocalDate endDate = LocalDate.of(2024, 6, 10);

        List<LeaveRequest> overlappingRequests = leaveRequestRepository.findOverlappingRequests(startDate, endDate);
        assertThat(overlappingRequests).hasSize(1);
        assertThat(overlappingRequests.get(0)).isEqualTo(leaveRequest1);
    }

    @Test
    // Find overlapping leave requests (no overlap)
    void testFindOverlappingRequests_NoOverlap() {
        LocalDate startDate = LocalDate.of(2024, 9, 1);
        LocalDate endDate = LocalDate.of(2024, 9, 5);

        List<LeaveRequest> overlappingRequests = leaveRequestRepository.findOverlappingRequests(startDate, endDate);
        assertThat(overlappingRequests).isEmpty();
    }


    @Test
    // Find approved days for current year returns correct sum
    void testFindApprovedDaysForCurrentYear_NoApprovedRequests() {
        Employee employee3 = new Employee();
        employee3.setEmplId("EMP003");
        employee3.setFirstName("Bob");
        employee3.setLastName("Dylan");
        employee3.setPasswordHash("hashedpassword123");
        employee3.setRole(Roles.EMPLOYEE);
        entityManager.persistAndFlush(employee3);

        Integer approvedDays = leaveRequestRepository.findApprovedDaysForCurrentYear("EMP003");

        assertThat(approvedDays).isNull();
    }

    @Test
    // Find conflicting approved requests returns overlapping approved requests
    void testFindConflictingApprovedRequests() {
        // approved leaves that overlap with the given date range 
        String emplId = "EMP001";
        LocalDate startDate = LocalDate.of(2024, 8, 18);
        LocalDate endDate = LocalDate.of(2024, 8, 25);

        List<LeaveRequest> conflictingRequests = leaveRequestRepository.findConflictingApprovedRequests(
                emplId, startDate, endDate);

        assertThat(conflictingRequests).hasSize(1);
        assertThat(conflictingRequests.get(0)).isEqualTo(leaveRequest2);
        assertThat(conflictingRequests.get(0).getStatus()).isEqualTo(LeaveStatus.APPROVED);
    }

    @Test
    // Find conflicting approved requests with no conflicts returns empty
    void testFindConflictingApprovedRequests_NoConflicts() {
        // Create a leave request for employee1
        String emplId = "EMP001";
        LocalDate startDate = LocalDate.of(2024, 9, 1);
        LocalDate endDate = LocalDate.of(2024, 9, 5);

        List<LeaveRequest> conflictingRequests = leaveRequestRepository.findConflictingApprovedRequests(
                emplId, startDate, endDate);
        // There should be no conflicts
        assertThat(conflictingRequests).isEmpty();
    }

    @Test
    // Find conflicting approved requests for different employee returns empty"
    void testFindConflictingApprovedRequests_DifferentEmployee() {
        // Create a leave request for employee1
        String emplId = "EMP002";
        LocalDate startDate = LocalDate.of(2024, 8, 15);
        LocalDate endDate = LocalDate.of(2024, 8, 20);

        List<LeaveRequest> conflictingRequests = leaveRequestRepository.findConflictingApprovedRequests(
                emplId, startDate, endDate);

        // Should not find conflicts for employee2 even though dates overlap with employee1's request
        assertThat(conflictingRequests).isEmpty();
    }

    @Test
    // Find conflicting approved requests ignores non-approved statuses
    void testFindConflictingApprovedRequests_OnlyApprovedRequests() {
        // Create a pending request that overlaps but shouldn't be returned
        LeaveRequest pendingRequest = new LeaveRequest();
        pendingRequest.setEmployeeId(employee1);
        pendingRequest.setFullName("John Doe");
        pendingRequest.setVacationStartDate(LocalDate.of(2024, 8, 17));
        pendingRequest.setVacationEndDate(LocalDate.of(2024, 8, 22));
        pendingRequest.setDaysRequested(6);
        pendingRequest.setStatus(LeaveStatus.PENDING);
        pendingRequest.setReason("Overlapping pending request");
        entityManager.persistAndFlush(pendingRequest);

        String emplId = "EMP001";
        LocalDate startDate = LocalDate.of(2024, 8, 16);
        LocalDate endDate = LocalDate.of(2024, 8, 23);

        List<LeaveRequest> conflictingRequests = leaveRequestRepository.findConflictingApprovedRequests(
                emplId, startDate, endDate);

        // Should only return the approved request, not the pending one
        assertThat(conflictingRequests).hasSize(1);
        assertThat(conflictingRequests.get(0)).isEqualTo(leaveRequest2);
        assertThat(conflictingRequests.get(0).getStatus()).isEqualTo(LeaveStatus.APPROVED);
    }
}