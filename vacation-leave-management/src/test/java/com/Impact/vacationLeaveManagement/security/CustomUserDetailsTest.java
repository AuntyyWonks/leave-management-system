package com.Impact.vacationLeaveManagement.security;

import com.Impact.vacationLeaveManagement.model.Employee;
import com.Impact.vacationLeaveManagement.model.Roles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.Collection;
import static org.assertj.core.api.Assertions.assertThat;

/*
 * This Unittest is to verify the behavior of the CustomUserDetails class.
 * It's important to ensure that the security layer correctly handles user details.
 */

class CustomUserDetailsTest {

    private Employee employee;
    private CustomUserDetails customUserDetails;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setEmplId("EMP001");
        employee.setPasswordHash("$2a$10$hashedPassword");
        employee.setRole(Roles.EMPLOYEE);
        
        customUserDetails = new CustomUserDetails(employee);
    }

    @Test
    void testGetAuthorities_EmployeeRole() {
        employee.setRole(Roles.EMPLOYEE);
        customUserDetails = new CustomUserDetails(employee);

        Collection<? extends GrantedAuthority> authorities = customUserDetails.getAuthorities();

        assertThat(authorities).hasSize(1);
        assertThat(authorities).allMatch(a -> a.equals(new SimpleGrantedAuthority("EMPLOYEE")));
    }

    @Test
    void testGetAuthorities_ManagerRole() {
        employee.setRole(Roles.MANAGER);
        customUserDetails = new CustomUserDetails(employee);

        Collection<? extends GrantedAuthority> authorities = customUserDetails.getAuthorities();

        assertThat(authorities).hasSize(1);
        assertThat(authorities).allMatch(a -> a.equals(new SimpleGrantedAuthority("MANAGER")));
    }

    @Test
    void testGetPassword() {
        String password = customUserDetails.getPassword();

        assertThat(password).isEqualTo("$2a$10$hashedPassword");
    }

    @Test
    void testGetUsername() {
        String username = customUserDetails.getUsername();
        assertThat(username).isEqualTo("EMP001");
    }

    @Test
    void testIsAccountNonExpired() {
        boolean isNonExpired = customUserDetails.isAccountNonExpired();
        assertThat(isNonExpired).isTrue();
    }

    @Test
    void testIsAccountNonLocked() {
        boolean isNonLocked = customUserDetails.isAccountNonLocked();
        assertThat(isNonLocked).isTrue();
    }

    @Test
    void testIsCredentialsNonExpired() {
        boolean isCredentialsNonExpired = customUserDetails.isCredentialsNonExpired();
        assertThat(isCredentialsNonExpired).isTrue();
    }

    @Test
    void testIsEnabled() {
        boolean isEnabled = customUserDetails.isEnabled();
        assertThat(isEnabled).isTrue();
    }

    @Test
    void testGetEmployee() {
        Employee retrievedEmployee = customUserDetails.getEmployee();

        assertThat(retrievedEmployee).isEqualTo(employee);
        assertThat(retrievedEmployee.getEmplId()).isEqualTo("EMP001");
        assertThat(retrievedEmployee.getRole()).isEqualTo(Roles.EMPLOYEE);
    }

    @Test
    void testConstructorAndGetters() {
        Employee testEmployee = new Employee();
        testEmployee.setEmplId("TEST001");
        testEmployee.setPasswordHash("testPassword");
        testEmployee.setRole(Roles.MANAGER);

        CustomUserDetails userDetails = new CustomUserDetails(testEmployee);

        assertThat(userDetails.getEmployee()).isEqualTo(testEmployee);
        assertThat(userDetails.getUsername()).isEqualTo("TEST001");
        assertThat(userDetails.getPassword()).isEqualTo("testPassword");
        assertThat(userDetails.getAuthorities()).allMatch(a -> a.equals(new SimpleGrantedAuthority("MANAGER")));
    }

    @Test
    void testRolePrefixMapping() {
        employee.setRole(Roles.EMPLOYEE);
        CustomUserDetails employeeDetails = new CustomUserDetails(employee);

        Collection<? extends GrantedAuthority> employeeAuthorities = employeeDetails.getAuthorities();
        assertThat(employeeAuthorities.iterator().next().getAuthority()).isEqualTo("EMPLOYEE");

        employee.setRole(Roles.MANAGER);
        CustomUserDetails managerDetails = new CustomUserDetails(employee);

        Collection<? extends GrantedAuthority> managerAuthorities = managerDetails.getAuthorities();
        assertThat(managerAuthorities.iterator().next().getAuthority()).isEqualTo("MANAGER");
    }

    @Test
    void testUserDetailsContract() {
        assertThat(customUserDetails).isInstanceOf(org.springframework.security.core.userdetails.UserDetails.class);
        
        assertThat(customUserDetails.getUsername()).isNotNull();
        assertThat(customUserDetails.getPassword()).isNotNull();
        assertThat(customUserDetails.getAuthorities()).isNotNull();
        assertThat(customUserDetails.getAuthorities()).isNotEmpty();
    }
}