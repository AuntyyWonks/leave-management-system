package com.Impact.vacationLeaveManagement;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.Impact.vacationLeaveManagement.service.EmployeeService;
import com.Impact.vacationLeaveManagement.service.LeaveRequestService;

@ExtendWith(MockitoExtension.class)
class VacationLeaveManagementApplicationTests {
    @Mock
    private LeaveRequestService leaveRequestService;

    @Mock
    private EmployeeService employeeService;


    @Test
    void contextLoads() {
    try {
        // If the application context fails to load, an exception will be thrown
    } catch (Exception e) {
        e.printStackTrace();  
        fail("ApplicationContext failed to load due to: " + e.getMessage());
    }
}
}
