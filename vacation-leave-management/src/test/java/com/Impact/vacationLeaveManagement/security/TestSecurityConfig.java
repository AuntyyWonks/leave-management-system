package com.Impact.vacationLeaveManagement.security;

import static org.mockito.Mockito.mock;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import com.Impact.vacationLeaveManagement.service.EmployeeService;
import com.Impact.vacationLeaveManagement.service.LeaveRequestService;


@TestConfiguration
@EnableMethodSecurity
public class TestSecurityConfig {

    private final PasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    @Bean
    @Primary
    public PasswordEncoder passwordEncoder() {
        return PASSWORD_ENCODER;
    }

    @Bean
    @Primary
    public UserDetailsService testUserDetailsService() {
        // Create test users for different roles
        UserDetails employee = User.builder()
            .username("testemployee")
            .password(PASSWORD_ENCODER.encode("password"))
            .roles("EMPLOYEE")
            .build();
                    
        UserDetails manager = User.builder()
            .username("testmanager")
            .password(PASSWORD_ENCODER.encode("password"))
            .roles("MANAGER")
            .build();
            
        return new InMemoryUserDetailsManager(employee, manager);
    }

    @Bean
    @Primary
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider AuthProvider = new DaoAuthenticationProvider();
        AuthProvider.setUserDetailsService(testUserDetailsService());
        AuthProvider.setPasswordEncoder(passwordEncoder());
        
        return new ProviderManager(AuthProvider);
    }

    @Bean
    @Primary
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers("/api/manager/**").hasRole("MANAGER")
                .requestMatchers("/api/employee/**").hasAnyRole("EMPLOYEE", "MANAGER")
                .requestMatchers("/api/auth/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults())
            .authenticationManager(authenticationManager());

        return http.build();
    }

     @Bean(name = "leaveRequestService")
    @Primary
    public LeaveRequestService leaveRequestService() {
        return mock(LeaveRequestService.class);
    }

    @Bean(name = "employeeService")
    @Primary 
    public EmployeeService employeeService() {
        return mock(EmployeeService.class);
    }
}