package com.Impact.vacationLeaveManagement.repository;

import com.Impact.vacationLeaveManagement.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/* This is the EmployeeRepository interface.
 * It provides methods to interact with the Employee entity in the database.
 */

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmplId(String emplId);
        
    boolean existsByEmplId(String emplId);
        
    @Query("SELECT e.vacationDaysRemaining FROM Employee e WHERE e.emplId = :emplId")
    Optional<Integer> findVacationDaysRemainingByEmplId(@Param("emplId") String emplId);
}